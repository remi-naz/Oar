package dev.ridill.oar.statistics.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Drag-to-reorder for a [LazyGridState] driven purely by `pointerInput` on a drag handle.
 *
 * Items are identified by their grid key. Only keys accepted by [isDraggable] take part, so
 * non-card items (headers, empty state) are never swapped. The dragged item is drawn at its
 * dragged position through [translationFor] while the other items animate via `animateItem()`.
 *
 * Usage: call [onDragStart], [onDrag] and [onDragEnd] from a `detectDragGestures` on the handle,
 * apply [translationFor] in a `graphicsLayer` on the item, and perform the actual reorder in
 * [onSwap]. This class only decides *when* two items should swap, it never edits the list.
 *
 * @property gridState State of the grid being reordered, used to read item positions and scroll.
 * @property scope Scope the auto-scroll loop runs in.
 * @property autoScrollThresholdPx Distance from the top or bottom edge of the grid, in pixels,
 * within which dragging starts scrolling the grid.
 * @property autoScrollStepPx Pixels the grid scrolls per frame while auto-scrolling.
 * @property settleAnimationSpec Animation used to move a dropped item from where it was released
 * into its slot.
 * @property handleAnchorPx Offset from the dragged item's top edge to the finger, in pixels.
 * The handle sits at the top-left of the item, so this is about half the handle height. Auto-scroll
 * is decided from the finger, not from the (possibly very tall) item bounds.
 * @property isDraggable Whether the grid item with the given key may take part in a swap.
 * @property onSwap Called when the dragged item should take the place of another one.
 * [fromKey] is the dragged item's key and [toKey] the key of the item it was dragged over.
 */
@Stable
internal class GridDragState(
    private val gridState: LazyGridState,
    private val scope: CoroutineScope,
    private val autoScrollThresholdPx: Float,
    private val autoScrollStepPx: Float,
    private val handleAnchorPx: Float,
    private val settleAnimationSpec: AnimationSpec<Offset>,
    private val isDraggable: (key: Any) -> Boolean,
    private val onSwap: (fromKey: String, toKey: String) -> Unit
) {
    /** Key of the item currently being dragged, `null` when nothing is being dragged. */
    var draggingKey: String? by mutableStateOf(null)
        private set

    /** Top-left of the dragged item following the finger, in grid viewport coordinates. */
    private var dragTopLeft by mutableStateOf(Offset.Zero)

    /**
     * Layout offset of the dragged item at the last swap. Layout info lags one frame behind a
     * swap, so further swaps are ignored until the item has actually moved to its new slot.
     * Without this the same pair would be swapped back and forth.
     */
    private var offsetAtLastSwap: IntOffset? = null

    /** The running auto-scroll loop, alive only for the duration of a drag. */
    private var autoScrollJob: Job? = null

    /**
     * Key of the item that was just dropped and is animating into its slot, `null` otherwise.
     * Kept separate from [draggingKey] so a drop no longer counts as an active drag (no swaps,
     * no auto-scroll) while the item is still visually in motion.
     */
    private var settlingKey: String? by mutableStateOf(null)

    /** Remaining translation of the [settlingKey] item, animated from the drop point to zero. */
    private val settleOffset = Animatable(Offset.Zero, Offset.VectorConverter)

    /** The running settle animation, cancelled if a new drag starts before it finishes. */
    private var settleJob: Job? = null

    /**
     * Starts dragging the item with [key]. Ignored if that item is not currently laid out.
     * Also starts the auto-scroll loop.
     */
    fun onDragStart(key: String) {
        val info = infoFor(key) ?: return
        // A new drag takes over from any drop that is still settling
        settleJob?.cancel()
        settlingKey = null
        draggingKey = key
        dragTopLeft = info.offset.toOffset()
        offsetAtLastSwap = null
        autoScrollJob?.cancel()
        autoScrollJob = scope.launch { runAutoScroll() }
    }

    /** Moves the dragged item by [delta] pixels and swaps it with whatever it now overlaps. */
    fun onDrag(delta: Offset) {
        if (draggingKey == null) return
        dragTopLeft += delta
        swapIfNeeded()
    }

    /**
     * Ends the drag, whether it was released or cancelled, and stops auto-scrolling. The dropped
     * item then animates from where it was released into its slot instead of snapping.
     */
    fun onDragEnd() {
        val key = draggingKey ?: return
        autoScrollJob?.cancel()
        autoScrollJob = null
        // How far the item is from its slot at the moment of release
        val residual = infoFor(key)?.let { dragTopLeft - it.offset.toOffset() } ?: Offset.Zero
        draggingKey = null
        offsetAtLastSwap = null
        dragTopLeft = Offset.Zero

        settlingKey = key
        settleJob?.cancel()
        settleJob = scope.launch {
            settleOffset.snapTo(residual)
            settleOffset.animateTo(
                targetValue = Offset.Zero,
                animationSpec = settleAnimationSpec
            )
            settlingKey = null
        }
    }

    /**
     * Whether the item with [key] is being dragged or is still settling after a drop. Such an
     * item is positioned by [translationFor], so it should be drawn on top and must not also use
     * the grid's own placement animation.
     */
    fun isDragged(key: Any): Boolean = key == draggingKey || key == settlingKey

    /**
     * Translation to apply to the item with [key]. While dragged it places the item under the
     * finger, and it stays correct after a swap moves the slot underneath the finger. After a
     * drop it animates back to zero. Zero for every other item. Always relative to the item's
     * current layout slot.
     */
    fun translationFor(key: Any): Offset = when (key) {
        draggingKey -> infoFor(key)?.let { dragTopLeft - it.offset.toOffset() } ?: Offset.Zero
        settlingKey -> settleOffset.value
        else -> Offset.Zero
    }

    /** Layout info of the visible grid item with [key], `null` if it is scrolled out of view. */
    private fun infoFor(key: Any): LazyGridItemInfo? =
        gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    /**
     * Swaps the dragged item with the draggable item its centre is currently over, if any.
     * Skipped while a previous swap has not been laid out yet, see [offsetAtLastSwap].
     */
    private fun swapIfNeeded() {
        val key = draggingKey ?: return
        val dragged = infoFor(key) ?: return
        if (offsetAtLastSwap != null) {
            if (dragged.offset == offsetAtLastSwap) return
            offsetAtLastSwap = null
        }
        val center = dragTopLeft + dragged.size.toSize().center()
        val target = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.key != key && isDraggable(it.key) && it.bounds().contains(center)
        } ?: return
        offsetAtLastSwap = dragged.offset
        onSwap(key, target.key as String)
    }

    /**
     * Scrolls the grid every frame while the finger is within [autoScrollThresholdPx] of the top
     * or bottom edge, so items can be dragged beyond the visible area. Runs until cancelled.
     */
    private suspend fun runAutoScroll() {
        // withFrameNanos is cancellable, so cancelling autoScrollJob ends this loop
        while (true) {
            val key = draggingKey ?: return
            val info = infoFor(key)
            if (info != null) {
                val viewportHeight = gridState.layoutInfo.viewportSize.height
                // Follow the finger (the handle sits at the card's top-left), not the card's
                // bounds: a tall card would otherwise always count as "near the edge"
                val pointerY = dragTopLeft.y + handleAnchorPx
                val step = when {
                    pointerY < autoScrollThresholdPx -> -autoScrollStepPx
                    pointerY > viewportHeight - autoScrollThresholdPx -> autoScrollStepPx
                    else -> 0f
                }
                if (step != 0f) {
                    gridState.scrollBy(step)
                    // The finger did not move but the content did, so a swap may now be due
                    swapIfNeeded()
                }
            }
            withFrameNanos { }
        }
    }
}

/** Pixel offset as a floating point [Offset]. */
private fun IntOffset.toOffset() = Offset(x.toFloat(), y.toFloat())

/** Pixel size as a floating point [Size]. */
private fun IntSize.toSize() = Size(width.toFloat(), height.toFloat())

/** Centre point of a rectangle of this size whose top-left is at the origin. */
private fun Size.center() = Offset(width / 2f, height / 2f)

/** Bounds of the item in grid viewport coordinates. */
private fun LazyGridItemInfo.bounds() = Rect(offset.toOffset(), size.toSize())

/**
 * Remembers a [GridDragState] for [gridState]. The callbacks are read through
 * `rememberUpdatedState`, so passing new lambdas never recreates the state or interrupts a drag.
 * The settle animation comes from the theme's spatial motion spec, so it follows the app's motion.
 *
 * @param isDraggable Whether the grid item with the given key may take part in a swap.
 * @param onSwap Called when the dragged item should take the place of another one, see
 * [GridDragState.onSwap].
 */
@Composable
internal fun rememberGridDragState(
    gridState: LazyGridState,
    isDraggable: (key: Any) -> Boolean,
    onSwap: (fromKey: String, toKey: String) -> Unit,
    settleAnimationSpec: FiniteAnimationSpec<Offset> = MaterialTheme.motionScheme.defaultSpatialSpec<Offset>()
): GridDragState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentIsDraggable by rememberUpdatedState(isDraggable)
    val currentOnSwap by rememberUpdatedState(onSwap)
    return remember(gridState, density, settleAnimationSpec) {
        GridDragState(
            gridState = gridState,
            scope = scope,
            autoScrollThresholdPx = with(density) { 72.dp.toPx() },
            autoScrollStepPx = with(density) { 12.dp.toPx() },
            handleAnchorPx = with(density) { 24.dp.toPx() },
            settleAnimationSpec = settleAnimationSpec,
            isDraggable = { currentIsDraggable(it) },
            onSwap = { from, to -> currentOnSwap(from, to) }
        )
    }
}
