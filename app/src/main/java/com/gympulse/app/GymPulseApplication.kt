package com.gympulse.app

import android.app.Application
import com.gympulse.app.core.coroutines.ApplicationScope
import com.gympulse.app.core.platform.AppShortcuts
import com.gympulse.app.data.sync.SyncScheduler
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.service.WorkoutNotifications
import com.gympulse.app.widget.WeekWidget
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GymPulseApplication : Application() {

    @Inject lateinit var notifications: WorkoutNotifications
    @Inject lateinit var syncScheduler: SyncScheduler
    @Inject lateinit var shortcuts: AppShortcuts
    @Inject lateinit var workoutRepository: WorkoutRepository
    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        notifications.createChannels()
        syncScheduler.requestSync(full = true)
        shortcuts.publishFixed()
        // The home screen widget follows the history (finished or synced workouts) and the weekly goal.
        applicationScope.launch {
            combine(workoutRepository.observeHistory(), preferencesRepository.preferences) { history, prefs ->
                Triple(history.size, history.maxOfOrNull { it.startedAt }, prefs.weeklyGoal)
            }.distinctUntilChanged().collect { WeekWidget.refresh(this@GymPulseApplication) }
        }
    }
}
