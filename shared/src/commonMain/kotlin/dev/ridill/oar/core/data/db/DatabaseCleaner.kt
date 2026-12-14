package dev.ridill.oar.core.data.db

/** Deletes every row in the database, keeping the schema. Room only offers this on Android. */
interface DatabaseCleaner {
    suspend fun clearAllTables()
}
