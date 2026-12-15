package dev.ridill.oar.core.ui.resources

import androidx.compose.ui.graphics.Color
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileEntryUiModel
import dev.ridill.oar.tags.domain.model.Tag
import dev.ridill.oar.tags.domain.model.TagInfo
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.TagIndicator
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel

// Models store ARGB color codes; Compose colors are made here

internal val Tag.color: Color
    get() = Color(colorCode)

internal val TagInfo.color: Color
    get() = Color(colorCode)

internal val TagIndicator.color: Color
    get() = Color(colorCode)

internal val MoneyPileDetails.color: Color
    get() = Color(colorCode)

internal val MoneyPileEntryUiModel.MoneyPileWithSavedAmount.color: Color
    get() = Color(colorCode)

internal val TransactionEntryUiModel.PileContribution.pileColor: Color
    get() = Color(pileColorCode)

internal val DateSeparatedTransactionEntryUiModel.PileContribution.pileColor: Color
    get() = Color(pileColorCode)
