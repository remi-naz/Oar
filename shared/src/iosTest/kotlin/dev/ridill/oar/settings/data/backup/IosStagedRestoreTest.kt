package dev.ridill.oar.settings.data.backup

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.db.TagTrigramBackfillSpec
import dev.ridill.oar.core.data.db.configureOarDatabase
import dev.ridill.oar.core.data.db.queryAll
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.core.data.service.IosUnicodeNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.value
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import platform.zlib.uLongfVar
import platform.zlib.Z_OK
import platform.zlib.uncompress
import kotlin.io.encoding.Base64
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IosStagedRestoreTest {

    private val fileSystem = FileSystem.SYSTEM
    private val root = (NSTemporaryDirectory() + NSUUID().UUIDString).toPath()
        .also { fileSystem.createDirectories(it) }
    private val databasePath = root / "Oar.db"
    private val restoreDirectory = root / "restore"
    private val stagedRestore = IosStagedRestore(fileSystem, databasePath, restoreDirectory)

    @AfterTest
    fun tearDown() {
        fileSystem.deleteRecursively(root)
    }

    @Test
    fun nothingStaged_leavesTheDatabaseAndClearsLeftovers() {
        createDatabase(databasePath, "current")
        fileSystem.createDirectories(restoreDirectory)
        fileSystem.write(restoreDirectory / "Oar.db") { writeUtf8("half written") }
        fileSystem.write(root / "Oar.db.bak") { writeUtf8("left over") }

        assertEquals(IosStagedRestore.Outcome.NOTHING_STAGED, stagedRestore.applyIfReady())

        assertEquals(listOf("current"), notes(databasePath))
        assertFalse(fileSystem.exists(restoreDirectory))
        assertFalse(fileSystem.exists(root / "Oar.db.bak"))
    }

    @Test
    fun staged_replacesTheDatabaseAndCleansUp() {
        createDatabase(databasePath, "current")
        fileSystem.write("$databasePath-shm".toPath()) { write(ByteArray(32)) }
        stage { createDatabase(it, "restored") }

        assertEquals(IosStagedRestore.Outcome.APPLIED, stagedRestore.applyIfReady())

        assertEquals(listOf("restored"), notes(databasePath))
        assertFalse(fileSystem.exists(restoreDirectory))
        assertFalse(fileSystem.exists(root / "Oar.db.bak"))
        assertFalse(stagedRestore.isReady())
        assertFalse(stagedRestore.hasRollbackNotice())
    }

    @Test
    fun interruptedApply_isRetriedAtTheNextLaunch() {
        createDatabase(databasePath, "current")
        stage { createDatabase(it, "restored") }
        // Killed mid-apply: the current database was kept as .bak, the copy was half written
        fileSystem.atomicMove(databasePath, root / "Oar.db.bak")
        fileSystem.write(databasePath) { writeUtf8("half copied") }

        assertEquals(IosStagedRestore.Outcome.APPLIED, stagedRestore.applyIfReady())

        assertEquals(listOf("restored"), notes(databasePath))
        assertFalse(fileSystem.exists(root / "Oar.db.bak"))
    }

    @Test
    fun interruptedApply_thatDoesNotOpen_putsTheFirstDatabaseBack() {
        createDatabase(databasePath, "current")
        stage { fileSystem.write(it) { writeUtf8("not a database") } }
        fileSystem.atomicMove(databasePath, root / "Oar.db.bak")

        assertEquals(IosStagedRestore.Outcome.ROLLED_BACK, stagedRestore.applyIfReady())

        assertEquals(listOf("current"), notes(databasePath))
        assertFalse(fileSystem.exists(restoreDirectory))
        assertTrue(stagedRestore.hasRollbackNotice())
    }

    @Test
    fun restoredDatabaseThatDoesNotOpen_isRolledBack() {
        createDatabase(databasePath, "current")
        stage { fileSystem.write(it) { writeUtf8("not a database") } }

        assertEquals(IosStagedRestore.Outcome.ROLLED_BACK, stagedRestore.applyIfReady())

        assertEquals(listOf("current"), notes(databasePath))
        assertFalse(fileSystem.exists(restoreDirectory))
        assertFalse(fileSystem.exists(root / "Oar.db.bak"))
        assertTrue(stagedRestore.hasRollbackNotice())
    }

    @Test
    fun rollbackNotice_staysUntilCleared() {
        createDatabase(databasePath, "current")
        stage { fileSystem.write(it) { writeUtf8("not a database") } }
        stagedRestore.applyIfReady()

        // Later launches with nothing staged keep it until the user has seen it
        assertEquals(IosStagedRestore.Outcome.NOTHING_STAGED, stagedRestore.applyIfReady())
        assertTrue(stagedRestore.hasRollbackNotice())

        stagedRestore.clearRollbackNotice()

        assertFalse(stagedRestore.hasRollbackNotice())
        assertEquals(listOf("current"), notes(databasePath))
    }

    @Test
    fun aRestoreThatApplies_clearsAnOlderRollbackNotice() {
        createDatabase(databasePath, "current")
        stage { fileSystem.write(it) { writeUtf8("not a database") } }
        stagedRestore.applyIfReady()
        stage { createDatabase(it, "restored") }

        assertEquals(IosStagedRestore.Outcome.APPLIED, stagedRestore.applyIfReady())

        assertFalse(stagedRestore.hasRollbackNotice())
    }

    @Test
    fun stagedFilesWithoutTheMarker_areNeverApplied() {
        createDatabase(databasePath, "current")
        fileSystem.createDirectories(restoreDirectory)
        createDatabase(restoreDirectory / "Oar.db", "restored")

        assertEquals(IosStagedRestore.Outcome.NOTHING_STAGED, stagedRestore.applyIfReady())

        assertEquals(listOf("current"), notes(databasePath))
    }

    @Test
    fun androidDatabase_restoredThroughTheStage_opensInRoomWithItsData() = runTest {
        stage { staged ->
            fileSystem.write(staged) { write(inflate(AndroidDatabaseFixture.DB_ZLIB_BASE64, AndroidDatabaseFixture.DB_SIZE)) }
            fileSystem.write("$staged-wal".toPath()) {
                write(inflate(AndroidDatabaseFixture.WAL_ZLIB_BASE64, AndroidDatabaseFixture.WAL_SIZE))
            }
            // The backup format's SHM slot: never copied in
            fileSystem.write("$staged-shm".toPath()) { write(ByteArray(32)) }
        }

        assertEquals(IosStagedRestore.Outcome.APPLIED, stagedRestore.applyIfReady())

        val database = Room.databaseBuilder<OarDatabase>(name = databasePath.toString())
            .setDriver(BundledSQLiteDriver())
            .configureOarDatabase(TagTrigramBackfillSpec(TrigramGenerator(TextNormalizer(IosUnicodeNormalizer()))))
            .build()
        try {
            assertFalse(database.currencyListDao().isTableEmpty())
        } finally {
            database.close()
        }
        BundledSQLiteDriver().open(databasePath.toString()).use { connection ->
            assertEquals(listOf(OarDatabase.VERSION), connection.queryAll("PRAGMA user_version") { it.getLong(0).toInt() })
            assertEquals(listOf(152L), connection.queryAll("SELECT count(*) FROM currency_list_table") { it.getLong(0) })
        }
    }

    private fun stage(write: (Path) -> Unit) {
        fileSystem.createDirectories(restoreDirectory)
        write(restoreDirectory / "Oar.db")
        stagedRestore.markReady()
        assertTrue(stagedRestore.isReady())
    }

    private fun createDatabase(path: Path, note: String) {
        BundledSQLiteDriver().open(path.toString()).use {
            it.execSQL("PRAGMA journal_mode=WAL")
            it.execSQL("CREATE TABLE note(text TEXT)")
            it.execSQL("INSERT INTO note VALUES('$note')")
        }
    }

    private fun notes(path: Path): List<String> = BundledSQLiteDriver().open(path.toString()).use { connection ->
        connection.queryAll("SELECT text FROM note") { it.getText(0) }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun inflate(base64: String, size: Int): ByteArray {
        val compressed = Base64.decode(base64)
        val output = ByteArray(size)
        memScoped {
            val outputLength = alloc<uLongfVar>().apply { value = size.convert() }
            val result = output.usePinned { out ->
                compressed.usePinned { input ->
                    uncompress(
                        out.addressOf(0).reinterpret(), outputLength.ptr,
                        input.addressOf(0).reinterpret(), compressed.size.convert()
                    )
                }
            }
            check(result == Z_OK) { "zlib failed with $result" }
            check(outputLength.value.toInt() == size)
        }
        return output
    }
}
