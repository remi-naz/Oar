package dev.ridill.oar.core.ui.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.ridill.oar.core.domain.model.UiText

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.DynamicString -> message
    is UiText.StringResource -> stringResource(resId, *(args.toTypedArray()))
    is UiText.PluralResource -> pluralStringResource(resId, count, *(args.toTypedArray()))
}

fun UiText.asString(context: Context): String = when (this) {
    is UiText.DynamicString -> message
    is UiText.StringResource -> context.getString(resId, *(args.toTypedArray()))
    is UiText.PluralResource -> context.resources.getQuantityString(resId, count, *(args.toTypedArray()))
}
