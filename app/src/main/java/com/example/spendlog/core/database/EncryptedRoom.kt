package com.example.spendlog.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.spendlog.core.security.DatabaseKeyEnvelope
import java.io.Closeable

/**
 * Owns the Room instance and its SQLCipher passphrase for the life of that instance.
 * Use off the main thread; close only when there are no outstanding database operations.
 * This is a foundation adapter, not a production ledger schema or singleton.
 */
class EncryptedRoom<T : RoomDatabase> private constructor(
    val database: T,
    private val passphrase: ByteArray
) : Closeable {
    override fun close() {
        try { database.close() } finally { passphrase.fill(0) }
    }

    companion object {
        fun <T : RoomDatabase> open(context: Context, type: Class<T>, name: String): EncryptedRoom<T> {
            System.loadLibrary("sqlcipher")
            val passphrase = DatabaseKeyEnvelope(context, name).getOrCreate()
            var opened: T? = null
            try {
                val room = Room.databaseBuilder(context.applicationContext, type, name)
                    .openHelperFactory(PreservingSqlCipherFactory(passphrase))
                    .build()
                opened = room
                // Room opens lazily. Force a keyed open and reject any non-cipher fallback.
                val sqlite = room.openHelper.writableDatabase
                sqlite.query("PRAGMA cipher_version").use {
                    check(it.moveToFirst() && !it.getString(0).isNullOrBlank()) {
                        "SQLCipher is unavailable"
                    }
                }
                return EncryptedRoom(room, passphrase)
            } catch (failure: Throwable) {
                try { opened?.close() } finally { passphrase.fill(0) }
                throw failure
            }
        }
    }
}
