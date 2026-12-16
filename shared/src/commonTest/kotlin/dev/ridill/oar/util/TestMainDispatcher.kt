package dev.ridill.oar.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * Replaces [Dispatchers.Main] with [testDispatcher] between [set] (call it in `@BeforeTest`) and
 * [reset] (in `@AfterTest`). Only affects Main (for example `viewModelScope`); Dispatchers.IO and
 * Default are not replaced.
 */
class TestMainDispatcher(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) {
    fun set() = Dispatchers.setMain(testDispatcher)

    fun reset() = Dispatchers.resetMain()
}
