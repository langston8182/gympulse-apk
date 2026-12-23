package com.gympulse.app.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gympulse.app.core.platform.AppShortcuts
import com.gympulse.app.domain.location.SessionRecommender
import com.gympulse.app.domain.location.SessionSuggestion
import com.gympulse.app.domain.repository.LocationRepository
import com.gympulse.app.domain.repository.ProgramRepository
import com.gympulse.app.domain.repository.SessionRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuickStartState(
    val loading: Boolean = true,
    val hasSessions: Boolean = false,
    /** The suggestion of the day first, then the other sessions that fit the current location. */
    val suggestions: List<SessionSuggestion> = emptyList(),
    val locationName: String? = null,
)

/**
 * Feeds the central "Pulse" button, reachable from every top-level screen: the same suggestions as
 * the Today screen, so that starting a workout is never more than two taps away. It also keeps the
 * launcher shortcut "start the suggested workout" up to date.
 */
@HiltViewModel
class QuickStartViewModel @Inject constructor(
    sessionRepository: SessionRepository,
    programRepository: ProgramRepository,
    workoutRepository: WorkoutRepository,
    locationRepository: LocationRepository,
    shortcuts: AppShortcuts,
) : ViewModel() {

    val state: StateFlow<QuickStartState> = combine(
        sessionRepository.observeSessions(),
        programRepository.observePrograms(),
        workoutRepository.observeHistory(),
        locationRepository.context,
    ) { sessions, programs, history, context ->
        val main = SessionRecommender.suggest(sessions, programs, history, context.location)
        val others = SessionRecommender.alternatives(sessions, history, context.location, exclude = main?.session?.id)
        QuickStartState(
            loading = false,
            hasSessions = sessions.isNotEmpty(),
            suggestions = listOfNotNull(main) + others,
            locationName = context.location?.name,
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, QuickStartState())

    init {
        viewModelScope.launch {
            state.map { it.suggestions.firstOrNull()?.session }
                .distinctUntilChanged { old, new -> old?.id == new?.id && old?.name == new?.name }
                .collect { shortcuts.publishSuggested(it?.id, it?.name) }
        }
    }
}
