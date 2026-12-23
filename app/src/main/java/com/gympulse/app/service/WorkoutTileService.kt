package com.gympulse.app.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.lifecycleScope
import com.gympulse.app.core.platform.AppEntry
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.domain.workout.ActiveWorkoutManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Quick Settings tile: one swipe and one tap from anywhere to start a workout, or to get back to the one in
 * progress (the tile is lit and shows the chronometer's last value while it runs).
 */
@AndroidEntryPoint
class WorkoutTileService : TileService(), LifecycleOwner {

    @Inject lateinit var manager: ActiveWorkoutManager

    private val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
    private var collecting: Job? = null

    override fun onCreate() {
        super.onCreate()
        registry.currentState = Lifecycle.State.CREATED
    }

    override fun onStartListening() {
        super.onStartListening()
        registry.currentState = Lifecycle.State.STARTED
        collecting = lifecycleScope.launch { manager.active.collect { render() } }
    }

    override fun onStopListening() {
        collecting?.cancel()
        registry.currentState = Lifecycle.State.CREATED
        super.onStopListening()
    }

    override fun onDestroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    override fun onClick() {
        val intent = AppEntry.intent(this, AppEntry.QUICK_START)
        if (Build.VERSION.SDK_INT >= 34) {
            val pending = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            startActivityAndCollapse(pending)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun render() {
        val tile = qsTile ?: return
        val active = manager.active.value
        tile.state = if (active != null) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (active != null) "Séance en cours" else "Séance"
        if (Build.VERSION.SDK_INT >= 29) {
            tile.subtitle = if (active != null) active.sessionName else "Démarrer"
        }
        tile.updateTile()
    }
}
