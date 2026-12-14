package dev.ridill.oar.core.ui.util

import androidx.compose.runtime.Composable
import dev.ridill.oar.core.domain.model.UiText
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.DynamicString -> message
    is UiText.StringResource -> stringResource(resource, *(args.toTypedArray()))
    is UiText.PluralResource -> pluralStringResource(resource, count, *(args.toTypedArray()))
}

/** Reads the text outside composition, for example in a coroutine that shows a snackbar. */
suspend fun UiText.getString(): String = when (this) {
    is UiText.DynamicString -> message
    is UiText.StringResource -> getString(resource, *(args.toTypedArray()))
    is UiText.PluralResource -> getPluralString(resource, count, *(args.toTypedArray()))
}
