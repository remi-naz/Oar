package dev.ridill.oar.core.ui.util

import android.os.Parcel
import dev.ridill.oar.core.domain.model.Currency
import kotlinx.parcelize.Parceler

/**
 * Keeps [Currency] free of Android types while models containing it are still `@Parcelize`d.
 * Removed together with Parcelize in the Android-leakage cleanup phase.
 */
object CurrencyParceler : Parceler<Currency> {
    override fun create(parcel: Parcel): Currency = Currency(requireNotNull(parcel.readString()))

    override fun Currency.write(parcel: Parcel, flags: Int) {
        parcel.writeString(currencyCode)
    }
}
