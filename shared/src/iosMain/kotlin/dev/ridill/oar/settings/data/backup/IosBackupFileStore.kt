package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.util.applicationSupportPath
import dev.ridill.oar.core.data.util.cachesPath
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * The backup files on iOS: the database in Application Support, where Room keeps it; a restore
 * staged in Application Support/restore until the next launch moves it in ([IosStagedRestore]);
 * and the backup caches in Caches/backup, which iOS may clear.
 */
internal class IosBackupFileStore(
    private val fileSystem: FileSystem,
    applicationSupport: Path = applicationSupportPath().toPath(),
    private val caches: Path = cachesPath().toPath()
) : BackupFileStore {

    override val databasePath: Path = applicationSupport / OarDatabase.NAME

    val restoreDirectory: Path = applicationSupport / RESTORE_DIRECTORY

    override val restoreDatabasePath: Path
        get() {
            fileSystem.createDirectories(restoreDirectory)
            return restoreDirectory / OarDatabase.NAME
        }

    override fun cacheDirectory(): Path? = (caches / BACKUP_CACHE_DIRECTORY)
        .also { fileSystem.createDirectories(it) }

    private companion object {
        const val RESTORE_DIRECTORY = "restore"
        const val BACKUP_CACHE_DIRECTORY = "backup"
    }
}
