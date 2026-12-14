package dev.ridill.oar.core.ui.resources

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertWithMessage
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.allPluralStringResources
import dev.ridill.oar.shared.resources.allStringResources
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Checks that every string copied to Compose Resources reads exactly like the Android string it
 * replaces, with and without format arguments. Removed with the Android copies.
 */
@RunWith(RobolectricTestRunner::class)
class StringParityTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun argsFor(template: String): Array<Any> =
        if (template.contains("%1\$d") || template.contains("%d")) arrayOf(7, 9)
        else arrayOf("First", "Second")

    @Test
    fun strings_matchAndroid() = runTest {
        val strings = Res.allStringResources
        assertWithMessage("string count").that(strings).isNotEmpty()
        strings.forEach { (key, res) ->
            val id = context.resources.getIdentifier(key, "string", context.packageName)
            assertWithMessage("Android string for $key").that(id).isNotEqualTo(0)
            val template = context.getString(id)
            // Placeholders are spelled %1$s in Compose Resources, so only compare plain text raw
            if (!template.contains('%')) {
                assertWithMessage(key).that(getString(res)).isEqualTo(template)
            }
            val args = argsFor(template)
            assertWithMessage("$key with args")
                .that(getString(res, *args))
                .isEqualTo(context.getString(id, *args))
        }
    }

    @Test
    fun plurals_matchAndroid() = runTest {
        Res.allPluralStringResources.forEach { (key, res) ->
            val id = context.resources.getIdentifier(key, "plurals", context.packageName)
            assertWithMessage("Android plural for $key").that(id).isNotEqualTo(0)
            listOf(0, 1, 2, 5).forEach { count ->
                assertWithMessage("$key x$count")
                    .that(getPluralString(res, count, count))
                    .isEqualTo(context.resources.getQuantityString(id, count, count))
            }
        }
    }
}
