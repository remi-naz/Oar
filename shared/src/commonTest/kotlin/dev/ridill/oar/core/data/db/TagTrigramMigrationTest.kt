package dev.ridill.oar.core.data.db

import androidx.sqlite.execSQL
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import kotlin.test.Test

class TagTrigramMigrationTest : PlatformTest() {

    private val trigramGenerator =
        TrigramGenerator(TextNormalizer(PlatformFormatting.unicodeNormalizer()))

    private val helper = driverMigrationTestHelper(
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

        helper.createDatabase(11).use { connection ->
            tags.forEach { (id, name) ->
                connection.execSQL(
                    "INSERT INTO tag_table (id, name, color_code, created_timestamp, is_excluded) " +
                        "VALUES ($id, '$name', 0, '2024-01-01T00:00:00Z', 0)"
                )
            }
        }

        helper.runMigrationsAndValidate(12, emptyList()).use { migrated ->
            tags.forEach { (id, name) ->
                val actual = migrated
                    .queryAll("SELECT trigram FROM tag_trigram WHERE tagId = $id") { it.getText(0) }
                    .toSet()
                assertThat(actual).isEqualTo(trigramGenerator.forName(name))
            }
        }
    }
}
