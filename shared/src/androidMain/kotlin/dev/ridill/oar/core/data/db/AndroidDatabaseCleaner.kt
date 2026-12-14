package dev.ridill.oar.core.data.db

/**
 * [DatabaseCleaner] backed by [OarDatabase.clearAllTables], which blocks and runs in its own
 * transaction. Runs on the caller's dispatcher.
 */
class AndroidDatabaseCleaner(
    private val database: OarDatabase
) : DatabaseCleaner {
    override suspend fun clearAllTables() = database.clearAllTables()
}
