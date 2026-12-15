package dev.ridill.oar.core.data.db

import androidx.room.RoomDatabase
import androidx.room.TransactionScope
import androidx.room.immediateTransaction
import androidx.room.useWriterConnection

/**
 * Runs [block] in an IMMEDIATE write transaction, rolling back if it throws.
 *
 * Replaces Room's Android-only `withTransaction`, which goes through the SupportSQLiteOpenHelper
 * and fails once a SQLiteDriver is configured. DAO calls made inside [block] join this
 * transaction's connection, and nested calls become savepoints.
 */
internal suspend fun <R> RoomDatabase.withWriteTransaction(block: suspend TransactionScope<R>.() -> R): R =
    useWriterConnection { transactor -> transactor.immediateTransaction(block) }
