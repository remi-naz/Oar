package dev.ridill.oar.settings.data.backup

import android.content.Context
import dev.ridill.oar.core.data.db.OarDatabase
import okio.Path
import okio.Path.Companion.toOkioPath

/** The app's database file and its external cache directory, where backups have always been cached. */
internal class AndroidBackupFileStore(
    private val context: Context
) : BackupFileStore {
    override val databasePath: Path
        get() = context.getDatabasePath(OarDatabase.NAME).toOkioPath()

    override fun cacheDirectory(): Path? = context.externalCacheDir?.toOkioPath()
}
