package dev.ridill.oar.moneyPiles.domain.model

import dev.ridill.oar.core.domain.util.plus
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

enum class PileReminderCadence(val duration: Duration) {
    NO_REMIND(duration = Duration.ZERO),
    WEEKLY(duration = 7.days),
    MONTHLY(duration = 30.days),
    BI_MONTHLY(duration = 60.days),
    YEARLY(duration = 365.days);

    fun nextReminderFrom(anchor: LocalDateTime): LocalDateTime? =
        takeIf { it != NO_REMIND }
            ?.let { anchor.plus(duration.inWholeDays, DateTimeUnit.DAY) }
}
