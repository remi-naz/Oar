package dev.ridill.oar.core.ui.util

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlinx.serialization.Serializable

/**
 * Serializable so ViewModels can keep it in saved state. Resource IDs are only stable within one
 * build, which is all saved state needs: it never outlives an app update.
 */
@Serializable
sealed class UiText {
    abstract val isErrorText: Boolean

    @Serializable
    data class StringResource(
        @StringRes val resId: Int,
        override val isErrorText: Boolean = false,
        val args: List<String> = emptyList()
    ) : UiText()

    @Serializable
    data class DynamicString(
        val message: String,
        override val isErrorText: Boolean = false
    ) : UiText()

    @Serializable
    data class PluralResource(
        @PluralsRes val resId: Int,
        val count: Int,
        val args: List<String>
    ) : UiText() {
        constructor(@PluralsRes resId: Int, count: Int, vararg args: String) :
            this(resId, count, args.toList())

        override val isErrorText: Boolean get() = false
    }

    companion object {
        fun empty(): UiText = DynamicString("")
    }

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> message
        is StringResource -> stringResource(resId, *(args.toTypedArray()))
        is PluralResource -> pluralStringResource(resId, count, *(args.toTypedArray()))
    }

    fun asString(context: Context): String = when (this) {
        is DynamicString -> message
        is StringResource -> context.getString(resId, *(args.toTypedArray()))
        is PluralResource -> context.resources.getQuantityString(resId, count, *(args.toTypedArray()))
    }
}