package dev.ridill.oar.core.ui.resources

import androidx.annotation.StringRes
import dev.ridill.oar.R
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import dev.ridill.oar.schedules.domain.model.ScheduleSeparator

@get:StringRes
val ScheduleRepetition.labelRes: Int
    get() = when (this) {
        ScheduleRepetition.NO_REPEAT -> R.string.schedule_repetition_no_repeat
        ScheduleRepetition.WEEKLY -> R.string.schedule_repetition_weekly
        ScheduleRepetition.MONTHLY -> R.string.schedule_repetition_monthly
        ScheduleRepetition.BI_MONTHLY -> R.string.schedule_repetition_bi_monthly
        ScheduleRepetition.YEARLY -> R.string.schedule_repetition_yearly
    }

@get:StringRes
val ScheduleSeparator.labelRes: Int
    get() = when (this) {
        ScheduleSeparator.THIS_MONTH -> R.string.this_month
        ScheduleSeparator.PAST_DUE -> R.string.past_due
        ScheduleSeparator.UPCOMING -> R.string.upcoming
        ScheduleSeparator.RETIRED -> R.string.retired
    }
