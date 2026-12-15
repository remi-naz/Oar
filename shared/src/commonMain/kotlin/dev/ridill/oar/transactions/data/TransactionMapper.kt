package dev.ridill.oar.transactions.data

import dev.ridill.oar.budgetCycles.domain.model.CycleIndicator
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.transactions.data.local.entity.TransactionEntity
import dev.ridill.oar.transactions.data.local.relation.AmountAndCurrencyRelation
import dev.ridill.oar.transactions.data.local.views.TransactionDetailsView
import dev.ridill.oar.transactions.domain.model.AggregateAmountItem
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.FolderIndicator
import dev.ridill.oar.transactions.domain.model.TagIndicator
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel

internal fun TransactionEntity.toTransaction(numberFormatter: NumberFormatter): Transaction = Transaction(
    id = id,
    amount = numberFormatter.number(
        value = amount,
        isGroupingUsed = false,
        maxFractionDigits = Int.MAX_VALUE
    ),
    note = note,
    timestamp = timestamp,
    type = type,
    folderId = folderId,
    tagId = tagId,
    excluded = isExcluded,
    scheduleId = scheduleId,
    currencyCode = currencyCode,
    cycleId = cycleId
)

internal fun Transaction.toEntity(numberFormatter: NumberFormatter): TransactionEntity = TransactionEntity(
    id = id,
    note = note,
    amount = numberFormatter.parseNumber(amount).orZero(),
    currencyCode = currency.currencyCode,
    timestamp = timestamp,
    type = type,
    isExcluded = excluded,
    tagId = tagId,
    folderId = folderId,
    scheduleId = scheduleId,
    cycleId = cycleId
)

internal fun AmountAndCurrencyRelation.toAggregateAmountItem(): AggregateAmountItem = AggregateAmountItem(
    currency = Currency(currencyCode),
    amount = amount
)

internal fun TransactionDetailsView.toTransactionEntryUiModel(dateFormatter: DateFormatter): TransactionEntryUiModel {
    val cycle = CycleIndicator(
        id = cycleId,
        description = dateFormatter.dateRange(cycleStartDate, cycleEndDate),
    )
    val tag = if (tagId != null
        && tagName != null
        && tagColorCode != null
        && tagCreatedTimestamp != null
    ) TagIndicator(
        id = tagId,
        name = tagName,
        colorCode = tagColorCode
    ) else null

    val folder = if (folderId != null
        && folderName != null
        && folderCreatedTimestamp != null
    ) FolderIndicator(
        id = folderId,
        name = folderName,
    ) else null

    return if (pileId != null
        && !pileName.isNullOrEmpty()
        && pileColorCode != null
        && pileIcon != null
        && contributionSource != null
    ) TransactionEntryUiModel.PileContribution(
        id = transactionId,
        pileId = pileId,
        pileName = pileName,
        pileColorCode = pileColorCode,
        pileIcon = pileIcon,
        movement = fundMovement,
        cycle = cycle,
        timestamp = transactionTimestamp,
        amount = transactionAmount,
        currency = Currency(currencyCode),
        excluded = excluded,
        source = contributionSource
    ) else TransactionEntryUiModel.TransactionItem(
        id = transactionId,
        note = transactionNote,
        amount = transactionAmount,
        currency = Currency(currencyCode),
        timestamp = transactionTimestamp,
        type = fundMovement,
        excluded = excluded,
        cycle = cycle,
        tag = tag,
        folder = folder,
        scheduleId = scheduleId
    )
}

internal fun TransactionDetailsView.toDateSeparatedTransactionEntryUiModel(dateFormatter: DateFormatter): DateSeparatedTransactionEntryUiModel {
    val cycle = CycleIndicator(
        id = cycleId,
        description = dateFormatter.dateRange(cycleStartDate, cycleEndDate),
    )
    val tag = if (tagId != null
        && tagName != null
        && tagColorCode != null
        && tagCreatedTimestamp != null
    ) TagIndicator(
        id = tagId,
        name = tagName,
        colorCode = tagColorCode
    ) else null

    val folder = if (folderId != null
        && folderName != null
        && folderCreatedTimestamp != null
    ) FolderIndicator(
        id = folderId,
        name = folderName,
    ) else null

    return if (pileId != null
        && !pileName.isNullOrEmpty()
        && pileColorCode != null
        && pileIcon != null
        && contributionSource != null
    ) DateSeparatedTransactionEntryUiModel.PileContribution(
        id = transactionId,
        pileId = pileId,
        pileName = pileName,
        pileColorCode = pileColorCode,
        pileIcon = pileIcon,
        movement = fundMovement,
        cycle = cycle,
        timestamp = transactionTimestamp,
        amount = transactionAmount,
        currency = Currency(currencyCode),
        excluded = excluded,
        source = contributionSource
    ) else DateSeparatedTransactionEntryUiModel.DateSeparatedTransactionItem(
        id = transactionId,
        note = transactionNote,
        amount = transactionAmount,
        currency = Currency(currencyCode),
        timestamp = transactionTimestamp,
        type = fundMovement,
        excluded = excluded,
        cycle = cycle,
        tag = tag,
        folder = folder,
        scheduleId = scheduleId
    )
}
