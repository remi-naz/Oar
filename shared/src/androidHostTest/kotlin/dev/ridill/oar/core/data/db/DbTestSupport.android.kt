package dev.ridill.oar.core.data.db

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider

// Robolectric runs tests on the main thread, and clearAllTables() blocks
actual fun inMemoryOarDatabaseBuilder(): RoomDatabase.Builder<OarDatabase> = Room
    .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), OarDatabase::class.java)
    .allowMainThreadQueries()

actual fun platformDatabaseCleaner(database: OarDatabase): DatabaseCleaner =
    AndroidDatabaseCleaner(database)
