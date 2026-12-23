package com.gympulse.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gympulse.app.BuildConfig
import com.gympulse.app.core.designsystem.components.EvoCard
import com.gympulse.app.core.designsystem.components.Eyebrow
import com.gympulse.app.core.designsystem.components.GradientCard
import com.gympulse.app.core.designsystem.components.HeatTag
import com.gympulse.app.core.designsystem.components.IconBadge
import com.gympulse.app.core.designsystem.components.ListRow
import com.gympulse.app.core.designsystem.components.LocalWeightUnit
import com.gympulse.app.core.designsystem.components.ProgressRing
import com.gympulse.app.core.designsystem.components.ScreenHeader
import com.gympulse.app.core.designsystem.components.StatTile
import com.gympulse.app.core.designsystem.theme.GymPulseTextStyles
import com.gympulse.app.core.designsystem.theme.GymPulseTheme
import com.gympulse.app.core.designsystem.theme.Spacing
import com.gympulse.app.core.time.TimeProvider
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.domain.model.UserPreferences
import com.gympulse.app.domain.model.WorkoutTotals
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.domain.stats.TrainingMath
import com.gympulse.app.domain.stats.WeekActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val loading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val totals: WorkoutTotals = WorkoutTotals(),
    val since: Long? = null,
    val streakWeeks: Int = 0,
    val thisWeek: Int = 0,
    val week: WeekActivity = WeekActivity(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    workoutRepository: WorkoutRepository,
    private val time: TimeProvider,
) : ViewModel() {
    val state: StateFlow<ProfileState> = combine(preferencesRepository.preferences, workoutRepository.observeHistory()) { prefs, history ->
        val week = WeekActivity.from(history.map { it.startedAt }, time.now())
        ProfileState(
            loading = false,
            preferences = prefs,
            totals = TrainingMath.totals(history),
            since = history.minOfOrNull { it.startedAt },
            streakWeeks = week.streakWeeks,
            thisWeek = week.workouts,
            week = week,
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileState())

    fun setName(name: String) {
        viewModelScope.launch { preferencesRepository.setUserName(name) }
    }

    fun setWeeklyGoal(goal: Int) {
        viewModelScope.launch { preferencesRepository.setWeeklyGoal(goal) }
    }
}


@Composable
fun ProfileScreen(
    onOpenExerciseLibrary: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenEquipment: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenProgress: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val unit = LocalWeightUnit.current
    var editName by remember { mutableStateOf(false) }
    val name = state.preferences.userName
    val goal = state.preferences.weeklyGoal
    val extended = GymPulseTheme.extendedColors

    Scaffold { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            ScreenHeader(title = "Profil", eyebrow = "Votre vestiaire")
            Column(
                Modifier.padding(horizontal = Spacing.gutter).padding(top = Spacing.sm, bottom = Spacing.xxl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                AthleteCard(
                    name = name,
                    since = state.since,
                    streakWeeks = state.week.streakWeeks,
                    onEditName = { editName = true },
                )

                WeeklyGoalCard(
                    week = state.week,
                    goal = goal,
                    onIncrease = { viewModel.setWeeklyGoal(goal + 1) },
                    onDecrease = { viewModel.setWeeklyGoal(goal - 1) },
                )

                Eyebrow("Depuis le début", modifier = Modifier.padding(top = Spacing.sm))
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        StatTile("Séances", Formatters.integer(state.totals.workouts), Modifier.weight(1f), icon = Icons.Rounded.CalendarToday)
                        StatTile("Volume total", Formatters.volume(state.totals.volumeKg, unit), Modifier.weight(1f), icon = Icons.Rounded.FitnessCenter, accent = extended.chart[1 % extended.chart.size])
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        StatTile("Temps total", Formatters.hours(state.totals.durationMs), Modifier.weight(1f), icon = Icons.Rounded.Schedule, accent = extended.glacier.first())
                        StatTile("Séries", Formatters.integer(state.totals.sets), Modifier.weight(1f), icon = Icons.Rounded.Insights, accent = extended.chart[3 % extended.chart.size])
                    }
                }

                Eyebrow("Entraînement", modifier = Modifier.padding(top = Spacing.sm))
                MenuGroup {
                    NavRow("Bibliothèque d'exercices", "Créer et modifier vos exercices", Icons.AutoMirrored.Rounded.MenuBook, onOpenExerciseLibrary)
                    MenuDivider()
                    NavRow("Lieux d'entraînement", "Maison, salle, travail…", Icons.Rounded.Place, onOpenLocations)
                    MenuDivider()
                    NavRow("Matériel", "Équipement disponible par lieu", Icons.Rounded.FitnessCenter, onOpenEquipment)
                    MenuDivider()
                    NavRow("Progression", "Statistiques et historique", Icons.Rounded.Insights, onOpenProgress)
                }

                Eyebrow("Application", modifier = Modifier.padding(top = Spacing.sm))
                MenuGroup {
                    NavRow("Paramètres", "Thème, unités, sons, données", Icons.Rounded.Settings, onOpenSettings)
                    MenuDivider()
                    NavRow("Aide", "Tutoriel : prendre en main GymPulse", Icons.AutoMirrored.Rounded.HelpOutline, onOpenHelp)
                }

                Row(
                    Modifier.fillMaxWidth().padding(top = Spacing.sm).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Shield, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "GymPulse ${BuildConfig.VERSION_NAME} · données synchronisées",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (editName) {
        var value by remember { mutableStateOf(name) }
        AlertDialog(
            onDismissRequest = { editName = false },
            title = { Text("Votre prénom") },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.take(40) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setName(value)
                    editName = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { editName = false }) { Text("Annuler") } },
        )
    }
}

/** Hero "athlete card": avatar circled by a heat ring, name, seniority and current streak. */
@Composable
private fun AthleteCard(name: String, since: Long?, streakWeeks: Int, onEditName: () -> Unit) {
    val extended = GymPulseTheme.extendedColors
    GradientCard(contentPadding = PaddingValues(Spacing.xl)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(extended.heat + extended.heat.first()))
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(extended.heat)),
                contentAlignment = Alignment.Center,
            ) {
                val initials = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
                if (initials.isNotEmpty()) {
                    Text(initials, style = MaterialTheme.typography.headlineMedium, color = extended.onHeat)
                } else {
                    Icon(Icons.Rounded.Person, null, tint = extended.onHeat, modifier = Modifier.size(38.dp))
                }
            }
            Spacer(Modifier.width(Spacing.lg))
            Column(Modifier.weight(1f)) {
                Eyebrow("Fiche athlète", color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(2.dp))
                Text(
                    name.ifBlank { "Athlète GymPulse" },
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    since?.let { "Membre depuis le ${Formatters.dayMonthYear(it)}" } ?: "Prêt pour la première séance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onEditName,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            ) { Icon(Icons.Rounded.Edit, contentDescription = "Modifier le prénom") }
        }
        Spacer(Modifier.height(Spacing.lg))
        if (streakWeeks > 0) {
            HeatTag(
                "$streakWeeks semaine(s) d'affilée",
                icon = Icons.Rounded.LocalFireDepartment,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
                Text("Aucune série en cours", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Weekly goal: progress ring, Monday to Sunday dots and +/- goal controls. */
@Composable
private fun WeeklyGoalCard(week: WeekActivity, goal: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    val extended = GymPulseTheme.extendedColors
    val reached = week.workouts >= goal
    EvoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Eyebrow("Objectif de la semaine")
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    if (reached) "Objectif atteint !" else "${(goal - week.workouts).coerceAtLeast(0)} séance(s) à faire",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (reached) extended.record else MaterialTheme.colorScheme.onSurface,
                )
            }
            ProgressRing(
                progress = week.workouts.toFloat() / goal.coerceAtLeast(1),
                size = 88.dp,
                strokeWidth = 9.dp,
                modifier = Modifier.semantics { contentDescription = "${week.workouts} séance(s) sur $goal cette semaine" },
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${week.workouts}", style = GymPulseTextStyles.Metric)
                    Text("/$goal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        WeekDots(week)
        Spacer(Modifier.height(Spacing.lg))
        HorizontalDivider(color = extended.hairline)
        Spacer(Modifier.height(Spacing.md))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Séances visées par semaine",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            GoalButton(Icons.Rounded.Remove, "Diminuer l'objectif", enabled = goal > 1, onClick = onDecrease)
            Text(
                "$goal",
                style = GymPulseTextStyles.Metric,
                modifier = Modifier.width(48.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            GoalButton(Icons.Rounded.Add, "Augmenter l'objectif", enabled = goal < 14, onClick = onIncrease)
        }
    }
}

@Composable
private fun GoalButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) { Icon(icon, contentDescription = description) }
}

@Composable
private fun WeekDots(week: WeekActivity) {
    val extended = GymPulseTheme.extendedColors
    val letters = listOf("L", "M", "M", "J", "V", "S", "D")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        letters.forEachIndexed { index, letter ->
            val trained = week.trainedDays.getOrElse(index) { false }
            val today = index == week.todayIndex
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .then(
                            if (trained) {
                                Modifier.background(Brush.linearGradient(extended.heat))
                            } else {
                                Modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            },
                        )
                        .then(if (today && !trained) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        letter,
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            trained -> extended.onHeat
                            today -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuGroup(content: @Composable () -> Unit) {
    EvoCard(contentPadding = PaddingValues(vertical = Spacing.xs, horizontal = Spacing.xs), shape = RoundedCornerShape(24.dp)) {
        content()
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(Modifier.padding(start = 68.dp, end = Spacing.lg), color = GymPulseTheme.extendedColors.hairline)
}

@Composable
private fun NavRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    ListRow(
        title = title,
        subtitle = subtitle,
        leading = { IconBadge(icon, size = 40.dp) },
        trailing = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        onClick = onClick,
    )
}
