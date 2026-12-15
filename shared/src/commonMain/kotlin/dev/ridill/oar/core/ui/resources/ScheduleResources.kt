package dev.ridill.oar.core.ui.resources

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.past_due
import dev.ridill.oar.shared.resources.retired
import dev.ridill.oar.shared.resources.schedule_repetition_bi_monthly
import dev.ridill.oar.shared.resources.schedule_repetition_monthly
import dev.ridill.oar.shared.resources.schedule_repetition_no_repeat
import dev.ridill.oar.shared.resources.schedule_repetition_weekly
import dev.ridill.oar.shared.resources.schedule_repetition_yearly
import dev.ridill.oar.shared.resources.this_month
import dev.ridill.oar.shared.resources.upcoming
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import dev.ridill.oar.schedules.domain.model.ScheduleSeparator
import org.jetbrains.compose.resources.StringResource

val ScheduleRepetition.labelRes: StringResource
    get() = when (this) {
        ScheduleRepetition.NO_REPEAT -> Res.string.schedule_repetition_no_repeat
        ScheduleRepetition.WEEKLY -> Res.string.schedule_repetition_weekly
        ScheduleRepetition.MONTHLY -> Res.string.schedule_repetition_monthly
        ScheduleRepetition.BI_MONTHLY -> Res.string.schedule_repetition_bi_monthly
        ScheduleRepetition.YEARLY -> Res.string.schedule_repetition_yearly
    }

internal val ScheduleSeparator.labelRes: StringResource
    get() = when (this) {
        ScheduleSeparator.THIS_MONTH -> Res.string.this_month
        ScheduleSeparator.PAST_DUE -> Res.string.past_due
        ScheduleSeparator.UPCOMING -> Res.string.upcoming
        ScheduleSeparator.RETIRED -> Res.string.retired
    }
