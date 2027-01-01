package com.example.spendlog

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.KeyStore
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

/** A synthetic feasibility test only. Never opens the production ledger or persists a real key. */
@RunWith(AndroidJUnit4::class)
class KeystoreFeasibilityTest {
    @Test fun androidKeystoreWrapUnwrapAndRejectTampering() {
        val alias = "spendlog-test-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val dataKey = ByteArray(32).also { SecureRandom().nextBytes(it) }
        var recovered: ByteArray? = null
        try {
            val key = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                .apply {
                    init(KeyGenParameterSpec.Builder(alias,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setKeySize(256)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setRandomizedEncryptionRequired(true)
                        .build())
                }.generateKey()
            val aad = "SpendLog:T03:synthetic-key-envelope:v1".encodeToByteArray()
            val encrypt = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.ENCRYPT_MODE, key)
                updateAAD(aad)
            }
            val ciphertext = encrypt.doFinal(dataKey)
            assertFalse(dataKey.contentEquals(ciphertext))
            val storedKey = store.getKey(alias, null) as SecretKey
            fun decrypt(bytes: ByteArray): ByteArray =
                Cipher.getInstance("AES/GCM/NoPadding").apply {
                    init(Cipher.DECRYPT_MODE, storedKey, GCMParameterSpec(128, encrypt.iv))
                    updateAAD(aad)
                }.doFinal(bytes)
            recovered = decrypt(ciphertext)
            assertArrayEquals(dataKey, recovered)
            val tampered = ciphertext.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
            assertThrows(AEADBadTagException::class.java) { decrypt(tampered) }
        } finally {
            recovered?.fill(0)
            dataKey.fill(0)
            store.deleteEntry(alias)
        }
    }
}
