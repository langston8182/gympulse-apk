package com.gympulse.app.presentation.login

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gympulse.app.core.designsystem.components.BigActionButton
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.ambientGlow
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.data.remote.auth.CognitoAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LoginError { NOT_CONFIGURED, FAILED }

data class LoginState(val working: Boolean = false, val error: LoginError? = null)

@HiltViewModel
class LoginViewModel @Inject constructor(private val auth: CognitoAuth) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    /** The browser intent, or null (and an error) when this build has no Cognito pool. */
    fun signInIntent() = auth.signInIntent().also {
        _state.update { state -> if (it == null) state.copy(error = LoginError.NOT_CONFIGURED) else state.copy(working = true, error = null) }
    }

    fun onResult(resultCode: Int, data: android.content.Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            // Cancelled by the user: nothing to report.
            _state.update { it.copy(working = false) }
            return
        }
        viewModelScope.launch {
            val ok = auth.handleSignInResult(data)
            _state.update { it.copy(working = false, error = if (ok) null else LoginError.FAILED) }
        }
    }
}

/** Shown while no account is signed in (builds that use the Cognito login): the brand moment of the app. */
@Composable
fun LoginScreen(viewModel: LoginViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.onResult(result.resultCode, result.data)
    }
    val extended = GymPulseTheme.extendedColors
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .ambientGlow(extended.heat, intensity = 0.9f, breathing = true)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.xxl, vertical = Spacing.xxl),
    ) {
        Eyebrow("Carnet d'entraînement", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.weight(1f))
        Text(
            "GYMPULSE",
            style = MaterialTheme.typography.displayLarge.merge(TextStyle(brush = Brush.horizontalGradient(extended.heat))),
            maxLines = 1,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            "Chaque série compte.",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(Spacing.lg))
        Text(
            "Connectez-vous pour retrouver vos séances et votre historique sur tous vos appareils.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        when (state.error) {
            LoginError.NOT_CONFIGURED -> ErrorText("La connexion n'est pas encore configurée pour cette version de l'application.")
            LoginError.FAILED -> ErrorText("La connexion a échoué. Vérifiez votre réseau et réessayez.")
            null -> Unit
        }
        if (state.working) {
            Row(
                Modifier.fillMaxWidth().height(64.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(28.dp))
                Spacer(Modifier.width(Spacing.md))
                Text("Connexion en cours…", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            BigActionButton(
                text = "Continuer avec Google",
                onClick = { viewModel.signInIntent()?.let(launcher::launch) },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.AutoMirrored.Rounded.Login,
            )
        }
        Spacer(Modifier.height(Spacing.md))
        Text(
            "Vos données restent disponibles hors ligne.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.lg),
    )
}
