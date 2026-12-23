package com.gympulse.app.domain.model

enum class ThemeMode { SYSTEM, DARK, LIGHT }

enum class WeightUnit(val symbol: String) {
    KG("kg"),
    LB("lb");

    fun fromKg(kg: Double): Double = if (this == KG) kg else kg / KG_PER_LB

    fun toKg(value: Double): Double = if (this == KG) value else value * KG_PER_LB

    /** Default increment used by the +/- weight steppers, expressed in this unit. */
    val step: Double get() = if (this == KG) 1.0 else 2.5

    companion object {
        const val KG_PER_LB = 0.45359237
    }
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val userName: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val defaultRestSeconds: Int = 90,
    val weeklyGoal: Int = 3,
    val autoDetectLocation: Boolean = true,
    val manualLocationId: Long? = null,
    /** Device-only: the volume up key adds 15 s to the rest (off by default, it would block the music volume). */
    val volumeKeysControlRest: Boolean = false,
    /** Device-only: a breathing guide is shown during rests. */
    val guidedBreathing: Boolean = false,
    /** Device-only: reminder on the chosen days when the weekly goal is not reached yet. */
    val reminderEnabled: Boolean = false,
    /** ISO days of the week (1 = Monday … 7 = Sunday). */
    val reminderDays: Set<Int> = setOf(1, 3, 5),
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    /** Device-only: finished workouts are written to Health Connect. */
    val healthConnectEnabled: Boolean = false,
    /** Workouts that ended after this instant (epoch ms) still have to be exported. */
    val healthConnectExportedUntil: Long = 0L,
)
