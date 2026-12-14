package dev.ridill.oar.core.data.db

import androidx.sqlite.execSQL
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.data.service.JdkUnicodeNormalizer
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TagTrigramMigrationTest {

    private val trigramGenerator = TrigramGenerator(TextNormalizer(JdkUnicodeNormalizer()))

    @get:Rule
    val helper = driverMigrationTestHelper(
        dbName = "tag-trigram-migration-test",
        autoMigrationSpecs = listOf(TagTrigramBackfillSpec(trigramGenerator))
    )

    @Test
    fun migrate11To12_backfillsTrigramsForExistingTags() {
        val tags = listOf(
            1L to "Food Out",
            2L to "Transport",
            3L to "Café"
        )

        helper.createDatabase(11).apply {
            tags.forEach { (id, name) ->
                execSQL(
                    "INSERT INTO tag_table (id, name, color_code, created_timestamp, is_excluded) " +
                        "VALUES ($id, '$name', 0, '2024-01-01T00:00:00Z', 0)"
                )
            }
            close()
        }

        val migrated = helper.runMigrationsAndValidate(12, emptyList())

        tags.forEach { (id, name) ->
            val actual = migrated
                .queryAll("SELECT trigram FROM tag_trigram WHERE tagId = $id") { it.getText(0) }
                .toSet()
            assertThat(actual).isEqualTo(trigramGenerator.forName(name))
        }
    }
}
