package dev.ridill.oar.settings.data

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.settings.data.local.entity.CurrencyListEntity

fun Currency.toEntity(): CurrencyListEntity = CurrencyListEntity(
    currencyCode = currencyCode,
    displayName = displayName
)