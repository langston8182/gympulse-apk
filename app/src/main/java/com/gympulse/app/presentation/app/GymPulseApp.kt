package com.gympulse.app.presentation.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.gympulse.app.core.designsystem.components.rememberEvoHaptics
import com.gympulse.app.core.designsystem.theme.Motion
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.platform.AppEntry
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gympulse.app.core.designsystem.components.LocalHapticsEnabled
import com.gympulse.app.core.designsystem.components.LocalSnackbarHostState
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.rememberTicker
import com.gympulse.app.core.designsystem.theme.TabularNumbers
import com.gympulse.app.core.navigation.CREATED_EXERCISE_ID_KEY
import com.gympulse.app.core.navigation.CompareWorkoutsRoute
import com.gympulse.app.core.navigation.EquipmentRoute
import com.gympulse.app.core.navigation.ExerciseDetailRoute
import com.gympulse.app.core.navigation.ExerciseEditRoute
import com.gympulse.app.core.navigation.ExerciseLibraryRoute
import com.gympulse.app.core.navigation.HistoryDetailRoute
import com.gympulse.app.core.navigation.HomeRoute
import com.gympulse.app.core.navigation.LocationEditRoute
import com.gympulse.app.core.navigation.LocationsRoute
import com.gympulse.app.core.navigation.OnboardingRoute
import com.gympulse.app.core.navigation.ProfileRoute
import com.gympulse.app.core.navigation.ProgramDetailRoute
import com.gympulse.app.core.navigation.ProgramEditRoute
import com.gympulse.app.core.navigation.ProgressRoute
import com.gympulse.app.core.navigation.SessionDetailRoute
import com.gympulse.app.core.navigation.SessionEditRoute
import com.gympulse.app.core.navigation.SessionsRoute
import com.gympulse.app.core.navigation.HelpRoute
import com.gympulse.app.core.navigation.SettingsRoute
import com.gympulse.app.core.navigation.WorkoutRoute
import com.gympulse.app.core.navigation.WorkoutSummaryRoute
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.presentation.equipment.EquipmentScreen
import com.gympulse.app.presentation.exercises.ExerciseEditScreen
import com.gympulse.app.presentation.exercises.ExerciseLibraryScreen
import com.gympulse.app.presentation.history.CompareWorkoutsScreen
import com.gympulse.app.presentation.history.HistoryDetailScreen
import com.gympulse.app.presentation.home.HomeScreen
import com.gympulse.app.presentation.locations.LocationEditScreen
import com.gympulse.app.presentation.locations.LocationsScreen
import com.gympulse.app.presentation.help.HelpScreen
import com.gympulse.app.presentation.login.LoginScreen
import com.gympulse.app.presentation.onboarding.OnboardingScreen
import com.gympulse.app.presentation.profile.ProfileScreen
import com.gympulse.app.presentation.programs.ProgramDetailScreen
import com.gympulse.app.presentation.programs.ProgramEditScreen
import com.gympulse.app.presentation.progress.ExerciseDetailScreen
import com.gympulse.app.presentation.progress.ProgressScreen
import com.gympulse.app.presentation.sessions.SessionDetailScreen
import com.gympulse.app.presentation.sessions.SessionEditScreen
import com.gympulse.app.presentation.sessions.SessionsScreen
import com.gympulse.app.presentation.settings.SettingsScreen
import com.gympulse.app.presentation.workout.WorkoutScreen
import com.gympulse.app.presentation.workout.WorkoutSummaryScreen
import kotlin.reflect.KClass

enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    HOME(HomeRoute, HomeRoute::class, "Aujourd'hui", Icons.Rounded.Today, Icons.Outlined.Today),
    PLANS(SessionsRoute, SessionsRoute::class, "Séances", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    PROGRESS(ProgressRoute, ProgressRoute::class, "Progrès", Icons.Rounded.Insights, Icons.Outlined.Insights),
    PROFILE(ProfileRoute, ProfileRoute::class, "Profil", Icons.Rounded.Person, Icons.Outlined.Person),
}

/** Entry requested from outside the app (launcher shortcut, widget), consumed once handled. */
data class PendingEntry(val entry: AppEntry, val sessionId: Long? = null)

private fun NavHostController.navigateTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun GymPulseApp(
    appViewModel: AppViewModel,
    openWorkoutRequested: Boolean,
    onOpenWorkoutConsumed: () -> Unit,
    entry: PendingEntry? = null,
    onEntryConsumed: () -> Unit = {},
) {
    val state by appViewModel.uiState.collectAsStateWithLifecycle()
    val signedIn by appViewModel.signedIn.collectAsStateWithLifecycle()
    if (state.loading) return
    if (!signedIn) {
        LoginScreen()
        return
    }

    val navController = rememberNavController()
    val snackbarHostState = LocalSnackbarHostState.current
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentTopLevel = TopLevelDestination.entries.firstOrNull { top -> destination?.hierarchy?.any { it.hasRoute(top.routeClass) } == true }
    val onWorkoutScreens = destination?.hasRoute(WorkoutRoute::class) == true || destination?.hasRoute(WorkoutSummaryRoute::class) == true
    val startDestination: Any = remember { if (state.preferences.onboardingCompleted) HomeRoute else OnboardingRoute }

    var alreadyActive by remember { mutableStateOf<AppEvent.WorkoutAlreadyActive?>(null) }
    var pendingStartId by remember { mutableLongStateOf(0L) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (pendingStartId != 0L) appViewModel.startWorkout(pendingStartId)
        pendingStartId = 0L
    }
    // Ask once, right after the onboarding, for the position used to detect the training place.
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        appViewModel.onAppOpened()
    }
    LaunchedEffect(state.preferences.onboardingCompleted, state.preferences.autoDetectLocation) {
        val flags = context.getSharedPreferences("gympulse_flags", Context.MODE_PRIVATE)
        if (state.preferences.onboardingCompleted && state.preferences.autoDetectLocation &&
            !appViewModel.hasLocationPermission() && !flags.getBoolean("location_permission_asked", false)
        ) {
            flags.edit().putBoolean("location_permission_asked", true).apply()
            locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }
    val startWorkout: (Long) -> Unit = { sessionId ->
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingStartId = sessionId
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            appViewModel.startWorkout(sessionId)
        }
    }

    LaunchedEffect(Unit) {
        appViewModel.eventFlow.collect { event ->
            when (event) {
                AppEvent.OpenWorkout -> navController.navigate(WorkoutRoute) { launchSingleTop = true }
                is AppEvent.WorkoutAlreadyActive -> alreadyActive = event
                is AppEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    LaunchedEffect(openWorkoutRequested, state.activeWorkout != null) {
        if (openWorkoutRequested) {
            if (state.activeWorkout != null) appViewModel.resumeWorkout()
            onOpenWorkoutConsumed()
        }
    }

    val quickStartViewModel: QuickStartViewModel = hiltViewModel()
    val quickStart by quickStartViewModel.state.collectAsStateWithLifecycle()
    var showQuickStart by rememberSaveable { mutableStateOf(false) }
    val haptics = rememberEvoHaptics()
    val onPulse: () -> Unit = {
        if (state.activeWorkout != null) appViewModel.resumeWorkout() else showQuickStart = true
    }
    val onPulseLong: () -> Unit = {
        val suggested = quickStart.suggestions.firstOrNull()?.session?.id
        if (suggested != null) startWorkout(suggested) else showQuickStart = true
    }

    // Launcher shortcuts and the home screen widget land here.
    LaunchedEffect(entry, state.preferences.onboardingCompleted) {
        val pending = entry ?: return@LaunchedEffect
        if (!state.preferences.onboardingCompleted) return@LaunchedEffect
        when (pending.entry) {
            AppEntry.QUICK_START -> if (state.activeWorkout != null) appViewModel.resumeWorkout() else showQuickStart = true
            AppEntry.START_SESSION -> pending.sessionId?.let(startWorkout) ?: run { showQuickStart = true }
            AppEntry.PLANS -> navController.navigateTopLevel(TopLevelDestination.PLANS)
            AppEntry.PROGRESS -> navController.navigateTopLevel(TopLevelDestination.PROGRESS)
        }
        onEntryConsumed()
    }

    CompositionLocalProvider(
        LocalWeightUnit provides state.preferences.weightUnit,
        LocalHapticsEnabled provides state.preferences.vibrationEnabled,
    ) {
        // Edge-to-edge windows do not resize for the keyboard: lift the whole screen above it so the
        // field being edited stays visible, and give the room back by hiding the bottom bar meanwhile.
        val keyboardVisible = WindowInsets.isImeVisible
        val wide = LocalConfiguration.current.screenWidthDp >= 600
        val showNavigation = currentTopLevel != null
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedVisibility(visible = wide && showNavigation, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
            PulseRail(
                current = currentTopLevel,
                onSelect = { navController.navigateTopLevel(it) },
                activeWorkout = state.activeWorkout,
                onPulse = onPulse,
                onPulseLong = onPulseLong,
            )
        }
        Scaffold(
            modifier = Modifier.weight(1f).imePadding(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = showNavigation && !keyboardVisible,
                    enter = slideInVertically(Motion.snappy()) { it } + fadeIn(),
                    exit = slideOutVertically(Motion.snappy()) { it } + fadeOut(),
                ) {
                    Column(Modifier.then(if (wide) Modifier.navigationBarsPadding() else Modifier)) {
                        val active = state.activeWorkout
                        if (active != null && !onWorkoutScreens) {
                            LiveWorkoutCapsule(
                                active,
                                now = appViewModel::now,
                                onClick = { appViewModel.resumeWorkout() },
                                modifier = Modifier.padding(top = 8.dp, bottom = if (wide) 12.dp else 0.dp),
                            )
                        }
                        if (!wide) {
                            PulseDock(
                                current = currentTopLevel,
                                onSelect = { navController.navigateTopLevel(it) },
                                activeWorkout = state.activeWorkout,
                                onPulse = onPulse,
                                onPulseLong = onPulseLong,
                            )
                        }
                    }
                }
            },
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.TopCenter,
            ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                // On wide screens, lists keep a readable width instead of stretching edge to edge.
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (wide && !onWorkoutScreens) Modifier.widthIn(max = Spacing.maxContentWidth) else Modifier),
                enterTransition = { fadeIn(tween(Motion.MEDIUM)) + slideInHorizontally(Motion.snappy()) { it / 8 } },
                exitTransition = { fadeOut(tween(Motion.SHORT)) + scaleOut(tween(Motion.MEDIUM), targetScale = 0.96f) },
                popEnterTransition = { fadeIn(tween(Motion.MEDIUM)) + scaleIn(tween(Motion.MEDIUM), initialScale = 0.96f) },
                popExitTransition = { fadeOut(tween(Motion.SHORT)) + slideOutHorizontally(Motion.snappy()) { it / 8 } },
            ) {
                composable<OnboardingRoute> {
                    OnboardingScreen(onFinished = {
                        navController.navigate(HomeRoute) { popUpTo(OnboardingRoute) { inclusive = true } }
                    })
                }
                composable<HomeRoute>(enterTransition = { fadeIn(tween(Motion.MEDIUM)) }, exitTransition = { fadeOut(tween(Motion.SHORT)) }) {
                    HomeScreen(
                        onStartWorkout = startWorkout,
                        onResumeWorkout = { appViewModel.resumeWorkout() },
                        onOpenSession = { navController.navigate(SessionDetailRoute(it)) },
                        onOpenSessions = { navController.navigateTopLevel(TopLevelDestination.PLANS) },
                        onOpenHistoryDetail = { navController.navigate(HistoryDetailRoute(it)) },
                        onOpenProgress = { navController.navigateTopLevel(TopLevelDestination.PROGRESS) },
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                        onManageLocations = { navController.navigate(LocationsRoute) },
                        onCreateSession = { navController.navigate(SessionEditRoute()) },
                    )
                }
                composable<SessionsRoute>(enterTransition = { fadeIn(tween(Motion.MEDIUM)) }, exitTransition = { fadeOut(tween(Motion.SHORT)) }) {
                    SessionsScreen(
                        onOpenProgram = { navController.navigate(ProgramDetailRoute(it)) },
                        onCreateProgram = { navController.navigate(ProgramEditRoute()) },
                        onOpenSession = { navController.navigate(SessionDetailRoute(it)) },
                        onCreateSession = { navController.navigate(SessionEditRoute()) },
                        onStartWorkout = startWorkout,
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                        onCreateExercise = { navController.navigate(ExerciseEditRoute()) },
                        onManageLocations = { navController.navigate(LocationsRoute) },
                    )
                }
                composable<ProgressRoute>(enterTransition = { fadeIn(tween(Motion.MEDIUM)) }, exitTransition = { fadeOut(tween(Motion.SHORT)) }) {
                    ProgressScreen(
                        onOpenWorkout = { navController.navigate(HistoryDetailRoute(it)) },
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                        onCompare = { first, second -> navController.navigate(CompareWorkoutsRoute(first, second)) },
                    )
                }
                composable<ProfileRoute>(enterTransition = { fadeIn(tween(Motion.MEDIUM)) }, exitTransition = { fadeOut(tween(Motion.SHORT)) }) {
                    ProfileScreen(
                        onOpenExerciseLibrary = { navController.navigate(ExerciseLibraryRoute) },
                        onOpenLocations = { navController.navigate(LocationsRoute) },
                        onOpenEquipment = { navController.navigate(EquipmentRoute) },
                        onOpenSettings = { navController.navigate(SettingsRoute) },
                        onOpenHelp = { navController.navigate(HelpRoute) },
                        onOpenProgress = { navController.navigateTopLevel(TopLevelDestination.PROGRESS) },
                    )
                }
                composable<ProgramDetailRoute> {
                    ProgramDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(ProgramEditRoute(it)) },
                        onOpenSession = { navController.navigate(SessionDetailRoute(it)) },
                        onStartWorkout = startWorkout,
                    )
                }
                composable<ProgramEditRoute> {
                    ProgramEditScreen(
                        onBack = { navController.popBackStack() },
                        onCreateSession = { navController.navigate(SessionEditRoute()) },
                    )
                }
                composable<SessionDetailRoute> {
                    SessionDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(SessionEditRoute(sessionId = it)) },
                        onDuplicate = { navController.navigate(SessionEditRoute(duplicateFromId = it)) },
                        onStartWorkout = startWorkout,
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                    )
                }
                composable<SessionEditRoute> {
                    SessionEditScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { id ->
                            navController.popBackStack()
                            if (navController.currentDestination?.hasRoute(SessionDetailRoute::class) != true) {
                                navController.navigate(SessionDetailRoute(id))
                            }
                        },
                        onCreateExercise = { navController.navigate(ExerciseEditRoute(returnResult = true)) },
                    )
                }
                composable<ExerciseLibraryRoute> {
                    ExerciseLibraryScreen(
                        onBack = { navController.popBackStack() },
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                        onCreateExercise = { navController.navigate(ExerciseEditRoute()) },
                    )
                }
                composable<ExerciseEditRoute> { entry ->
                    val route = entry.toRoute<ExerciseEditRoute>()
                    ExerciseEditScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { id ->
                            if (route.returnResult) navController.previousBackStackEntry?.savedStateHandle?.set(CREATED_EXERCISE_ID_KEY, id)
                            navController.popBackStack()
                        },
                        onDeleted = {
                            navController.popBackStack()
                            if (navController.currentDestination?.hasRoute(ExerciseDetailRoute::class) == true) navController.popBackStack()
                        },
                    )
                }
                composable<ExerciseDetailRoute> {
                    ExerciseDetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate(ExerciseEditRoute(exerciseId = it)) },
                    )
                }
                composable<WorkoutRoute>(
                    enterTransition = { fadeIn(tween(Motion.MEDIUM)) + slideInVertically(Motion.snappy()) { it / 5 } },
                    popExitTransition = { fadeOut(tween(Motion.SHORT)) + slideOutVertically(Motion.snappy()) { it / 5 } },
                ) {
                    WorkoutScreen(
                        onBack = { navController.popBackStack() },
                        onFinish = { id -> navController.navigate(WorkoutSummaryRoute(id)) },
                        onClosed = {
                            if (!navController.popBackStack(WorkoutRoute, inclusive = true)) navController.navigate(HomeRoute)
                        },
                    )
                }
                composable<WorkoutSummaryRoute> {
                    WorkoutSummaryScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { id ->
                            navController.navigate(HistoryDetailRoute(id)) {
                                popUpTo(navController.graph.findStartDestination().id)
                            }
                        },
                    )
                }
                composable<HistoryDetailRoute> {
                    HistoryDetailScreen(
                        onBack = { navController.popBackStack() },
                        onOpenExercise = { navController.navigate(ExerciseDetailRoute(it)) },
                        onCompare = { first, second -> navController.navigate(CompareWorkoutsRoute(first, second)) },
                    )
                }
                composable<CompareWorkoutsRoute> {
                    CompareWorkoutsScreen(onBack = { navController.popBackStack() })
                }
                composable<LocationsRoute> {
                    LocationsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenLocation = { navController.navigate(LocationEditRoute(it)) },
                        onCreateLocation = { navController.navigate(LocationEditRoute()) },
                    )
                }
                composable<LocationEditRoute> {
                    LocationEditScreen(onBack = { navController.popBackStack() })
                }
                composable<EquipmentRoute> {
                    EquipmentScreen(
                        onBack = { navController.popBackStack() },
                        onOpenLocation = { navController.navigate(LocationEditRoute(it)) },
                    )
                }
                composable<HelpRoute> {
                    HelpScreen(onBack = { navController.popBackStack() })
                }
                composable<SettingsRoute> {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenLocations = { navController.navigate(LocationsRoute) },
                    )
                }
            }
            }
        }
        }
    }

    if (showQuickStart) {
        QuickStartSheet(
            state = quickStart,
            onDismiss = { showQuickStart = false },
            onStart = { id ->
                showQuickStart = false
                haptics.confirm()
                startWorkout(id)
            },
            onOpenSession = { id ->
                showQuickStart = false
                navController.navigate(SessionDetailRoute(id))
            },
            onBrowse = {
                showQuickStart = false
                navController.navigateTopLevel(TopLevelDestination.PLANS)
            },
            onCreateSession = {
                showQuickStart = false
                navController.navigate(SessionEditRoute())
            },
        )
    }

    if (state.showResumePrompt && !onWorkoutScreens) {
        val active = state.activeWorkout!!
        AlertDialog(
            onDismissRequest = appViewModel::dismissResumePrompt,
            title = { Text("Séance interrompue") },
            text = {
                Text(
                    "« ${active.sessionName} », commencée ${Formatters.relativeDay(active.startedAt).lowercase()} à ${Formatters.time(active.startedAt)}, " +
                        "n'est pas terminée (${active.completedSetCount}/${active.totalSets} séries enregistrées). Voulez-vous la reprendre ?",
                )
            },
            confirmButton = { TextButton(onClick = appViewModel::resumeWorkout) { Text("Reprendre") } },
            dismissButton = {
                Row {
                    TextButton(onClick = appViewModel::abandonInterruptedWorkout) {
                        Text("Abandonner", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = appViewModel::dismissResumePrompt) { Text("Plus tard") }
                }
            },
        )
    }

    alreadyActive?.let { event ->
        AlertDialog(
            onDismissRequest = { alreadyActive = null },
            title = { Text("Une séance est déjà en cours") },
            text = { Text("« ${event.activeName} » n'est pas terminée. Reprenez-la, ou abandonnez-la pour démarrer la nouvelle séance.") },
            confirmButton = {
                TextButton(onClick = {
                    alreadyActive = null
                    appViewModel.resumeWorkout()
                }) { Text("Reprendre") }
            },
            dismissButton = {
                TextButton(onClick = {
                    alreadyActive = null
                    appViewModel.replaceActiveWorkout(event.requestedSessionId)
                }) { Text("Abandonner et démarrer", color = MaterialTheme.colorScheme.error) }
            },
        )
    }
}
