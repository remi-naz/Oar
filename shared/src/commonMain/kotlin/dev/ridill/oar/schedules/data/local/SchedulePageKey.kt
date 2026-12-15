package dev.ridill.oar.schedules.data.local

import dev.ridill.oar.core.data.db.KeysetPageKey
import dev.ridill.oar.core.data.db.toSqliteUtcDateTimeString
import dev.ridill.oar.schedules.data.local.entity.ScheduleEntity
import kotlinx.datetime.LocalDate

/**
 * Keyset cursor mirroring SchedulePagedQueryBuilder's ORDER BY (bucket ASC,
 * next_payment_timestamp ASC, id ASC).
 */
data class SchedulePageKey(
    val bucket: Long,
    val nextPaymentTimestamp: String,
    val id: Long
) : KeysetPageKey {
    override fun toValues(): List<Any> = listOf(bucket, nextPaymentTimestamp, id)
}

internal fun ScheduleEntity.toPageKey(dateNow: LocalDate): SchedulePageKey = SchedulePageKey(
    bucket = SchedulePagedQueryBuilder.bucketFor(nextPaymentTimestamp, dateNow),
    nextPaymentTimestamp = nextPaymentTimestamp?.toSqliteUtcDateTimeString()
        ?: SchedulePagedQueryBuilder.NULL_TIMESTAMP_SENTINEL,
    id = id
)
