package dev.ridill.oar.core.data.db

import androidx.room.Room
import androidx.room.RoomDatabase

actual fun inMemoryOarDatabaseBuilder(): RoomDatabase.Builder<OarDatabase> =
    Room.inMemoryDatabaseBuilder<OarDatabase>()

actual fun platformDatabaseCleaner(database: OarDatabase): DatabaseCleaner =
    SqliteDatabaseCleaner(database)
