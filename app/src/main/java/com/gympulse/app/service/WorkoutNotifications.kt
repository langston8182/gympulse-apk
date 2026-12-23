package com.gympulse.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import com.gympulse.app.MainActivity
import com.gympulse.app.R
import com.gympulse.app.core.platform.AppEntry
import com.gympulse.app.core.util.Formatters
import com.gympulse.app.domain.stats.ReminderMessage
import com.gympulse.app.domain.model.ExecutedExercise
import com.gympulse.app.domain.model.ExecutedSet
import com.gympulse.app.domain.model.WeightUnit
import com.gympulse.app.domain.model.WorkoutExecution
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutNotifications @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val manager = NotificationManagerCompat.from(context)

    fun createChannels() {
        val system = context.getSystemService(NotificationManager::class.java)
        system.createNotificationChannel(
            NotificationChannel(CHANNEL_ONGOING, context.getString(R.string.notification_channel_workout), NotificationManager.IMPORTANCE_LOW).apply {
                description = context.getString(R.string.notification_channel_workout_description)
                setShowBadge(false)
            }
        )
        system.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, context.getString(R.string.notification_channel_reminders), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = context.getString(R.string.notification_channel_reminders_description)
            }
        )
        system.createNotificationChannel(
            NotificationChannel(CHANNEL_ALERTS, context.getString(R.string.notification_channel_alerts), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.notification_channel_alerts_description)
                // Sound and vibration are played by the app itself, according to the user preferences.
                setSound(null, null)
                enableVibration(false)
            }
        )
    }

    fun canPost(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /**
     * Live notification of the workout. On Android 16 it is promoted to a live update: a status bar chip
     * (rest countdown or current set) and a segmented progress bar, one segment per exercise.
     */
    fun buildOngoing(execution: WorkoutExecution?, now: Long, unit: WeightUnit): android.app.Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.ic_stat_gympulse)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openAppIntent())
            .setColor(BRAND_COLOR)
            .setRequestPromotedOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        if (execution == null) {
            return builder.setContentTitle("GymPulse").setContentText("Préparation de la séance…").build()
        }
        val wallOffset = System.currentTimeMillis() - now
        val exercise = execution.currentExercise
        val rest = execution.rest
        builder.setSubText("${execution.sessionName} · ${execution.completedSetCount}/${execution.totalSets} séries")
        val text: String
        when {
            execution.isPaused -> {
                builder.setContentTitle("Séance en pause")
                    .setShortCriticalText("Pause")
                    .addAction(0, "Reprendre", actionIntent(WorkoutActionReceiver.ACTION_RESUME))
                text = "Chronomètre arrêté à ${Formatters.clock(execution.elapsedMs(now))}"
            }
            rest != null && !rest.isFinished(now) -> {
                // The countdown chronometer is shown both in the notification and in the status bar chip.
                builder.setContentTitle("Repos")
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
                    .setShowWhen(true)
                    .setWhen(rest.endsAt + wallOffset)
                    .addAction(0, "+15 s", actionIntent(WorkoutActionReceiver.ACTION_ADD_15))
                    .addAction(0, "+30 s", actionIntent(WorkoutActionReceiver.ACTION_ADD_30))
                    .addAction(0, "Passer", actionIntent(WorkoutActionReceiver.ACTION_SKIP_REST))
                text = "Ensuite : ${nextEffortLabel(execution, unit)}"
            }
            rest != null -> {
                builder.setContentTitle("Série suivante prête")
                    .setShortCriticalText("Go")
                    .addAction(0, "C'est parti", actionIntent(WorkoutActionReceiver.ACTION_SKIP_REST))
                text = nextEffortLabel(execution, unit)
            }
            else -> {
                builder.setContentTitle(exercise?.name ?: "Séance en cours")
                    .setUsesChronometer(true)
                    .setShowWhen(true)
                    .setWhen(System.currentTimeMillis() - execution.elapsedMs(now))
                    .setShortCriticalText(shortSetLabel(execution))
                    .addAction(0, "Pause", actionIntent(WorkoutActionReceiver.ACTION_PAUSE))
                val set = execution.currentSet
                text = if (exercise != null && set != null) "${setLabel(execution)} · objectif ${targetLabel(exercise, set, unit)}" else "Séance en cours"
            }
        }
        builder.setContentText(text)
        if (Build.VERSION.SDK_INT >= 36) {
            builder.setStyle(progressStyle(execution))
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setProgress(execution.totalSets.coerceAtLeast(1), execution.completedSetCount, false)
        }
        return builder.build()
    }

    /** One segment per exercise (length = its sets), dimmed beyond the sets already done. */
    private fun progressStyle(execution: WorkoutExecution): NotificationCompat.ProgressStyle {
        val style = NotificationCompat.ProgressStyle()
            .setStyledByProgress(true)
            .setProgressTrackerIcon(IconCompat.createWithResource(context, R.drawable.ic_stat_gympulse))
        var position = 0
        execution.exercises.forEachIndexed { index, exercise ->
            val length = exercise.sets.size.coerceAtLeast(1)
            style.addProgressSegment(NotificationCompat.ProgressStyle.Segment(length).setColor(SEGMENT_COLORS[index % SEGMENT_COLORS.size]))
            position += length
            if (index < execution.exercises.lastIndex) {
                style.addProgressPoint(NotificationCompat.ProgressStyle.Point(position).setColor(POINT_COLOR))
            }
        }
        return style.setProgress(execution.completedSetCount)
    }

    private fun shortSetLabel(execution: WorkoutExecution): String {
        val exercise = execution.currentExercise ?: return "GymPulse"
        return "S${execution.currentSetIndex + 1}/${exercise.sets.size}"
    }

    fun showRestFinished(execution: WorkoutExecution, unit: WeightUnit) {
        if (!canPost()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_gympulse)
            .setContentTitle("Série suivante prête")
            .setContentText(nextEffortLabel(execution, unit))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setTimeoutAfter(90_000)
            .setContentIntent(openAppIntent())
            .build()
        notifySafely(REST_FINISHED_ID, notification)
    }

    /** "Time to train": a gentle nudge with a one-tap start of the suggested session. */
    fun showTrainingReminder(message: ReminderMessage, streakWeeks: Int, sessionId: Long?, sessionName: String?) {
        if (!canPost()) return
        val text = buildString {
            append(if (message.remaining == 1) "Encore 1 séance pour atteindre votre objectif de la semaine." else "Encore ${message.remaining} séances pour atteindre votre objectif de la semaine.")
            if (message.streakAtRisk) append(" Votre série de $streakWeeks semaine(s) est en jeu.")
            if (sessionName != null) append(" Suggérée : $sessionName.")
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_gympulse)
            .setColor(0xFFFF5F2E.toInt())
            .setContentTitle("C'est l'heure de s'entraîner")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(entryIntent(AppEntry.QUICK_START, null, 2))
        if (sessionId != null) builder.addAction(0, "Démarrer", entryIntent(AppEntry.START_SESSION, sessionId, 3))
        notifySafely(REMINDER_ID, builder.build())
    }

    fun cancelTrainingReminder() = manager.cancel(REMINDER_ID)

    private fun entryIntent(entry: AppEntry, sessionId: Long?, requestCode: Int): PendingIntent =
        PendingIntent.getActivity(context, requestCode, AppEntry.intent(context, entry, sessionId), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun cancelRestFinished() = manager.cancel(REST_FINISHED_ID)

    fun showSyncFailure(unauthorized: Boolean, pending: Int) {
        if (!canPost()) return
        val title = if (unauthorized) "Connexion requise : données non sauvegardées" else "Synchronisation en échec"
        val text = buildString {
            if (pending > 0) append("$pending modification(s) ne sont que sur ce téléphone. ")
            append(if (unauthorized) "Reconnecte-toi dans l'app pour les sauvegarder." else "Une nouvelle tentative aura lieu automatiquement.")
        }
        val open = PendingIntent.getActivity(
            context, 1, Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_gympulse)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        notifySafely(SYNC_FAILURE_ID, notification)
    }

    fun cancelSyncFailure() = manager.cancel(SYNC_FAILURE_ID)

    fun updateOngoing(notification: android.app.Notification) = notifySafely(ONGOING_ID, notification)

    private fun notifySafely(id: Int, notification: android.app.Notification) {
        if (!canPost()) return
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the call.
        }
    }

    private fun setLabel(execution: WorkoutExecution): String {
        val exercise = execution.currentExercise ?: return ""
        return "Série ${execution.currentSetIndex + 1}/${exercise.sets.size}"
    }

    private fun nextEffortLabel(execution: WorkoutExecution, unit: WeightUnit): String {
        val exercise = execution.currentExercise ?: return "fin de séance"
        val set = execution.currentSet ?: return exercise.name
        return "${exercise.name} · ${setLabel(execution)} · ${targetLabel(exercise, set, unit)}"
    }

    private fun targetLabel(exercise: ExecutedExercise, set: ExecutedSet, unit: WeightUnit): String =
        if (exercise.isTimed) {
            Formatters.seconds(set.targetDurationSeconds ?: 0)
        } else {
            val reps = set.targetRepetitions?.let { "$it reps" } ?: "reps libres"
            val weight = set.targetWeightKg?.let { " · ${Formatters.weight(it, unit)}" } ?: ""
            reps + weight
        }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_WORKOUT, true)
        }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun actionIntent(action: String): PendingIntent {
        val intent = Intent(context, WorkoutActionReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(context, action.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    companion object {
        const val CHANNEL_ONGOING = "workout_ongoing"
        const val CHANNEL_ALERTS = "workout_alerts"
        const val ONGOING_ID = 1001
        const val REST_FINISHED_ID = 1002
        const val SYNC_FAILURE_ID = 1003
        const val REMINDER_ID = 1004
        const val CHANNEL_REMINDERS = "training_reminders"

        private const val BRAND_COLOR = 0xFFFF5F2E.toInt()
        private const val POINT_COLOR = 0xFFF3F1EE.toInt()
        private val SEGMENT_COLORS = intArrayOf(0xFFFF5F2E.toInt(), 0xFFFF8A2B.toInt(), 0xFFFFC23D.toInt())
    }
}
