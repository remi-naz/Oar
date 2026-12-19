package dev.ridill.oar.settings.data.backup

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * Moves a restored database in at launch, before Room opens it. iOS can't restart the app after a
 * restore as Android does, so the restore writes its files to [restoreDirectory] and [markReady]
 * records that they are complete. [applyIfReady] then runs at the next launch:
 *
 * 1. The current database is kept as `Oar.db.bak` (with its WAL), unless a retry already did.
 * 2. The restored database and WAL are copied in. The WAL keeps the backup format's slot, as
 *    Android restores it; the SHM is never copied, since SQLite rebuilds it.
 * 3. If the restored database opens, the marker, the staged files and the `.bak` are removed.
 *    Otherwise the `.bak` goes back and the staged restore is dropped.
 *
 * The marker stays until step 3, so an app killed mid-apply applies it again at the next launch.
 * A rollback leaves a notice beside [restoreDirectory], so the app can tell the user once
 * ([hasRollbackNotice], [clearRollbackNotice]).
 */
internal class IosStagedRestore(
    private val fileSystem: FileSystem,
    private val databasePath: Path,
    private val restoreDirectory: Path,
    private val databaseOpens: (Path) -> Boolean = ::sqliteDatabaseOpens
) {
    private val stagedDatabase = restoreDirectory / databasePath.name
    private val marker = restoreDirectory / READY_MARKER
    private val backup = databasePath.withSuffix(BACKUP_SUFFIX)
    private val rollbackNotice = restoreDirectory.parent!! / ROLLBACK_NOTICE

    /** Whether a restore is staged and waits for the next launch. */
    fun isReady(): Boolean = fileSystem.exists(marker)

    /** Records that the staged files are complete. Call only after the restore wrote all of them. */
    fun markReady() {
        fileSystem.createDirectories(restoreDirectory)
        fileSystem.write(marker) {}
    }

    /** Drops a staged restore, complete or not. */
    fun discard() {
        fileSystem.deleteRecursively(restoreDirectory)
    }

    /** Whether the last staged restore was rolled back and the user has not been told yet. */
    fun hasRollbackNotice(): Boolean = fileSystem.exists(rollbackNotice)

    /** Call once the user has seen that the restore was rolled back. */
    fun clearRollbackNotice() {
        fileSystem.delete(rollbackNotice)
    }

    fun applyIfReady(): Outcome {
        if (!isReady()) {
            // Left over from a restore that never finished, or from a cleanup that was cut short
            discard()
            deleteDatabaseFiles(backup)
            return Outcome.NOTHING_STAGED
        }
        logI(TAG) { "Applying staged restore" }
        return try {
            if (!fileSystem.exists(backup)) {
                moveIfExists(databasePath, backup)
                moveIfExists(databasePath.withSuffix(WAL_SUFFIX), backup.withSuffix(WAL_SUFFIX))
            }
            deleteDatabaseFiles(databasePath)
            fileSystem.copy(stagedDatabase, databasePath)
            val stagedWal = stagedDatabase.withSuffix(WAL_SUFFIX)
            if (fileSystem.exists(stagedWal)) fileSystem.copy(stagedWal, databasePath.withSuffix(WAL_SUFFIX))

            if (databaseOpens(databasePath)) {
                discard()
                deleteDatabaseFiles(backup)
                clearRollbackNotice()
                logI(TAG) { "Staged restore applied" }
                Outcome.APPLIED
            } else {
                rollBack()
                Outcome.ROLLED_BACK
            }
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW(TAG) { "Staged restore failed: ${t::class.simpleName}" }
            rollBack()
            Outcome.ROLLED_BACK
        }
    }

    private fun rollBack() {
        logW(TAG) { "Restored database did not open, putting the previous one back" }
        deleteDatabaseFiles(databasePath)
        moveIfExists(backup, databasePath)
        moveIfExists(backup.withSuffix(WAL_SUFFIX), databasePath.withSuffix(WAL_SUFFIX))
        discard()
        fileSystem.write(rollbackNotice) {}
    }

    private fun moveIfExists(from: Path, to: Path) {
        if (fileSystem.exists(from)) fileSystem.atomicMove(from, to)
    }

    private fun deleteDatabaseFiles(path: Path) {
        fileSystem.delete(path)
        fileSystem.delete(path.withSuffix(WAL_SUFFIX))
        fileSystem.delete(path.withSuffix(SHM_SUFFIX))
    }

    private fun Path.withSuffix(suffix: String): Path = "$this$suffix".toPath()

    enum class Outcome { NOTHING_STAGED, APPLIED, ROLLED_BACK }

    private companion object {
        const val TAG = "IosStagedRestore"
        const val READY_MARKER = "READY"
        const val ROLLBACK_NOTICE = "RESTORE_ROLLED_BACK"
        const val BACKUP_SUFFIX = ".bak"
        const val WAL_SUFFIX = "-wal"
        const val SHM_SUFFIX = "-shm"
    }
}

/** Whether SQLite opens [path] as a database: reading its schema fails for anything else. */
private fun sqliteDatabaseOpens(path: Path): Boolean = try {
    BundledSQLiteDriver().open(path.toString()).use { connection ->
        connection.prepare("SELECT count(*) FROM sqlite_master").use { it.step() }
        connection.execSQL("PRAGMA wal_checkpoint(TRUNCATE)")
    }
    true
} catch (t: Throwable) {
    t.rethrowIfCoroutineCancellation()
    logW("IosStagedRestore") { "Restored database does not open: ${t::class.simpleName}" }
    false
}
