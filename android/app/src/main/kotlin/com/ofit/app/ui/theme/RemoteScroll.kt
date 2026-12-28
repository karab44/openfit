package com.ofit.app.ui.theme

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * TV focus-scroll: a column that scrolls itself when a focusable element inside it gains focus and
 * is near (or beyond) an edge, so every control stays reachable with the D-pad.
 *
 * The container's coordinates are captured with [onGloballyPositioned] placed BEFORE
 * [verticalScroll] in the modifier chain: the scroll node places its child at `yOffset = -scroll`
 * inside its layout block, so the container's own position stays at the viewport while the content
 * moves — [LayoutCoordinates.localBoundingBoxOf] then returns the element's visual position.
 */
class FocusScrollTarget(
    val scroll: ScrollState,
    private val edgeMarginPx: Float,
    private val onScrollTo: (Float) -> Unit,
) {
    var containerCoords: LayoutCoordinates? = null

    /** [rect] is the focused element's visual bounds in the viewport. */
    fun onFocused(rect: Rect) {
        val coords = containerCoords ?: return
        val viewport = scroll.viewportSize.toFloat()
        when {
            rect.top < edgeMarginPx ->
                onScrollTo((scroll.value - (edgeMarginPx - rect.top)).coerceAtLeast(0f))
            rect.bottom > viewport - edgeMarginPx ->
                onScrollTo((scroll.value + (rect.bottom - (viewport - edgeMarginPx))).coerceAtMost(scroll.maxValue.toFloat()))
        }
    }
}

/** The enclosing [FocusScrollColumn]'s target, or null outside one (dialogs are untouched). */
val LocalFocusScrollTarget = staticCompositionLocalOf<FocusScrollTarget?> { null }

/**
 * A [Column] that scrolls when a focusable element inside it gains focus.
 *
 * Apply [focusScrollReporter] to the focusable elements inside to enable focus-based scrolling.
 */
@Composable
fun FocusScrollColumn(
    scroll: ScrollState,
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    var job: Job? = remember { null }
    val density = LocalDensity.current
    val target = remember(scroll) {
        FocusScrollTarget(scroll, edgeMarginPx = with(density) { 24.dp.toPx() }) { value ->
            job?.cancel()
            job = scope.launch { scroll.animateScrollTo(value.toInt()) }
        }
    }
    Column(
        modifier = modifier
            .onGloballyPositioned { target.containerCoords = it }
            .verticalScroll(scroll),
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
    ) {
        CompositionLocalProvider(LocalFocusScrollTarget provides target) {
            content()
        }
    }
}

/**
 * Reports focus changes to the enclosing [FocusScrollColumn]'s [FocusScrollTarget].
 *
 * Apply as the outermost modifier of a focusable element (Button, Switch, FilterChip, …) inside a
 * [FocusScrollColumn]. Outside one it is a no-op.
 */
@Composable
fun Modifier.focusScrollReporter(): Modifier = composed {
    val target = LocalFocusScrollTarget.current ?: return@composed this
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    this
        .onGloballyPositioned { coords = it }
        .onFocusChanged { focused ->
            if (focused.hasFocus) {
                val c = coords ?: return@onFocusChanged
                val container = target.containerCoords ?: return@onFocusChanged
                target.onFocused(container.localBoundingBoxOf(c, clipBounds = false))
            }
        }
}
