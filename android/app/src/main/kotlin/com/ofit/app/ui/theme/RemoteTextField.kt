package com.ofit.app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Focus is on an element that takes the left/right arrows for itself (a text field, a slider, the
 * workout's seek bar). The app root's left-edge handling must leave those keys alone. One state per
 * kind, so a focus move between two of them cannot leave a stale value behind.
 */
val LocalTextFieldFocused = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }
val LocalSliderFocused = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }
val LocalSeekFocused = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

/**
 * A text field on a TV remote (issue #2). Moving the remote's focus through a search box must not
 * throw a keyboard over the screen, nor trap the remote (a text field takes the arrows for its
 * cursor). So until OK is pressed on it, the field is just a stop on the way: the arrows move on,
 * and OK opens the keyboard. While typing, left and right move the cursor and up and down leave.
 * Touch is unchanged.
 *
 * OK again while typing leaves the field and hides the keyboard, so a remote with no escape key is
 * never stuck inside one: without it the only way out was to move the focus away, and a field that
 * had taken the arrows could not be left at all.
 */
fun Modifier.remoteTextField(): Modifier = composed {
    val keyboard = LocalSoftwareKeyboardController.current
    val inputMode = LocalInputModeManager.current
    val focusManager = LocalFocusManager.current
    // Captured here: a focus handler cannot read a CompositionLocal itself.
    val textFieldFocused = LocalTextFieldFocused.current
    var typing by remember { mutableStateOf(false) }
    this
        .onFocusChanged { state ->
            textFieldFocused.value = state.isFocused
            if (!state.isFocused) typing = false
            else if (inputMode.inputMode == InputMode.Keyboard && !typing) keyboard?.hide()
        }
        .onPreviewKeyEvent { e ->
            if (inputMode.inputMode != InputMode.Keyboard) return@onPreviewKeyEvent false
            val direction = when (e.key) {
                Key.DirectionUp -> FocusDirection.Up
                Key.DirectionDown -> FocusDirection.Down
                Key.DirectionLeft -> if (typing) null else FocusDirection.Left
                Key.DirectionRight -> if (typing) null else FocusDirection.Right
                else -> null
            }
            val ok = e.key == Key.DirectionCenter || e.key == Key.Enter || e.key == Key.NumPadEnter
            // Back leaves typing as well, for remotes that have a dedicated Back key.
            val back = e.key == Key.Back
            when {
                direction != null -> {
                    if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
                    true
                }
                ok && !typing -> {
                    if (e.type == KeyEventType.KeyUp) { typing = true; keyboard?.show() }
                    true
                }
                // OK or Back while typing: stop typing, hide the keyboard, and let the arrows move
                // the focus on again. The field keeps focus, so the remote is not thrown elsewhere.
                (ok || back) && typing -> {
                    if (e.type == KeyEventType.KeyUp) { typing = false; keyboard?.hide() }
                    true
                }
                else -> false
            }
        }
}

/**
 * A slider on a TV remote (issue #5): Material's slider takes Up and Down to change its value, so a
 * remote that reached it could never leave, and the music apps listed below the sound sliders were
 * out of reach. With the remote, Up and Down move on and Left and Right still change the value.
 * Touch is unchanged.
 */
fun Modifier.remoteSlider(): Modifier = composed {
    val inputMode = LocalInputModeManager.current
    val focusManager = LocalFocusManager.current
    // Captured here: a focus handler cannot read a CompositionLocal itself.
    val sliderFocused = LocalSliderFocused.current
    this
        .onFocusChanged { sliderFocused.value = it.isFocused }
        .onPreviewKeyEvent { e ->
            if (inputMode.inputMode != InputMode.Keyboard) return@onPreviewKeyEvent false
        val direction = when (e.key) {
            Key.DirectionUp -> FocusDirection.Up
            Key.DirectionDown -> FocusDirection.Down
            else -> return@onPreviewKeyEvent false
        }
        if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
        true
    }
}
