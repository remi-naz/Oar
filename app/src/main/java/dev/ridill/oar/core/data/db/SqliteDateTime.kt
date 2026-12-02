package dev.ridill.oar.core.data.db

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * Matches SQLite's DATETIME() output (space-separated, UTC, whole-second) for a domain
 * LocalDateTime (system-zone local time). Keyset cursors must format cursor values with this
 * so they compare correctly against DATETIME(column) in a raw paged query - using the local-time
 * string directly would shift the cursor boundary by the user's UTC offset.
 */
fun LocalDateTime.toSqliteUtcDateTimeString(): String {
    val utc = toInstant(TimeZone.currentSystemDefault()).toLocalDateTime(TimeZone.UTC)
    return buildString {
        append(utc.year.toString().padStart(4, '0'))
        append('-')
        append(utc.monthNumber.toString().padStart(2, '0'))
        append('-')
        append(utc.dayOfMonth.toString().padStart(2, '0'))
        append(' ')
        append(utc.hour.toString().padStart(2, '0'))
        append(':')
        append(utc.minute.toString().padStart(2, '0'))
        append(':')
        append(utc.second.toString().padStart(2, '0'))
    }
}
