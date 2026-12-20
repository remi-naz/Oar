package dev.ridill.oar.util

import kotlin.reflect.KClass
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/*
 * A small subset of Truth's assertThat API, built on kotlin.test so the tests that moved from
 * app/src/test keep their assertions unchanged and run on every target. Truth itself is JVM only.
 * Only the checks the tests use are here; add one when a test needs it.
 */

fun <T> assertThat(actual: T): Subject<T> = Subject(actual)

fun assertThat(actual: Boolean?): BooleanSubject = BooleanSubject(actual)

fun assertThat(actual: String?): StringSubject = StringSubject(actual)

fun <T> assertThat(actual: Iterable<T>?): IterableSubject<T> = IterableSubject(actual)

fun <T : Comparable<T>> assertThat(actual: T?): ComparableSubject<T> = ComparableSubject(actual)

fun <K, V> assertThat(actual: Map<K, V>?): MapSubject<K, V> = MapSubject(actual)

open class Subject<T>(protected val actual: T) {
    fun isEqualTo(expected: Any?) = assertEquals(expected, actual as Any?)

    fun isNotEqualTo(unexpected: Any?) =
        assertTrue(actual != unexpected, "Expected not to be <$unexpected>")

    fun isNull() = assertNull(actual)

    fun isNotNull() {
        assertNotNull(actual)
    }

    fun isInstanceOf(type: KClass<*>) =
        assertTrue(type.isInstance(actual), "Expected <$actual> to be an instance of ${type.simpleName}")
}

class BooleanSubject(actual: Boolean?) : Subject<Boolean?>(actual) {
    fun isTrue() = assertTrue(actual == true, "Expected true but was <$actual>")

    fun isFalse() = assertFalse(actual != false, "Expected false but was <$actual>")
}

class StringSubject(actual: String?) : Subject<String?>(actual) {
    fun contains(expected: String) =
        assertTrue(actual?.contains(expected) == true, "Expected <$actual> to contain <$expected>")

    fun doesNotContain(unexpected: String) =
        assertFalse(actual?.contains(unexpected) == true, "Expected <$actual> not to contain <$unexpected>")

    fun startsWith(prefix: String) =
        assertTrue(actual?.startsWith(prefix) == true, "Expected <$actual> to start with <$prefix>")

    fun isEmpty() = assertTrue(actual?.isEmpty() == true, "Expected empty but was <$actual>")

    fun isNotEmpty() = assertTrue(actual?.isNotEmpty() == true, "Expected not empty but was <$actual>")
}

class ComparableSubject<T : Comparable<T>>(actual: T?) : Subject<T?>(actual) {
    private fun value(): T = actual ?: fail("Expected a value but was null")

    fun isGreaterThan(other: T) =
        assertTrue(value() > other, "Expected <$actual> to be greater than <$other>")

    fun isLessThan(other: T) =
        assertTrue(value() < other, "Expected <$actual> to be less than <$other>")

    fun isAtLeast(other: T) =
        assertTrue(value() >= other, "Expected <$actual> to be at least <$other>")

    fun isAtMost(other: T) =
        assertTrue(value() <= other, "Expected <$actual> to be at most <$other>")
}

class IterableSubject<T>(actual: Iterable<T>?) : Subject<Iterable<T>?>(actual) {
    private fun items(): List<T> = actual?.toList() ?: fail("Expected an iterable but was null")

    fun isEmpty() = assertTrue(items().isEmpty(), "Expected empty but was <${items()}>")

    fun isNotEmpty() = assertTrue(items().isNotEmpty(), "Expected not empty")

    fun hasSize(size: Int) = assertEquals(size, items().size, "Size of <${items()}>")

    fun contains(element: Any?) =
        assertTrue(element in items(), "Expected <${items()}> to contain <$element>")

    fun doesNotContain(element: Any?) =
        assertFalse(element in items(), "Expected <${items()}> not to contain <$element>")

    fun containsAtLeastElementsIn(expected: Iterable<*>) {
        val missing = expected.filter { it !in items() }
        assertTrue(missing.isEmpty(), "Expected <${items()}> to contain <$missing>")
    }

    fun containsAtLeast(vararg expected: Any?) = containsAtLeastElementsIn(expected.toList())

    /** Same elements, same number of times each, in any order; call [Ordered.inOrder] to check order too. */
    fun containsExactlyElementsIn(expected: Iterable<*>): Ordered {
        val actualItems = items()
        val expectedItems = expected.toList()
        assertTrue(
            sameElements(actualItems, expectedItems),
            "Expected exactly <$expectedItems> but was <$actualItems>"
        )
        return Ordered { assertEquals(expectedItems, actualItems as List<Any?>, "Order") }
    }

    fun containsExactly(vararg expected: Any?): Ordered = containsExactlyElementsIn(expected.toList())

    private fun sameElements(a: List<Any?>, b: List<Any?>): Boolean =
        a.size == b.size && a.groupingBy { it }.eachCount() == b.groupingBy { it }.eachCount()
}

class MapSubject<K, V>(actual: Map<K, V>?) : Subject<Map<K, V>?>(actual) {
    /** The same entries and no others, given as key, value, key, value. */
    fun containsExactly(vararg keysAndValues: Any?) {
        require(keysAndValues.size % 2 == 0) { "Give keys and values in pairs" }
        val expected = keysAndValues.toList().chunked(2).associate { (key, value) -> key to value }
        assertEquals(expected, actual as Map<Any?, Any?>?)
    }
}

fun interface Ordered {
    fun inOrder()
}
