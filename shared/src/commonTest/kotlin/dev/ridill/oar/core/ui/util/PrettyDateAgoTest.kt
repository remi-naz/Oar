package dev.ridill.oar.core.ui.util

import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.days_past
import dev.ridill.oar.shared.resources.today
import dev.ridill.oar.util.assertThat
import kotlin.test.Test
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class PrettyDateAgoTest {

    private val formatter = PlatformFormatting.dateFormatter("en-US")

    @Test
    fun prettyDateAgo_today() {
        val result = formatter.prettyDateAgo(DateUtil.dateNow())
        assertThat(result).isInstanceOf(UiText.StringResource::class)
        assertThat((result as UiText.StringResource).resource).isEqualTo(Res.string.today)
    }

    @Test
    fun prettyDateAgo_withinThreeDays_isPlural() {
        val result = formatter.prettyDateAgo(DateUtil.dateNow().minus(2, DateTimeUnit.DAY))
        assertThat(result).isInstanceOf(UiText.PluralResource::class)
        result as UiText.PluralResource
        assertThat(result.resource).isEqualTo(Res.plurals.days_past)
        assertThat(result.count).isEqualTo(2)
        assertThat(result.args.toList()).containsExactly("2")
    }

    @Test
    fun prettyDateAgo_older_isLongDate() {
        val older = DateUtil.dateNow().minus(10, DateTimeUnit.DAY)
        val result = formatter.prettyDateAgo(older)
        assertThat(result).isEqualTo(UiText.DynamicString(formatter.format(older, DatePattern.LongDate)))
    }

    @Test
    fun prettyDateAgo_future_isEmpty() {
        val result = formatter.prettyDateAgo(DateUtil.dateNow().plus(1, DateTimeUnit.DAY))
        assertThat(result).isEqualTo(UiText.DynamicString(""))
    }
}
