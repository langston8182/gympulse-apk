package com.gympulse.app.presentation.settings

import android.Manifest
import android.net.Uri
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Schedule
import com.gympulse.app.data.health.HealthConnectAvailability
import com.gympulse.app.data.health.HealthConnectExporter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.LiveDot
import com.gympulse.app.core.designsystem.theme.DarkColors
import com.gympulse.app.core.designsystem.theme.LightColors
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gympulse.app.BuildConfig
import com.gympulse.app.data.remote.auth.AuthProvider
import androidx.compose.foundation.text.selection.SelectionContainer
import com.gympulse.app.core.designsystem.components.ConfirmDialog
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.EvoTopBar
import com.gympulse.app.core.designsystem.components.IconBadge
import com.gympulse.app.core.designsystem.components.ListRow
import com.gympulse.app.core.designsystem.components.LocalSnackbarHostState
import com.gympulse.app.core.designsystem.components.PillSelector
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.core.util.label
import com.gympulse.app.domain.model.ThemeMode
import com.gympulse.app.domain.model.UserPreferences
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.data.local.db.GymPulseDatabase
import com.gympulse.app.data.remote.api.GymPulseApi
import com.gympulse.app.data.remote.auth.AccountManager
import com.gympulse.app.data.sync.SyncEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.gympulse.app.data.sync.SyncError
import com.gympulse.app.data.sync.SyncState
import com.gympulse.app.domain.repository.DemoDataRepository
import androidx.compose.material.icons.rounded.Sync
import java.text.DateFormat
import java.util.Date
import com.gympulse.app.domain.repository.LocationRepository
import com.gympulse.app.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private val restOptions = listOf(30, 45, 60, 90, 120, 150, 180, 240)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
    private val demoData: DemoDataRepository,
    private val locationRepository: LocationRepository,
    private val syncEngine: SyncEngine,
    private val accountManager: AccountManager,
    private val database: GymPulseDatabase,
    private val api: GymPulseApi,
    private val auth: AuthProvider,
    val healthConnect: HealthConnectExporter,
) : ViewModel() {
    /** Shown on non-production builds: the id the API stores the data under. */
    val apiUserId: String? get() = auth.userId()

    val accountEmail: StateFlow<String?> = accountManager.email
    val supportsSignOut: Boolean = accountManager.supportsSignOut

    val deletingAccount = MutableStateFlow(false)

    /** Deletes the account on the server first (nothing is lost locally if that fails), then wipes this device. */
    fun deleteAccount(onResult: (Boolean) -> Unit) {
        if (deletingAccount.value) return
        deletingAccount.value = true
        viewModelScope.launch {
            val ok = runCatching { api.deleteAccount() }.isSuccess
            if (ok) signOut()
            deletingAccount.value = false
            onResult(ok)
        }
    }

    /** Signs out and wipes this device: the next account must never see (or upload) these data. */
    fun signOut() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { database.clearAllTables() }
            preferences.applyFromServer(UserPreferences())
            accountManager.signOut()
        }
    }

    val syncState: StateFlow<SyncState> = syncEngine.state
    val pendingCount = syncEngine.pendingCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
    val failedCount = syncEngine.failedCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun syncNow() {
        viewModelScope.launch {
            syncEngine.retryFailed()
            syncEngine.sync(includeHistory = true)
        }
    }

    val prefs: StateFlow<UserPreferences> = preferences.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())
    val hasDemo = MutableStateFlow<Boolean?>(null)
    val demoWorking = MutableStateFlow(false)

    init {
        refreshDemo()
    }

    private fun refreshDemo() {
        viewModelScope.launch { hasDemo.value = demoData.hasDemoContent() }
    }

    fun hasLocationPermission() = locationRepository.hasLocationPermission()

    fun setTheme(mode: ThemeMode) = launch { preferences.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = launch { preferences.setDynamicColor(enabled) }
    fun setUnit(unit: WeightUnit) = launch { preferences.setWeightUnit(unit) }
    fun setRest(seconds: Int) = launch { preferences.setDefaultRestSeconds(seconds) }
    fun setSound(enabled: Boolean) = launch { preferences.setSoundEnabled(enabled) }
    fun setVibration(enabled: Boolean) = launch { preferences.setVibrationEnabled(enabled) }
    fun setKeepScreenOn(enabled: Boolean) = launch { preferences.setKeepScreenOn(enabled) }
    fun setVolumeKeysControlRest(enabled: Boolean) = launch { preferences.setVolumeKeysControlRest(enabled) }
    fun setGuidedBreathing(enabled: Boolean) = launch { preferences.setGuidedBreathing(enabled) }

    fun setReminder(enabled: Boolean, days: Set<Int>, hour: Int, minute: Int) = launch { preferences.setReminder(enabled, days, hour, minute) }

    /** Turning the export on starts from now: past workouts are not sent without being asked. */
    fun setHealthConnect(enabled: Boolean) = launch { preferences.setHealthConnect(enabled, System.currentTimeMillis()) }
    fun setWeeklyGoal(goal: Int) = launch { preferences.setWeeklyGoal(goal) }

    fun setAutoDetect(enabled: Boolean) = launch {
        if (enabled) locationRepository.enableAutoDetection() else preferences.setAutoDetectLocation(false)
    }

    fun deleteDemo(onDone: (Boolean) -> Unit) = runDemo(onDone) { demoData.deleteDemoContent() }

    private fun runDemo(onDone: (Boolean) -> Unit, block: suspend () -> Unit) {
        if (demoWorking.value) return
        demoWorking.value = true
        viewModelScope.launch {
            val success = runCatching { block() }.isSuccess
            hasDemo.value = demoData.hasDemoContent()
            demoWorking.value = false
            onDone(success)
        }
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}

private fun Context.granted(permission: String) = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenLocations: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val hasDemo by viewModel.hasDemo.collectAsStateWithLifecycle()
    val demoWorking by viewModel.demoWorking.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    var resumeTick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeTick++ }
    val locationGranted = remember(resumeTick) { viewModel.hasLocationPermission() }
    val notificationsGranted = remember(resumeTick) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || context.granted(Manifest.permission.POST_NOTIFICATIONS)
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        resumeTick++
        if (it.values.any { granted -> granted }) viewModel.setAutoDetect(true)
    }
    var showTimePicker by remember { mutableStateOf(false) }
    var healthMessage by remember { mutableStateOf<String?>(null) }
    val reminderNotificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        resumeTick++
        if (granted) viewModel.setReminder(true, prefs.reminderDays, prefs.reminderHour, prefs.reminderMinute)
    }
    val healthLauncher = rememberLauncherForActivityResult(viewModel.healthConnect.requestPermissionContract()) { granted ->
        if (granted.containsAll(viewModel.healthConnect.permissions)) {
            healthMessage = null
            viewModel.setHealthConnect(true)
        } else {
            healthMessage = "Autorisation refusée : les séances ne sont pas envoyées à Health Connect."
        }
    }
    var confirmDeleteDemo by remember { mutableStateOf(false) }
    var confirmSignOut by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }
    val deletingAccount by viewModel.deletingAccount.collectAsStateWithLifecycle()

    Scaffold(topBar = { EvoTopBar("Paramètres", onBack = onBack) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.gutter).padding(top = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            SettingsSection("Apparence") {
                Text("Thème", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(Spacing.md))
                ThemePicker(prefs.themeMode, viewModel::setTheme)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(Modifier.height(Spacing.sm))
                    SettingsDivider()
                    SwitchRow("Couleurs dynamiques (Material You)", "Utilise les couleurs de votre fond d'écran", Icons.Rounded.Palette, prefs.dynamicColor, viewModel::setDynamicColor)
                }
            }
            SettingsSection("Unités") {
                PillSelector(WeightUnit.entries, prefs.weightUnit, viewModel::setUnit, label = { if (it == WeightUnit.KG) "Kilogrammes (kg)" else "Livres (lb)" })
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "Les charges sont stockées en kg et converties à l'affichage : changer d'unité ne modifie pas vos données.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SettingsSection("Entraînement") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Timer, size = 36.dp, tint = GymPulseTheme.extendedColors.rest)
                    Spacer(Modifier.size(Spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text("Repos par défaut", style = MaterialTheme.typography.titleSmall)
                        Text("Appliqué aux nouveaux exercices", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(Formatters.seconds(prefs.defaultRestSeconds), style = MaterialTheme.typography.titleLarge.merge(TabularNumbers))
                }
                Spacer(Modifier.height(Spacing.md))
                PillSelector((restOptions + prefs.defaultRestSeconds).distinct().sorted(), prefs.defaultRestSeconds, viewModel::setRest, label = { Formatters.seconds(it) })
                Spacer(Modifier.height(Spacing.sm))
                SettingsDivider()
                SwitchRow("Son de fin de repos", null, Icons.AutoMirrored.Rounded.VolumeUp, prefs.soundEnabled, viewModel::setSound)
                SettingsDivider()
                SwitchRow("Vibrations", "Alerte 10 s avant la fin du repos, fin de repos et retours haptiques", Icons.Rounded.Vibration, prefs.vibrationEnabled, viewModel::setVibration)
                SettingsDivider()
                SwitchRow("Garder l'écran allumé", "Pendant une séance", Icons.Rounded.ScreenLockPortrait, prefs.keepScreenOn, viewModel::setKeepScreenOn)
                SettingsDivider()
                SwitchRow(
                    "Boutons de volume pendant le repos",
                    "Volume + / − ajoute ou retire 15 s. Sur ce téléphone uniquement.",
                    Icons.Rounded.SettingsRemote,
                    prefs.volumeKeysControlRest,
                    viewModel::setVolumeKeysControlRest,
                )
                SettingsDivider()
                SwitchRow(
                    "Respiration guidée",
                    "Inspirez 5 s, expirez 5 s pendant le repos. Aussi activable depuis le minuteur.",
                    Icons.Rounded.Air,
                    prefs.guidedBreathing,
                    viewModel::setGuidedBreathing,
                )
                SettingsDivider()
                Row(Modifier.fillMaxWidth().padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Flag, size = 36.dp)
                    Spacer(Modifier.size(Spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text("Objectif hebdomadaire", style = MaterialTheme.typography.titleSmall)
                        Text("${prefs.weeklyGoal} séance(s) par semaine", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalIconButton(onClick = { viewModel.setWeeklyGoal(prefs.weeklyGoal - 1) }, enabled = prefs.weeklyGoal > 1) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Diminuer l'objectif")
                    }
                    Text(
                        "${prefs.weeklyGoal}",
                        style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(36.dp),
                    )
                    FilledTonalIconButton(onClick = { viewModel.setWeeklyGoal(prefs.weeklyGoal + 1) }, enabled = prefs.weeklyGoal < 14) {
                        Icon(Icons.Rounded.Add, contentDescription = "Augmenter l'objectif")
                    }
                }
            }
            SettingsSection("Localisation") {
                SwitchRow(
                    "Détection automatique du lieu",
                    if (locationGranted) "Autorisation accordée" else "Autorisation non accordée",
                    Icons.Rounded.MyLocation,
                    prefs.autoDetectLocation,
                ) { enabled ->
                    if (enabled && !locationGranted) {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    } else {
                        viewModel.setAutoDetect(enabled)
                    }
                }
                if (!locationGranted) {
                    TextButton(onClick = {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }) { Text("Autoriser l'accès à la position") }
                }
                SettingsDivider()
                ListRow(
                    title = "Gérer les lieux",
                    leading = { IconBadge(Icons.Rounded.Place, size = 36.dp) },
                    trailing = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                    onClick = onOpenLocations,
                )
            }
            SettingsSection("Rappels et intégrations") {
                SwitchRow(
                    "Rappel d'entraînement",
                    "Les jours choisis, tant que l'objectif de la semaine n'est pas atteint. Sur ce téléphone uniquement.",
                    Icons.Rounded.Alarm,
                    prefs.reminderEnabled,
                ) { enabled ->
                    if (enabled && !notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        reminderNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.setReminder(enabled, prefs.reminderDays, prefs.reminderHour, prefs.reminderMinute)
                    }
                }
                if (prefs.reminderEnabled) {
                    Spacer(Modifier.height(Spacing.sm))
                    ReminderDays(prefs.reminderDays) { days -> viewModel.setReminder(true, days, prefs.reminderHour, prefs.reminderMinute) }
                    Spacer(Modifier.height(Spacing.sm))
                    ListRow(
                        title = "Heure du rappel",
                        subtitle = "%02d h %02d".format(prefs.reminderHour, prefs.reminderMinute),
                        leading = { IconBadge(Icons.Rounded.Schedule, size = 36.dp) },
                        trailing = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                        onClick = { showTimePicker = true },
                    )
                }
                SettingsDivider()
                ListRow(
                    title = "Tuile « Séance »",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        "Démarrez ou reprenez une séance depuis le volet des réglages rapides"
                    } else {
                        "Ajoutez-la depuis le volet des réglages rapides (crayon de modification)"
                    },
                    leading = { IconBadge(Icons.Rounded.Dashboard, size = 36.dp) },
                    trailing = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        { Icon(Icons.Rounded.Add, null) }
                    } else {
                        null
                    },
                    onClick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        { requestAddTile(context) }
                    } else {
                        null
                    },
                )
                SettingsDivider()
                val availability = remember(resumeTick) { viewModel.healthConnect.availability() }
                SwitchRow(
                    "Health Connect",
                    when (availability) {
                        HealthConnectAvailability.AVAILABLE -> "Envoie vos séances terminées vers vos apps santé (durée et nom, en écriture seule)"
                        HealthConnectAvailability.UPDATE_REQUIRED -> "Mettez à jour Health Connect pour l'utiliser"
                        HealthConnectAvailability.UNAVAILABLE -> "Non disponible sur cet appareil"
                    },
                    Icons.Rounded.MonitorHeart,
                    prefs.healthConnectEnabled,
                ) { enabled ->
                    when {
                        !enabled -> viewModel.setHealthConnect(false)
                        availability == HealthConnectAvailability.AVAILABLE -> healthLauncher.launch(viewModel.healthConnect.permissions)
                        availability == HealthConnectAvailability.UPDATE_REQUIRED -> runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                        else -> healthMessage = "Health Connect n'est pas disponible sur cet appareil."
                    }
                }
                healthMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = Spacing.xs))
                }
            }
            SettingsSection("Notifications") {
                ListRow(
                    title = if (notificationsGranted) "Notifications autorisées" else "Notifications désactivées",
                    subtitle = "Suivi de séance et alerte de fin de repos, même écran verrouillé",
                    leading = {
                        IconBadge(
                            Icons.Rounded.Notifications,
                            tint = if (notificationsGranted) GymPulseTheme.extendedColors.success else GymPulseTheme.extendedColors.warning,
                            size = 36.dp,
                        )
                    },
                    trailing = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { context.startActivity(intent) }
                    },
                )
            }
            if (viewModel.supportsSignOut) SettingsSection("Compte") {
                val email by viewModel.accountEmail.collectAsStateWithLifecycle()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.AccountCircle, size = 36.dp)
                    Spacer(Modifier.size(Spacing.md))
                    Text(
                        email?.let { "Connecté avec $it" } ?: "Connecté",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(Spacing.lg))
                OutlinedButton(onClick = { confirmSignOut = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Se déconnecter")
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { confirmDeleteAccount = true },
                    enabled = !deletingAccount,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (deletingAccount) "Suppression en cours…" else "Supprimer mon compte", color = MaterialTheme.colorScheme.error)
                }
            }
            SettingsSection("Synchronisation") {
                val sync by viewModel.syncState.collectAsStateWithLifecycle()
                val pending by viewModel.pendingCount.collectAsStateWithLifecycle()
                val failed by viewModel.failedCount.collectAsStateWithLifecycle()
                val status = when {
                    sync.running -> "Synchronisation en cours…"
                    sync.error == SyncError.UNAUTHORIZED -> "Connexion refusée par le serveur (authentification requise)."
                    sync.error == SyncError.OFFLINE -> "Hors ligne : les modifications seront envoyées au retour du réseau."
                    sync.error != null -> "Le serveur a rencontré une erreur, nouvel essai automatique."
                    sync.lastSyncAt != null -> "Synchronisé à ${DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(sync.lastSyncAt!!))}."
                    else -> "Pas encore synchronisé."
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiveDot(
                        color = when {
                            sync.error != null -> MaterialTheme.colorScheme.error
                            sync.running -> MaterialTheme.colorScheme.primary
                            else -> GymPulseTheme.extendedColors.success
                        },
                        animated = sync.running,
                    )
                    Spacer(Modifier.size(Spacing.sm))
                    Text(
                        "Environnement : ${BuildConfig.API_ENV}. $status",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (sync.error == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                    )
                }
                if (BuildConfig.API_ENV != "prod") {
                    viewModel.apiUserId?.let { id ->
                        SelectionContainer {
                            Text(
                                "Identifiant API : $id",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (pending > 0 || failed > 0) {
                    Text(
                        buildString {
                            if (pending > 0) append("$pending modification(s) en attente. ")
                            if (failed > 0) append("$failed refusée(s) par le serveur.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(Spacing.md))
                OutlinedButton(onClick = viewModel::syncNow, enabled = !sync.running, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.Rounded.Sync, null)
                    Spacer(Modifier.size(8.dp))
                    Text("Synchroniser maintenant")
                }
            }
            if (hasDemo == true || demoWorking) SettingsSection("Données de démonstration") {
                Text(
                    "Des séances, programmes, lieux et un historique fictifs, marqués « Démo », sont présents sur votre compte. Vos propres données ne sont pas touchées.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Spacing.md))
                if (demoWorking) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.size(10.dp))
                        Text("Traitement en cours…")
                    }
                } else {
                    OutlinedButton(onClick = { confirmDeleteDemo = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Icon(Icons.Rounded.DeleteSweep, null)
                        Spacer(Modifier.size(8.dp))
                        Text("Supprimer les données de démonstration")
                    }
                }
            }
            SettingsSection("À propos") {
                ListRow(
                    title = "GymPulse ${BuildConfig.VERSION_NAME}",
                    subtitle = "Fonctionne hors ligne : vos modifications sont synchronisées avec votre compte GymPulse. Les photos personnelles restent sur cet appareil.",
                    leading = { IconBadge(Icons.Rounded.CloudOff, size = 36.dp) },
                )
            }
            Spacer(Modifier.height(Spacing.xxl))
        }
    }

    if (confirmDeleteAccount) {
        ConfirmDialog(
            title = "Supprimer définitivement votre compte ?",
            message = "Toutes vos données (séances, programmes, lieux, exercices, historique) seront effacées de GymPulse, sur ce téléphone et sur le serveur. Cette action est irréversible.",
            confirmLabel = "Supprimer mon compte",
            destructive = true,
            onConfirm = {
                confirmDeleteAccount = false
                viewModel.deleteAccount { ok ->
                    if (!ok) scope.launch { snackbar.showSnackbar("Suppression impossible : vérifiez votre connexion et réessayez.") }
                }
            },
            onDismiss = { confirmDeleteAccount = false },
        )
    }

    if (confirmSignOut) {
        ConfirmDialog(
            title = "Se déconnecter ?",
            message = "Les données de ce téléphone seront effacées. Elles restent sur votre compte et reviendront à la prochaine connexion. Les modifications pas encore synchronisées seront perdues.",
            confirmLabel = "Se déconnecter",
            destructive = true,
            onConfirm = {
                confirmSignOut = false
                viewModel.signOut()
            },
            onDismiss = { confirmSignOut = false },
        )
    }

    if (showTimePicker) {
        val timeState = androidx.compose.material3.rememberTimePickerState(prefs.reminderHour, prefs.reminderMinute, is24Hour = true)
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Heure du rappel") },
            text = { androidx.compose.material3.TimePicker(state = timeState) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.setReminder(true, prefs.reminderDays, timeState.hour, timeState.minute)
                    showTimePicker = false
                }) { Text("Valider") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showTimePicker = false }) { Text("Annuler") } },
        )
    }
    if (confirmDeleteDemo) {
        ConfirmDialog(
            title = "Supprimer les données de démonstration ?",
            message = "Les séances, programmes, lieux et l'historique de démonstration seront supprimés. Vos créations et la bibliothèque d'exercices sont conservées.",
            confirmLabel = "Supprimer",
            destructive = true,
            onConfirm = {
                confirmDeleteDemo = false
                viewModel.deleteDemo { ok -> scope.launch { snackbar.showSnackbar(if (ok) "Données de démonstration supprimées" else "Échec : serveur injoignable") } }
            },
            onDismiss = { confirmDeleteDemo = false },
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Eyebrow(title, modifier = Modifier.padding(start = Spacing.xs).semantics { heading() })
        EvoCard(contentPadding = PaddingValues(Spacing.lg), content = content)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(Modifier.padding(vertical = Spacing.xs), color = GymPulseTheme.extendedColors.hairline)
}

/** Light / dark / system as three miniature screens rather than words. */
@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).forEach { mode ->
            ThemeSwatch(mode, mode == selected, { onSelect(mode) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ThemeSwatch(mode: ThemeMode, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else GymPulseTheme.extendedColors.hairline,
        label = "swatch-border",
    )
    Column(
        modifier
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.78f)
                .clip(shape)
                .border(if (selected) 2.dp else 1.dp, borderColor, shape),
        ) {
            when (mode) {
                ThemeMode.LIGHT -> MiniScreen(LightColors, Modifier.fillMaxSize())
                ThemeMode.DARK -> MiniScreen(DarkColors, Modifier.fillMaxSize())
                ThemeMode.SYSTEM -> Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) { MiniScreen(LightColors, Modifier.requiredWidth(80.dp).fillMaxHeight().align(Alignment.TopStart)) }
                    Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) { MiniScreen(DarkColors, Modifier.requiredWidth(80.dp).fillMaxHeight().align(Alignment.TopEnd)) }
                }
            }
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            mode.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A tiny abstract screen painted with [scheme]: header bar, heat hero, two cards. */
@Composable
private fun MiniScreen(scheme: ColorScheme, modifier: Modifier = Modifier) {
    val heat = GymPulseTheme.extendedColors.heat
    Column(
        modifier.background(scheme.background).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.fillMaxWidth(0.55f).height(6.dp).clip(CircleShape).background(scheme.onBackground.copy(alpha = 0.8f)))
        Box(Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(6.dp)).background(Brush.horizontalGradient(heat)))
        repeat(2) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(scheme.surfaceContainer)
                    .border(0.5.dp, scheme.outlineVariant, RoundedCornerShape(5.dp)),
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, size = 36.dp, tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.size(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.size(Spacing.sm))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Seven day chips, Monday first. At least one day stays selected. */
@Composable
private fun ReminderDays(days: Set<Int>, onChange: (Set<Int>) -> Unit) {
    val haptics = com.gympulse.app.core.designsystem.components.rememberEvoHaptics()
    val names = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        names.forEachIndexed { index, name ->
            val day = index + 1
            val selected = day in days
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surfaceContainerHigh)
                    .toggleable(value = selected, role = Role.Checkbox) {
                        val updated = if (selected) days - day else days + day
                        if (updated.isNotEmpty()) {
                            haptics.toggle(!selected)
                            onChange(updated)
                        }
                    }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    name.first().toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Android 13+: the system asks the user to add the tile to the quick settings, in one tap. */
private fun requestAddTile(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    runCatching {
        val manager = context.getSystemService(android.app.StatusBarManager::class.java)
        manager.requestAddTileService(
            android.content.ComponentName(context, com.gympulse.app.service.WorkoutTileService::class.java),
            "Séance",
            android.graphics.drawable.Icon.createWithResource(context, com.gympulse.app.R.drawable.ic_stat_gympulse),
            context.mainExecutor,
        ) { }
    }
}
