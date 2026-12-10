package dev.ridill.oar.core.domain.util

/**
 * The date/time text styles the app displays. Call sites pick a style by name and format with
 * [dev.ridill.oar.core.domain.service.DateFormatter], so none of them depend on a platform
 * formatter type.
 */
enum class DatePattern {
    /** Eg. Jun 30, 2026 (localized) */
    MediumDate,

    /** Eg. June 30, 2026 (localized) */
    LongDate,

    /** Eg. Jun 30, 2026, 10:30 AM (localized) */
    MediumDateShortTime,

    /** Eg. Tue */
    DayOfWeekShort,

    /** Eg. Jun */
    MonthShort,

    /** Eg. 1st / 2nd / 3rd / 30th */
    DayOfMonthOrdinal,

    /** Eg. Jun 30th */
    MonthShortDayOrdinal,

    /** Eg. 30th Jun 2026 */
    DayOrdinalMonthShortYear,

    /** Eg. 2026-06-30T10:30:00 */
    IsoLocalDateTime
}
