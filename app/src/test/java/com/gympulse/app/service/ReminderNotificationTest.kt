package com.gympulse.app.service

import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gympulse.app.domain.stats.ReminderMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ReminderNotificationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val notifications = WorkoutNotifications(context)

    private fun shown() = shadowOf(manager).getNotification(WorkoutNotifications.REMINDER_ID)

    @Test
    fun theReminderSaysHowManySessionsAreLeftAndOffersToStartTheSuggestedOne() {
        shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        notifications.createChannels()
        notifications.showTrainingReminder(ReminderMessage(remaining = 2, streakAtRisk = false), streakWeeks = 0, sessionId = 10, sessionName = "Push")

        val notification = shown()
        assertNotNull(notification)
        assertEquals(WorkoutNotifications.CHANNEL_REMINDERS, notification.channelId)
        assertEquals("C'est l'heure de s'entraîner", shadowOf(notification).contentTitle)
        assertEquals("Encore 2 séances pour atteindre votre objectif de la semaine. Suggérée : Push.", shadowOf(notification).contentText)
        assertEquals("Démarrer", notification.actions.single().title)
    }

    @Test
    fun theReminderMentionsTheStreakWhenItIsAtRiskAndHasNoActionWithoutASession() {
        shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        notifications.createChannels()
        notifications.showTrainingReminder(ReminderMessage(remaining = 1, streakAtRisk = true), streakWeeks = 4, sessionId = null, sessionName = null)

        val notification = shown()
        assertEquals("Encore 1 séance pour atteindre votre objectif de la semaine. Votre série de 4 semaine(s) est en jeu.", shadowOf(notification).contentText)
        assertNull(notification.actions)
    }

    @Test
    fun nothingIsShownWithoutTheNotificationPermission() {
        shadowOf(context as android.app.Application).denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        notifications.createChannels()
        notifications.showTrainingReminder(ReminderMessage(remaining = 2, streakAtRisk = false), 0, 10, "Push")
        assertNull(shown())
    }
}
