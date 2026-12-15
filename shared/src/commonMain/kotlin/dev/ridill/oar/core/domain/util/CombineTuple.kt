package dev.ridill.oar.core.domain.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Combines flows into a tuple that call sites destructure, like the JVM-only flow-combinetuple-kt
// library this replaces. Each emits the latest value of every flow, as kotlinx combine does.

internal data class Tuple4<out T1, out T2, out T3, out T4>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4
)

internal data class Tuple5<out T1, out T2, out T3, out T4, out T5>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5
)

internal data class Tuple6<out T1, out T2, out T3, out T4, out T5, out T6>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6
)

internal data class Tuple7<out T1, out T2, out T3, out T4, out T5, out T6, out T7>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7
)

internal data class Tuple8<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8
)

internal data class Tuple9<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9
)

internal data class Tuple10<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10
)

internal data class Tuple11<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10, out T11>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10,
    val t11: T11
)

internal data class Tuple12<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10, out T11, out T12>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10,
    val t11: T11,
    val t12: T12
)

internal data class Tuple13<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10, out T11, out T12, out T13>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10,
    val t11: T11,
    val t12: T12,
    val t13: T13
)

internal data class Tuple14<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10, out T11, out T12, out T13, out T14>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10,
    val t11: T11,
    val t12: T12,
    val t13: T13,
    val t14: T14
)

internal data class Tuple15<out T1, out T2, out T3, out T4, out T5, out T6, out T7, out T8, out T9, out T10, out T11, out T12, out T13, out T14, out T15>(
    val t1: T1,
    val t2: T2,
    val t3: T3,
    val t4: T4,
    val t5: T5,
    val t6: T6,
    val t7: T7,
    val t8: T8,
    val t9: T9,
    val t10: T10,
    val t11: T11,
    val t12: T12,
    val t13: T13,
    val t14: T14,
    val t15: T15
)

internal fun <T1, T2> combineTuple(f1: Flow<T1>, f2: Flow<T2>): Flow<Pair<T1, T2>> =
    combine(f1, f2) { t1, t2 -> Pair(t1, t2) }

internal fun <T1, T2, T3> combineTuple(f1: Flow<T1>, f2: Flow<T2>, f3: Flow<T3>): Flow<Triple<T1, T2, T3>> =
    combine(f1, f2, f3) { t1, t2, t3 -> Triple(t1, t2, t3) }

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>
): Flow<Tuple4<T1, T2, T3, T4>> = combine(listOf(f1, f2, f3, f4)) { values ->
    Tuple4(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>
): Flow<Tuple5<T1, T2, T3, T4, T5>> = combine(listOf(f1, f2, f3, f4, f5)) { values ->
    Tuple5(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>
): Flow<Tuple6<T1, T2, T3, T4, T5, T6>> = combine(listOf(f1, f2, f3, f4, f5, f6)) { values ->
    Tuple6(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>
): Flow<Tuple7<T1, T2, T3, T4, T5, T6, T7>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7)) { values ->
    Tuple7(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>
): Flow<Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8)) { values ->
    Tuple8(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>
): Flow<Tuple9<T1, T2, T3, T4, T5, T6, T7, T8, T9>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9)) { values ->
    Tuple9(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>
): Flow<Tuple10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10)) { values ->
    Tuple10(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>,
    f11: Flow<T11>
): Flow<Tuple11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11)) { values ->
    Tuple11(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10,
        values[10] as T11
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>,
    f11: Flow<T11>,
    f12: Flow<T12>
): Flow<Tuple12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12)) { values ->
    Tuple12(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10,
        values[10] as T11,
        values[11] as T12
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>,
    f11: Flow<T11>,
    f12: Flow<T12>,
    f13: Flow<T13>
): Flow<Tuple13<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13)) { values ->
    Tuple13(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10,
        values[10] as T11,
        values[11] as T12,
        values[12] as T13
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>,
    f11: Flow<T11>,
    f12: Flow<T12>,
    f13: Flow<T13>,
    f14: Flow<T14>
): Flow<Tuple14<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13, f14)) { values ->
    Tuple14(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10,
        values[10] as T11,
        values[11] as T12,
        values[12] as T13,
        values[13] as T14
    )
}

@Suppress("UNCHECKED_CAST")
internal fun <T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15> combineTuple(
    f1: Flow<T1>,
    f2: Flow<T2>,
    f3: Flow<T3>,
    f4: Flow<T4>,
    f5: Flow<T5>,
    f6: Flow<T6>,
    f7: Flow<T7>,
    f8: Flow<T8>,
    f9: Flow<T9>,
    f10: Flow<T10>,
    f11: Flow<T11>,
    f12: Flow<T12>,
    f13: Flow<T13>,
    f14: Flow<T14>,
    f15: Flow<T15>
): Flow<Tuple15<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15>> = combine(listOf(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13, f14, f15)) { values ->
    Tuple15(
        values[0] as T1,
        values[1] as T2,
        values[2] as T3,
        values[3] as T4,
        values[4] as T5,
        values[5] as T6,
        values[6] as T7,
        values[7] as T8,
        values[8] as T9,
        values[9] as T10,
        values[10] as T11,
        values[11] as T12,
        values[12] as T13,
        values[13] as T14,
        values[14] as T15
    )
}
