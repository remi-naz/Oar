package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.db.inMemoryOarDatabase
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.fakes.FakePasswordBasedCryptoManager
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import okio.Buffer
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import kotlin.io.encoding.Base64
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

class BackupServiceTest : PlatformTest() {

    private val fileSystem = FileSystem.SYSTEM
    private val directory = FileSystem.SYSTEM_TEMPORARY_DIRECTORY /
            "oar-backup-test-${Random.nextLong().toULong()}"
    private val dbPath = directory / "Oar.db"
    private val cachePath = directory / "cache"
    private val timestamp = LocalDateTime(2026, 12, 18, 10, 30)
    private val format = BackupFileFormat()
    private val crypto = FakePasswordBasedCryptoManager()
    private val goldenPlaintext = Base64.decode(BackupGoldenVectors.PLAINTEXT_BASE64)
    private lateinit var database: OarDatabase
    private lateinit var service: BackupService

    private val fileStore = object : BackupFileStore {
        override val databasePath: Path = dbPath
        override fun cacheDirectory(): Path = cachePath
    }

    @BeforeTest
    fun setUp() {
        fileSystem.createDirectories(cachePath)
        database = inMemoryOarDatabase()
        service = BackupService(
            fileStore = fileStore,
            fileSystem = fileSystem,
            database = database,
            argon2CryptoManager = crypto,
            legacyCryptoManager = FakePasswordBasedCryptoManager(password = "legacy"),
            fileFormat = format
        )
    }

    @AfterTest
    fun tearDown() {
        database.close()
        fileSystem.deleteRecursively(directory)
    }

    @Test
    fun restoreBackupFromCache_writesDbWalAndShmFromThePlaintext() = runTest {
        cacheEncryptedBackup(goldenPlaintext)

        restore()

        val golden = format.readPlaintext(Buffer().write(goldenPlaintext))
        assertThat(bytesOf(dbPath).contentEquals(golden.db)).isTrue()
        assertThat(bytesOf(walPath()).size).isEqualTo(0)
        assertThat(bytesOf(shmPath()).contentEquals(golden.shm)).isTrue()
    }

    @Test
    fun restoreBackupFromCache_toAStagedPath_leavesTheLiveDbAlone() = runTest {
        val stagedDb = directory / "restore" / "Oar.db"
        fileSystem.createDirectories(stagedDb.parent!!)
        val stagingService = BackupService(
            fileStore = object : BackupFileStore {
                override val databasePath: Path = dbPath
                override val restoreDatabasePath: Path = stagedDb
                override fun cacheDirectory(): Path = cachePath
            },
            fileSystem = fileSystem,
            database = database,
            argon2CryptoManager = crypto,
            legacyCryptoManager = FakePasswordBasedCryptoManager(password = "legacy"),
            fileFormat = format
        )
        fileSystem.write(dbPath) { writeUtf8("current db") }
        cacheEncryptedBackup(goldenPlaintext)

        stagingService.restoreBackupFromCache(
            passwordHash = FakePasswordBasedCryptoManager.PASSWORD,
            passwordSalt = "salt",
            scheme = EncryptionScheme.ARGON2_GCM,
            timestamp = timestamp
        )

        val golden = format.readPlaintext(Buffer().write(goldenPlaintext))
        assertThat(bytesOf(stagedDb).contentEquals(golden.db)).isTrue()
        assertThat(fileSystem.exists("$stagedDb-wal".toPath())).isTrue()
        assertThat(fileSystem.read(dbPath) { readUtf8() }).isEqualTo("current db")
    }

    @Test
    fun restoreBackupFromCache_withoutWalAndShmSections_leavesThemEmpty() = runTest {
        fileSystem.write(walPath()) { writeUtf8("old wal") }
        fileSystem.write(shmPath()) { writeUtf8("old shm") }
        cacheEncryptedBackup(plaintextOf(BackupDbFiles(db = byteArrayOf(7, 8), wal = null, shm = null)))

        restore()

        assertThat(bytesOf(dbPath).toList()).isEqualTo(listOf<Byte>(7, 8))
        assertThat(bytesOf(walPath()).size).isEqualTo(0)
        assertThat(bytesOf(shmPath()).size).isEqualTo(0)
    }

    @Test
    fun restoreBackupFromCache_wrongPassword_throwsAndLeavesDbAlone() = runTest {
        fileSystem.write(dbPath) { writeUtf8("current db") }
        cacheEncryptedBackup(goldenPlaintext)

        assertFailsWith<DecryptionFailedException> { restore(password = "wrong") }

        assertThat(fileSystem.read(dbPath) { readUtf8() }).isEqualTo("current db")
    }

    @Test
    fun restoreBackupFromCache_dbNewerThanApp_refusesAndChangesNothing() = runTest {
        fileSystem.write(dbPath) { writeUtf8("current db") }
        fileSystem.write(walPath()) { writeUtf8("current wal") }
        val golden = format.readPlaintext(Buffer().write(goldenPlaintext))
        val newerDb = golden.db.withUserVersion(OarDatabase.VERSION + 1)
        cacheEncryptedBackup(plaintextOf(BackupDbFiles(db = newerDb, wal = golden.wal, shm = golden.shm)))

        val error = assertFailsWith<BackupFromNewerAppVersionThrowable> { restore() }

        assertThat(error.backupVersion).isEqualTo(OarDatabase.VERSION + 1)
        assertThat(fileSystem.read(dbPath) { readUtf8() }).isEqualTo("current db")
        assertThat(fileSystem.read(walPath()) { readUtf8() }).isEqualTo("current wal")
        assertThat(fileSystem.exists(shmPath())).isFalse()
        assertThat(fileSystem.exists(cachePath / "DBBackupCache.backup")).isFalse()
    }

    @Test
    fun restoreBackupFromCache_dbOlderThanApp_restores() = runTest {
        val golden = format.readPlaintext(Buffer().write(goldenPlaintext))
        val olderDb = golden.db.withUserVersion(OarDatabase.VERSION - 1)
        cacheEncryptedBackup(plaintextOf(BackupDbFiles(db = olderDb, wal = null, shm = null)))

        restore()

        assertThat(bytesOf(dbPath).contentEquals(olderDb)).isTrue()
    }

    @Test
    fun restoreBackupFromCache_noCachedBackup_throwsRestoreFailed() = runTest {
        assertFailsWith<RestoreFailedThrowable> { restore() }
    }

    @Test
    fun buildBackupFile_holdsDbWalAndShm_inTheBackupLayout() = runTest {
        fileSystem.write(dbPath) { write(byteArrayOf(1, 2, 3)) }
        fileSystem.write(walPath()) { write(byteArrayOf(4)) }
        fileSystem.write(shmPath()) { write(byteArrayOf(5, 6)) }

        val backupFile = service.buildBackupFile(FakePasswordBasedCryptoManager.PASSWORD, "salt")

        assertThat(backupFile.name).isEqualTo(BACKUP_FILE_NAME)
        val encrypted = fileSystem.read(backupFile) { format.readEncrypted(this) }
        val files = format.readPlaintext(Buffer().write(encrypted.data))
        assertThat(encrypted.iv.contentEquals(FakePasswordBasedCryptoManager.IV)).isTrue()
        assertThat(files.db.toList()).isEqualTo(listOf<Byte>(1, 2, 3))
        assertThat(files.wal?.toList()).isEqualTo(listOf<Byte>(4))
        assertThat(files.shm?.toList()).isEqualTo(listOf<Byte>(5, 6))
    }

    @Test
    fun cacheDownloadedRestoreData_writesTheRestoreCache() = runTest {
        assertThat(service.doesRestoreCacheExist(timestamp)).isFalse()

        service.cacheDownloadedRestoreData(ByteReadChannel(byteArrayOf(9, 9, 9)), timestamp)

        assertThat(service.doesRestoreCacheExist(timestamp)).isTrue()
    }

    @Test
    fun clearCache_deletesTheCacheDirectory() = runTest {
        cacheEncryptedBackup(goldenPlaintext)

        service.clearCache()

        assertThat(fileSystem.exists(cachePath)).isFalse()
    }

    private suspend fun restore(password: String = FakePasswordBasedCryptoManager.PASSWORD) =
        service.restoreBackupFromCache(
            passwordHash = password,
            passwordSalt = "salt",
            scheme = EncryptionScheme.ARGON2_GCM,
            timestamp = timestamp
        )

    private suspend fun cacheEncryptedBackup(plaintext: ByteArray) {
        val encrypted = crypto.encrypt(plaintext, FakePasswordBasedCryptoManager.PASSWORD, "salt")
        val file = Buffer().also { format.writeEncrypted(encrypted, it) }.readByteArray()
        service.cacheDownloadedRestoreData(ByteReadChannel(file), timestamp)
    }

    private fun plaintextOf(files: BackupDbFiles): ByteArray =
        Buffer().also { format.writePlaintext(files, it) }.readByteArray()

    /** A copy of a SQLite file with the header's `user_version` (offset 60, big-endian) set */
    private fun ByteArray.withUserVersion(version: Int): ByteArray = copyOf().also {
        it[60] = (version shr 24).toByte()
        it[61] = (version shr 16).toByte()
        it[62] = (version shr 8).toByte()
        it[63] = version.toByte()
    }

    private fun bytesOf(path: Path): ByteArray = fileSystem.read(path) { readByteArray() }
    private fun walPath(): Path = directory / "Oar.db-wal"
    private fun shmPath(): Path = directory / "Oar.db-shm"
}
