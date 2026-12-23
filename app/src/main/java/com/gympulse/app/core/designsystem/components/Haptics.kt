package com.gympulse.app.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** Whether discrete haptic feedback is enabled (driven by the vibration preference). */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

class EvoHaptics(private val feedback: HapticFeedback, private val enabled: Boolean) {
    fun confirm() = perform(HapticFeedbackType.Confirm)
    fun reject() = perform(HapticFeedbackType.Reject)
    fun tick() = perform(HapticFeedbackType.SegmentTick)
    fun toggle(on: Boolean) = perform(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
    fun longPress() = perform(HapticFeedbackType.LongPress)

    /** Strong, distinctive pattern for an achievement (a personal record). */
    suspend fun celebrate() {
        perform(HapticFeedbackType.Confirm)
        kotlinx.coroutines.delay(140)
        perform(HapticFeedbackType.LongPress)
        kotlinx.coroutines.delay(110)
        perform(HapticFeedbackType.Confirm)
    }

    /** Light, frequent tick for continuous gestures such as scrubbing a value. */
    fun scrub() = perform(HapticFeedbackType.SegmentFrequentTick)

    private fun perform(type: HapticFeedbackType) {
        if (enabled) feedback.performHapticFeedback(type)
    }
}

@Composable
fun rememberEvoHaptics(): EvoHaptics {
    val feedback = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(feedback, enabled) { EvoHaptics(feedback, enabled) }
}
