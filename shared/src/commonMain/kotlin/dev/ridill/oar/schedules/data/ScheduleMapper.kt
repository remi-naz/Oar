package dev.ridill.oar.schedules.data

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.schedules.data.local.entity.ScheduleEntity
import dev.ridill.oar.schedules.domain.model.ActiveSchedule
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.model.ScheduleListItemUiModel

internal fun ScheduleEntity.toSchedule(): Schedule = Schedule(
    id = id,
    repetition = repetition,
    nextPaymentTimestamp = nextPaymentTimestamp,
    amount = amount,
    note = note,
    type = type,
    tagId = tagId,
    folderId = folderId,
    lastPaymentTimestamp = lastPaymentTimestamp,
    originalDueDate = originalDueDate,
    currencyCode = currencyCode
)

internal fun Schedule.toEntity(): ScheduleEntity = ScheduleEntity(
    id = id,
    amount = amount,
    note = note,
    type = type,
    repetition = repetition,
    tagId = tagId,
    folderId = folderId,
    nextPaymentTimestamp = nextPaymentTimestamp,
    lastPaymentTimestamp = lastPaymentTimestamp,
    originalDueDate = originalDueDate,
    currencyCode = currency.currencyCode
)

internal fun ScheduleEntity.toActiveSchedule(): ActiveSchedule = ActiveSchedule(
    id = id,
    note = note,
    amount = amount,
    currency = Currency(currencyCode),
    type = type,
    nextPaymentDateTime = nextPaymentTimestamp!!
)

internal fun ScheduleEntity.toScheduleItem(canMarkPaid: Boolean): ScheduleListItemUiModel.ScheduleItem =
    ScheduleListItemUiModel.ScheduleItem(
        id = id,
        amount = amount,
        note = note,
        type = type,
        currency = Currency(currencyCode),
        repetition = repetition,
        lastPaymentTimestamp = lastPaymentTimestamp,
        nextPaymentTimestamp = nextPaymentTimestamp,
        canMarkPaid = canMarkPaid
    )
