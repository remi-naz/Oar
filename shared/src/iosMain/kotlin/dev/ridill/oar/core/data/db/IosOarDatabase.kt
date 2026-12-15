package dev.ridill.oar.core.data.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.ridill.oar.core.data.util.applicationSupportPath

/**
 * Builds [OarDatabase] on iOS: the bundled SQLite build, so FTS4 and SQL behave the same on every
 * iOS version, in Application Support under the same file name as on Android.
 */
internal fun buildIosOarDatabase(tagTrigramBackfillSpec: TagTrigramBackfillSpec): OarDatabase = Room
    .databaseBuilder<OarDatabase>(name = "${applicationSupportPath()}/${OarDatabase.NAME}")
    .setDriver(BundledSQLiteDriver())
    .configureOarDatabase(tagTrigramBackfillSpec)
    .build()
