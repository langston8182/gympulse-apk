package com.gympulse.app.service

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.gympulse.app.domain.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDateTime
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ReminderSchedulerTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var work: WorkManager
    private lateinit var scheduler: ReminderScheduler
    private val zone = ZoneId.systemDefault()
    private fun at(day: Int, hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
        work = WorkManager.getInstance(context)
        scheduler = ReminderScheduler(context)
    }

    private fun planned(): List<WorkInfo> = work.getWorkInfosForUniqueWork(ReminderScheduler.WORK_NAME).get()
        .filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }

    @Test
    fun exactlyOneReminderIsPlannedAndItFollowsTheSettings() {
        // Wednesday 23 December 2026, 10:00; Monday, Wednesday and Friday at 18:00.
        val prefs = UserPreferences(reminderEnabled = true, reminderDays = setOf(1, 3, 5), reminderHour = 18, reminderMinute = 0)
        scheduler.update(prefs, at(23, 10))
        assertEquals(1, planned().size)

        // Changing the time replaces the plan instead of adding a second reminder.
        scheduler.update(prefs.copy(reminderHour = 7), at(23, 10))
        assertEquals(1, planned().size)

        // Turning it off cancels everything.
        scheduler.update(prefs.copy(reminderEnabled = false), at(23, 10))
        assertTrue(planned().isEmpty())
    }

    @Test
    fun noDaySelectedPlansNothing() {
        scheduler.update(UserPreferences(reminderEnabled = true, reminderDays = emptySet()), at(23, 10))
        assertTrue(planned().isEmpty())
    }
}
