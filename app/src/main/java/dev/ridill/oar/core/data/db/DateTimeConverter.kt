package dev.ridill.oar.core.data.db

import androidx.room.TypeConverter
import dev.ridill.oar.core.domain.util.tryOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

class DateTimeConverter {

    @TypeConverter
    fun fromDateTimeString(value: String?): LocalDateTime? = tryOrNull {
        value?.let {
            // Try parsing as a UTC instant first (new format: "2026-06-30T05:00:00Z"),
            // then fall back to plain local datetime for existing records ("2026-06-30T10:30:00").
            tryOrNull { Instant.parse(it).toLocalDateTime(TimeZone.currentSystemDefault()) }
                ?: LocalDateTime.parse(it)
        }
    }

    @TypeConverter
    fun toDateTimeString(dateTime: LocalDateTime?): String? = tryOrNull {
        dateTime?.toInstant(TimeZone.currentSystemDefault())?.toString()
    }

    @TypeConverter
    fun fromDateString(value: String?): LocalDate? = tryOrNull {
        value?.let { LocalDate.parse(value) }
    }

    @TypeConverter
    fun toDateString(date: LocalDate?): String? = tryOrNull {
        date?.toString()
    }
}
