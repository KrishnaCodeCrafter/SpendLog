package com.example.spendlog

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.spendlog.core.database.EncryptedRoom
import com.example.spendlog.core.database.PreservingSqlCipherFactory
import com.example.spendlog.core.security.DatabaseKeyEnvelope
import com.example.spendlog.core.security.DatabaseKeyUnavailableException
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

// Synthetic test schema only. The real ledger schema belongs to T04.
@Entity(tableName = "proof_record")
data class ProofRecord(@PrimaryKey val id: Int, val marker: String)

@Dao
interface ProofDao {
    @Insert fun insert(record: ProofRecord)
    @Query("SELECT marker FROM proof_record WHERE id = :id") fun read(id: Int): String?
}

@Database(entities = [ProofRecord::class], version = 1, exportSchema = false)
abstract class ProofDatabase : RoomDatabase() {
    abstract fun proof(): ProofDao
}

@RunWith(AndroidJUnit4::class)
class EncryptedRoomFeasibilityTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private class Fixture(val context: Context) {
        val name = "t03-proof-${UUID.randomUUID()}.db"
        val database = context.getDatabasePath(name)
        val envelope = File(context.noBackupFilesDir, "key-envelopes/$name.key")
        val alias = "spendlog.database.$name.v1"
        val keys = DatabaseKeyEnvelope(context, name)
        fun open() = EncryptedRoom.open(context, ProofDatabase::class.java, name)
        fun cleanup() {
            // Only uniquely named synthetic fixtures; never a production database or key alias.
            context.deleteDatabase(name)
            listOf(envelope, File(envelope.path + ".new"), File(envelope.path + ".bak")).forEach { it.delete() }
            KeyStore.getInstance("AndroidKeyStore").apply { load(null); deleteEntry(alias) }
        }
    }

    private fun fixture(block: (Fixture) -> Unit) {
        val f = Fixture(context)
        try { block(f) } finally { f.cleanup() }
    }

    @Test fun encryptedRoomReopensAndPlaintextIsNotOnDisk() = fixture { f ->
        val marker = "synthetic-room-${UUID.randomUUID()}"
        f.open().use {
            it.database.proof().insert(ProofRecord(1, marker))
            assertEquals(marker, it.database.proof().read(1))
            // Check WAL while open as well as the main file after close.
            for (file in listOf(f.database, File(f.database.path + "-wal"))) {
                if (file.exists()) assertFalse(file.readBytes().toString(Charsets.ISO_8859_1).contains(marker))
            }
        }
        assertTrue(f.database.length() > 16)
        val bytes = f.database.readBytes()
        assertFalse(bytes.take(16).toByteArray().contentEquals("SQLite format 3\u0000".encodeToByteArray()))
        assertFalse(bytes.toString(Charsets.ISO_8859_1).contains(marker))
        assertEquals(64L, f.envelope.length())
        assertThrows(android.database.sqlite.SQLiteException::class.java) {
            SQLiteDatabase.openDatabase(f.database.path, null, SQLiteDatabase.OPEN_READONLY,
                android.database.DatabaseErrorHandler {
                    throw android.database.sqlite.SQLiteException("Synthetic unreadable database")
                }).use {
                it.rawQuery("SELECT name FROM sqlite_master", null).use { cursor -> cursor.moveToFirst() }
            }
        }
        f.open().use { assertEquals(marker, it.database.proof().read(1)) }
    }

    @Test fun wrongPassphraseFailsAndCorrectKeyStillWorks() = fixture { f ->
        f.open().use { it.database.proof().insert(ProofRecord(1, "synthetic-correct-key")) }
        val wrong = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val room = Room.databaseBuilder(context, ProofDatabase::class.java, f.name)
            .openHelperFactory(PreservingSqlCipherFactory(wrong)).build()
        try {
            assertThrows(android.database.sqlite.SQLiteException::class.java) {
                room.openHelper.writableDatabase.query("SELECT * FROM proof_record").use { it.moveToFirst() }
            }
        } finally {
            room.close()
            wrong.fill(0)
        }
        f.open().use { assertEquals("synthetic-correct-key", it.database.proof().read(1)) }
    }

    @Test fun missingEnvelopeDoesNotRegenerateExistingDatabaseKey() = fixture { f ->
        f.open().use { it.database.proof().insert(ProofRecord(1, "synthetic-preserve")) }
        val original = f.database.readBytes()
        assertTrue(f.envelope.delete())
        assertThrows(DatabaseKeyUnavailableException::class.java) { f.keys.getOrCreate() }
        assertFalse(f.envelope.exists())
        assertArrayEquals(original, f.database.readBytes())
    }

    @Test fun tamperedEnvelopeIsRejectedWithoutReplacement() = fixture { f ->
        f.open().use { it.database.proof().insert(ProofRecord(1, "synthetic-tamper")) }
        val original = f.envelope.readBytes()
        val tampered = original.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        f.envelope.writeBytes(tampered)
        val before = f.database.readBytes()
        assertThrows(DatabaseKeyUnavailableException::class.java) { f.keys.getOrCreate() }
        assertArrayEquals(tampered, f.envelope.readBytes())
        assertArrayEquals(before, f.database.readBytes())
        f.envelope.writeBytes(original)
        f.open().use { assertEquals("synthetic-tamper", it.database.proof().read(1)) }
    }

    @Test fun missingKeystoreAliasDoesNotReplaceEnvelope() = fixture { f ->
        f.open().use { it.database.proof().insert(ProofRecord(1, "synthetic-missing-alias")) }
        val envelope = f.envelope.readBytes()
        val database = f.database.readBytes()
        KeyStore.getInstance("AndroidKeyStore").apply { load(null); deleteEntry(f.alias) }
        assertThrows(DatabaseKeyUnavailableException::class.java) { f.keys.getOrCreate() }
        assertArrayEquals(envelope, f.envelope.readBytes())
        assertArrayEquals(database, f.database.readBytes())
        assertFalse(KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.containsAlias(f.alias))
    }

    @Test fun corruptedDatabaseIsNotDeletedOrReplaced() = fixture { f ->
        f.open().use { it.database.proof().insert(ProofRecord(1, "synthetic-corrupt")) }
        val original = f.database.readBytes()
        val corrupted = original.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val envelope = f.envelope.readBytes()
        f.database.writeBytes(corrupted)
        assertThrows(android.database.sqlite.SQLiteException::class.java) { f.open().close() }
        assertArrayEquals(corrupted, f.database.readBytes())
        assertArrayEquals(envelope, f.envelope.readBytes())
        f.database.writeBytes(original)
        f.open().use { assertEquals("synthetic-corrupt", it.database.proof().read(1)) }
    }

    @Test fun orphanedJournalBlocksKeyCreation() = fixture { f ->
        f.database.parentFile?.mkdirs()
        val journal = File(f.database.path + "-wal")
        val marker = "synthetic-orphan".encodeToByteArray()
        journal.writeBytes(marker)
        assertThrows(DatabaseKeyUnavailableException::class.java) { f.keys.getOrCreate() }
        assertFalse(f.envelope.exists())
        assertArrayEquals(marker, journal.readBytes())
    }
}
