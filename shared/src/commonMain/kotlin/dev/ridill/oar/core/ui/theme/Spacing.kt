package dev.ridill.oar.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Oar's spacing scale: padding, gaps, `Arrangement.spacedBy` and `Spacer` sizes, on a 4 dp grid.
 * The steps run from [extraSmall] (4 dp) to [extraExtraLarge] (48 dp); the aliases
 * ([screenPadding], [screenVerticalPadding], [sectionGap], [itemGap], [cardPadding]) name a step
 * by what it is for. Read it through [MaterialTheme.spacing]; never write a dp literal for
 * spacing (`UI-01`). Sizes that are not spacing (widths, heights, strokes, touch targets) are
 * named properties instead (`UI-02`).
 *
 * Public so that `app` (and later Swift code) can read it; only `OarTheme` creates it, so the
 * constructor and `LocalSpacing` stay internal.
 */
@Immutable
class Spacing internal constructor() {

    /** 4 dp. The tightest gap: an icon and its label, lines inside a chip or a legend entry. */
    val extraSmall: Dp = 4.dp

    /** 8 dp. Between related items in a row, column or list, and the vertical padding of compact rows. */
    val small: Dp = 8.dp

    /** 12 dp. Between [small] and [medium]: padding around dividers and inside compact containers. */
    val smallIncreased: Dp = 12.dp

    /** 16 dp. The default: screen edges, card padding and the gap between sections. */
    val medium: Dp = 16.dp

    /** 20 dp. Between [medium] and [large], for a container that needs a little more room than a card. */
    val mediumIncreased: Dp = 20.dp

    /** 24 dp. Padding of dialogs, onboarding pages and hero blocks, and the gap between major blocks. */
    val large: Dp = 24.dp

    /** 32 dp. Space around illustrations and empty states. */
    val extraLarge: Dp = 32.dp

    /** 48 dp. The largest step: separates a screen's hero area from the content below it. */
    val extraExtraLarge: Dp = 48.dp

    /** Horizontal padding between a screen's edge and its content, and a list's start and end content padding. */
    val screenPadding: Dp get() = medium

    /** Vertical gap between the sections or form fields of a screen, sheet or dialog. */
    val sectionGap: Dp get() = medium

    /** Gap between the items of a list, row or group inside one section. */
    val itemGap: Dp get() = small

    /** Padding inside a card or tile. */
    val cardPadding: Dp get() = medium

    /** Vertical padding above and below a screen's content, inside its scroll container. */
    val screenVerticalPadding: Dp get() = medium
}

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** The current [Spacing], provided by `OarTheme`. */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
