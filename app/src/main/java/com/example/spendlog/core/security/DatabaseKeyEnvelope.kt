package com.example.spendlog.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.DataInputStream
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class DatabaseKeyUnavailableException(cause: Throwable? = null) :
    IllegalStateException("Encrypted database key unavailable. Existing data was not changed.", cause)

/**
 * Version-one key envelope. Only the Keystore AES key and authenticated ciphertext persist.
 * This class is single-process; the companion monitor serializes all envelope access.
 * Never call on the main thread. Caller owns and must clear the returned plaintext bytes.
 */
class DatabaseKeyEnvelope(context: Context, private val databaseName: String) {
    private val app = context.applicationContext

    init {
        require(databaseName.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,100}")))
    }

    private val alias = "spendlog.database.$databaseName.v1"
    private val file = File(app.noBackupFilesDir, "key-envelopes/$databaseName.key")
    private val atomic = AtomicFile(file)
    private val aad = "${app.packageName}:SpendLog:database-key:v1:$databaseName".encodeToByteArray()

    fun getOrCreate(): ByteArray = synchronized(monitor) {
        try {
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (file.exists() || File(file.path + ".bak").exists()) {
                val wrappingKey = store.getKey(alias, null) as? SecretKey
                    ?: throw DatabaseKeyUnavailableException()
                return@synchronized unwrap(wrappingKey)
            }
            // Don't create an unrelated key for an existing database or incomplete envelope.
            val database = app.getDatabasePath(databaseName)
            if (listOf(database, File(database.path + "-wal"), File(database.path + "-shm"),
                    File(database.path + "-journal"), File(file.path + ".new")).any { it.exists() }) {
                throw DatabaseKeyUnavailableException()
            }
            // A key alias may survive a failed first write. Only reuse it when no data exists.
            val wrappingKey = if (store.containsAlias(alias)) {
                store.getKey(alias, null) as? SecretKey ?: throw DatabaseKeyUnavailableException()
            } else {
                KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
                    init(KeyGenParameterSpec.Builder(alias,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setKeySize(256)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setRandomizedEncryptionRequired(true)
                        .build())
                }.generateKey()
            }
            val raw = ByteArray(KEY_BYTES).also { SecureRandom().nextBytes(it) }
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION).apply {
                    init(Cipher.ENCRYPT_MODE, wrappingKey)
                    updateAAD(aad)
                }
                check(cipher.iv.size == IV_BYTES)
                val payload = MAGIC + cipher.iv + cipher.doFinal(raw)
                check(payload.size == ENVELOPE_BYTES)
                val stream = atomic.startWrite()
                try {
                    stream.write(payload)
                    atomic.finishWrite(stream)
                } catch (failure: Throwable) {
                    atomic.failWrite(stream)
                    throw failure
                }
                // Verify the durable envelope before allowing the database to be created.
                val reread = unwrap(wrappingKey)
                try { check(raw.contentEquals(reread)) } finally { reread.fill(0) }
                raw
            } catch (failure: Throwable) {
                raw.fill(0)
                throw failure
            }
        } catch (failure: DatabaseKeyUnavailableException) {
            throw failure
        } catch (failure: Exception) {
            throw DatabaseKeyUnavailableException(failure)
        }
    }

    private fun unwrap(key: SecretKey): ByteArray {
        val payload = ByteArray(ENVELOPE_BYTES)
        DataInputStream(atomic.openRead()).use {
            it.readFully(payload)
            check(it.read() == -1)
        }
        check(payload.copyOfRange(0, MAGIC.size).contentEquals(MAGIC))
        val iv = payload.copyOfRange(MAGIC.size, MAGIC.size + IV_BYTES)
        val ciphertext = payload.copyOfRange(MAGIC.size + IV_BYTES, payload.size)
        val plain = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            updateAAD(aad)
        }.doFinal(ciphertext)
        if (plain.size != KEY_BYTES) {
            plain.fill(0)
            throw DatabaseKeyUnavailableException()
        }
        return plain
    }

    private companion object {
        val monitor = Any()
        val MAGIC = byteArrayOf(0x53, 0x4c, 0x4b, 0x01)
        const val KEY_BYTES = 32
        const val IV_BYTES = 12
        const val ENVELOPE_BYTES = 4 + IV_BYTES + KEY_BYTES + 16
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
