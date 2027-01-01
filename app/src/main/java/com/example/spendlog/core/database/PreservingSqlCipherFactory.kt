package com.example.spendlog.core.database

import androidx.sqlite.db.SupportSQLiteOpenHelper
import net.zetetic.database.DatabaseErrorHandler
import net.zetetic.database.sqlcipher.SQLiteDatabase
import net.zetetic.database.sqlcipher.SQLiteOpenHelper

/**
 * SQLCipher's stock SupportOpenHelperFactory delegates to its default corruption handler.
 * SpendLog must preserve unreadable databases instead of allowing recovery by deletion.
 * This factory forwards the Room schema callbacks to SQLCipher, but never deletes data.
 */
class PreservingSqlCipherFactory(private val passphrase: ByteArray) : SupportSQLiteOpenHelper.Factory {
    override fun create(configuration: SupportSQLiteOpenHelper.Configuration): SupportSQLiteOpenHelper {
        require(!configuration.useNoBackupDirectory) { "Unexpected database directory" }
        val name = requireNotNull(configuration.name)
        val callback = configuration.callback
        return object : SQLiteOpenHelper(
            configuration.context, name, passphrase, null, callback.version, 0,
            DatabaseErrorHandler { _, failure -> throw failure }, null, false
        ) {
            override fun onConfigure(db: SQLiteDatabase) = callback.onConfigure(db)
            override fun onCreate(db: SQLiteDatabase) = callback.onCreate(db)
            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
                callback.onUpgrade(db, oldVersion, newVersion)
            override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
                callback.onDowngrade(db, oldVersion, newVersion)
            override fun onOpen(db: SQLiteDatabase) = callback.onOpen(db)
            override fun onBeforeDelete(db: SQLiteDatabase) {
                throw IllegalStateException("Destructive database recovery is disabled")
            }
        }
    }
}
