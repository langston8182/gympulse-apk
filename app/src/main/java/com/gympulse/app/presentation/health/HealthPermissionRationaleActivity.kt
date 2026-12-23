package com.gympulse.app.presentation.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.domain.model.ThemeMode

/** Shown by Health Connect when the user asks why GymPulse wants to write health data. */
class HealthPermissionRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymPulseTheme(themeMode = ThemeMode.SYSTEM) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.systemBarsPadding().padding(24.dp), verticalArrangement = Arrangement.Center) {
                        Eyebrow("Health Connect", color = MaterialTheme.colorScheme.primary)
                        Text("Vos séances dans vos apps santé", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "GymPulse écrit uniquement la durée et le nom de vos séances terminées, comme séances de musculation. " +
                                "Rien n'est lu dans Health Connect et rien n'est partagé avec d'autres personnes. " +
                                "Vous pouvez arrêter à tout moment dans les réglages de GymPulse ou de Health Connect.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(32.dp))
                        BigActionButton("Compris", onClick = { finish() })
                    }
                }
            }
        }
    }
}
