package dev.ridill.oar.core.domain.model

import kotlinx.serialization.Serializable

/**
 * Text to show the user, as a string resource ID or a ready string. Resolved in the UI layer by
 * `asString()` in core/ui/util/UiTextResolver.kt.
 *
 * Serializable so ViewModels can keep it in saved state. Resource IDs are only stable within one
 * build, which is all saved state needs: it never outlives an app update.
 */
@Serializable
sealed class UiText {
    abstract val isErrorText: Boolean

    @Serializable
    data class StringResource(
        val resId: Int,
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
        val resId: Int,
        val count: Int,
        val args: List<String>
    ) : UiText() {
        constructor(resId: Int, count: Int, vararg args: String) :
            this(resId, count, args.toList())

        override val isErrorText: Boolean get() = false
    }

    companion object {
        fun empty(): UiText = DynamicString("")
    }
}
