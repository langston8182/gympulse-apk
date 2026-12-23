package com.gympulse.app.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Metadata
import com.gympulse.app.domain.model.WorkoutExecution
import com.gympulse.app.domain.model.WorkoutStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

enum class HealthConnectAvailability { AVAILABLE, UPDATE_REQUIRED, UNAVAILABLE }

/**
 * Writes finished workouts to Health Connect as strength training sessions, so that they count in the user's other
 * health apps. Each record carries a stable client id: writing a workout twice updates it instead of duplicating it.
 */
@Singleton
class HealthConnectExporter @Inject constructor(@param:ApplicationContext private val context: Context) {

    val permissions: Set<String> = setOf(HealthPermission.getWritePermission(ExerciseSessionRecord::class))

    fun requestPermissionContract() = PermissionController.createRequestPermissionResultContract()

    fun availability(): HealthConnectAvailability = when (HealthConnectClient.getSdkStatus(context)) {
        HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
        else -> HealthConnectAvailability.UNAVAILABLE
    }

    private fun client(): HealthConnectClient? =
        if (availability() == HealthConnectAvailability.AVAILABLE) HealthConnectClient.getOrCreate(context) else null

    suspend fun hasPermission(): Boolean = runCatching {
        client()?.permissionController?.getGrantedPermissions()?.containsAll(permissions) == true
    }.getOrDefault(false)

    /** Writes [workouts]; true when every one of them was stored (or there was nothing to write). */
    suspend fun export(workouts: List<WorkoutExecution>): Boolean {
        val records = workouts.mapNotNull { toRecord(it) }
        if (records.isEmpty()) return true
        val client = client() ?: return false
        return runCatching {
            if (!hasPermission()) return false
            client.insertRecords(records)
        }.isSuccess
    }

    companion object {
        fun toRecord(workout: WorkoutExecution, zone: ZoneId = ZoneId.systemDefault()): ExerciseSessionRecord? {
            val end = workout.endedAt ?: return null
            if (workout.status != WorkoutStatus.COMPLETED || workout.isDemo || end <= workout.startedAt) return null
            val start = Instant.ofEpochMilli(workout.startedAt)
            val stop = Instant.ofEpochMilli(end)
            return ExerciseSessionRecord(
                startTime = start,
                startZoneOffset = zone.rules.getOffset(start),
                endTime = stop,
                endZoneOffset = zone.rules.getOffset(stop),
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                title = workout.sessionName,
                notes = workout.notes.takeIf { it.isNotBlank() },
                metadata = Metadata.manualEntry(clientRecordId = "gympulse-${workout.id}"),
            )
        }
    }
}
