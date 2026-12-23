package com.gympulse.app.presentation

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.domain.model.MuscleGroup
import com.gympulse.app.domain.model.PersonalRecord
import com.gympulse.app.domain.model.RecordType
import com.gympulse.app.domain.model.ThemeMode
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.stats.ActivityCalendar
import com.gympulse.app.domain.stats.LoadSuggestion
import com.gympulse.app.presentation.progress.ActivityHeatmap
import com.gympulse.app.presentation.progress.MuscleMap
import com.gympulse.app.presentation.workout.LoadSuggestionCard
import com.gympulse.app.presentation.workout.RecordBanner
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h1600dp-xxhdpi")
class MotivationUiTest {

    @get:Rule
    val compose = createComposeRule()

    private val record = PersonalRecord(
        exerciseId = 1, exerciseName = "Squat barre", type = RecordType.MAX_WEIGHT, value = 105.0, previousValue = 100.0,
        repetitions = 5, weightKg = 105.0, achievedAt = 0, executionId = 1,
    )

    private fun content(theme: ThemeMode, onApply: () -> Unit = {}) {
        val zone = ZoneId.of("Europe/Paris")
        val now = 1_798_020_000_000L
        val starts = (0 until 140).filter { it % 3 != 1 && (it / 7) % 6 != 5 }.map { now - it * 86_400_000L * 2 / 3 * 3 / 2 }
        val calendar = ActivityCalendar.build(starts + starts.take(10), now, zone)
        compose.setContent {
            GymPulseTheme(themeMode = theme) {
                Column(
                    Modifier.width(400.dp).background(MaterialTheme.colorScheme.background).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    RecordBanner(record, WeightUnit.KG, onDismiss = {})
                    LoadSuggestionCard(LoadSuggestion(32.5, 30.0, 3, 12), WeightUnit.KG, perImplement = false, onApply = onApply)
                    ActivityHeatmap(calendar)
                    MuscleMap(
                        listOf(
                            MuscleGroup.CHEST to 40, MuscleGroup.QUADRICEPS to 32, MuscleGroup.BACK to 24, MuscleGroup.SHOULDERS to 18,
                            MuscleGroup.TRICEPS to 12, MuscleGroup.BICEPS to 10, MuscleGroup.GLUTES to 8, MuscleGroup.HAMSTRINGS to 6, MuscleGroup.ABS to 4,
                        ),
                    )
                }
            }
        }
    }

    private fun save(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(System.getProperty("java.io.tmpdir"), "gympulse-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun motivationComponentsRenderInDarkTheme() {
        var applied = 0
        content(ThemeMode.DARK) { applied++ }
        compose.onNodeWithText("NOUVEAU RECORD · CHARGE MAX").assertIsDisplayed()
        compose.onNodeWithText("Tentez 32,5 kg").assertIsDisplayed()
        compose.onNodeWithText("3 × 12 réussies à 30 kg la dernière fois").assertIsDisplayed()
        compose.onNodeWithText("Appliquer").performClick()
        assertEquals(1, applied)
        compose.onNodeWithText("Votre année").assertIsDisplayed()
        save("motivation-dark")
    }

    @Test
    fun motivationComponentsRenderInLightTheme() {
        content(ThemeMode.LIGHT)
        save("motivation-light")
    }
}
