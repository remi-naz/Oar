package dev.ridill.oar.core.domain.util

import kotlin.coroutines.cancellation.CancellationException

internal val Double.Companion.Zero: Double get() = 0.0
fun Double?.orZero(): Double = this ?: Double.Zero
internal inline fun Double.ifInfinite(value: () -> Double): Double = if (this.isInfinite()) value() else this
internal inline fun Double.ifNaN(value: () -> Double): Double = if (this.isNaN()) value() else this

internal val Float.Companion.Zero: Float get() = 0f
val Float.Companion.One: Float get() = 1f
fun Float?.orZero(): Float = this ?: Float.Zero
internal inline fun Float.ifNaN(value: () -> Float): Float = if (this.isNaN()) value() else this

internal val Int.Companion.Zero: Int get() = 0
val Int.Companion.One: Int get() = 1
fun Int?.orZero(): Int = this ?: Int.Zero

internal val Long.Companion.Zero: Long get() = 0L
fun Long?.orZero(): Long = this ?: Long.Zero

@PublishedApi
internal val String.Companion.Empty: String get() = ""
internal val String.Companion.WhiteSpace: String get() = " "
internal val String.Companion.NewLine: String get() = "\n"

internal fun String.capitalizeFirstChar(): String =
    this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

internal fun List<String>.joinToCapitalizedString(): String = buildString {
    this@joinToCapitalizedString.forEach { word ->
        if (word.length == 1) {
            append(word.uppercase())
        } else {
            append(
                word.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase()
                    else it.toString()
                }
            )
        }
        if (word != this@joinToCapitalizedString.lastOrNull()) append(String.WhiteSpace)
    }
}

internal fun Boolean?.orFalse(): Boolean = this ?: false
internal fun Boolean?.orTrue(): Boolean = this ?: true

internal fun <T> Set<T>.addOrRemove(element: T): Set<T> =
    if (element in this) this - element
    else this + element

fun <T> T.isAnyOf(vararg elements: T): Boolean = elements.any { it == this }

fun Throwable.rethrowIfCoroutineCancellation() {
    if (this is CancellationException) throw this
}
