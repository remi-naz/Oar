package dev.ridill.oar.settings.data.backup

import okio.Path

/**
 * Where a platform keeps the files a backup reads and a restore writes.
 */
interface BackupFileStore {
    /** The database file; its WAL and SHM files sit beside it with `-wal` and `-shm` suffixes. */
    val databasePath: Path

    /**
     * Where a restore writes the database files, with the same suffixes. Android writes over the
     * live files and restarts; iOS writes a staged copy that it moves in at the next launch.
     */
    val restoreDatabasePath: Path get() = databasePath

    /**
     * The directory for the backup and restore caches: the plaintext staging file, the encrypted
     * backup before upload and the downloaded backup before restore. Null when it is not available,
     * such as when Android's external storage is not mounted.
     */
    fun cacheDirectory(): Path?
}
