package com.gympulse.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.gympulse.app.R
import com.gympulse.app.core.platform.AppEntry
import com.gympulse.app.domain.location.SessionRecommender
import com.gympulse.app.domain.repository.LocationRepository
import com.gympulse.app.domain.repository.PreferencesRepository
import com.gympulse.app.domain.repository.ProgramRepository
import com.gympulse.app.domain.repository.SessionRepository
import com.gympulse.app.domain.repository.WorkoutRepository
import com.gympulse.app.domain.stats.WeekActivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun workouts(): WorkoutRepository
    fun sessions(): SessionRepository
    fun programs(): ProgramRepository
    fun locations(): LocationRepository
    fun preferences(): PreferencesRepository
}

private data class WeekWidgetData(
    val week: WeekActivity,
    val goal: Int,
    val nextSessionId: Long?,
    val nextSessionName: String?,
)

/**
 * "Ma semaine" home screen widget: the days trained this week against the goal, and today's suggested session
 * with a button that starts it. A glance at the phone is a reminder to keep the streak alive.
 */
class WeekWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, WIDE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = load(context)
        provideContent { Content(context, data) }
    }

    private suspend fun load(context: Context): WeekWidgetData {
        val entry = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val history = entry.workouts().observeHistory().first()
        val preferences = entry.preferences().preferences.first()
        val suggestion = runCatching {
            SessionRecommender.suggest(
                entry.sessions().observeSessions().first(),
                entry.programs().observePrograms().first(),
                history,
                entry.locations().context.value.location,
            )
        }.getOrNull()
        return WeekWidgetData(
            week = WeekActivity.from(history.map { it.startedAt }, System.currentTimeMillis()),
            goal = preferences.weeklyGoal.coerceAtLeast(1),
            nextSessionId = suggestion?.session?.id,
            nextSessionName = suggestion?.session?.name,
        )
    }

    @Composable
    private fun Content(context: Context, data: WeekWidgetData) {
        val wide = LocalSize.current.width >= WIDE.width
        val open = actionStartActivity(AppEntry.intent(context, AppEntry.QUICK_START))
        Column(
            GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
                .background(Surface)
                .padding(16.dp)
                .clickable(open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("GYMPULSE", style = TextStyle(color = Ember, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic))
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    "${data.week.workouts}/${data.goal}",
                    style = TextStyle(color = OnSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                )
            }
            Text(
                if (data.week.streakWeeks > 0) "Cette semaine · série de ${data.week.streakWeeks} sem." else "Cette semaine",
                style = TextStyle(color = Muted, fontSize = 12.sp),
            )
            Spacer(GlanceModifier.height(10.dp))
            Row(GlanceModifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEachIndexed { index, letter ->
                    val trained = data.week.trainedDays.getOrElse(index) { false }
                    val today = index == data.week.todayIndex
                    Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            GlanceModifier
                                .size(width = 22.dp, height = 28.dp)
                                .cornerRadius(8.dp)
                                .background(
                                    when {
                                        trained -> ImageProvider(R.drawable.widget_heat)
                                        today -> ImageProvider(R.drawable.widget_today)
                                        else -> ImageProvider(R.drawable.widget_day)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {}
                        Text(letter, style = TextStyle(color = if (today) Ember else Muted, fontSize = 11.sp))
                    }
                }
            }
            if (data.nextSessionId != null && data.nextSessionName != null) {
                Spacer(GlanceModifier.height(10.dp))
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(GlanceModifier.defaultWeight()) {
                        Text("SUGGÉRÉE", style = TextStyle(color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Text(data.nextSessionName, maxLines = 1, style = TextStyle(color = OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold))
                    }
                    Box(
                        GlanceModifier
                            .height(40.dp)
                            .width(if (wide) 120.dp else 48.dp)
                            .cornerRadius(20.dp)
                            .background(ImageProvider(R.drawable.widget_heat))
                            .clickable(actionStartActivity(AppEntry.intent(context, AppEntry.START_SESSION, data.nextSessionId)))
                            .semantics { contentDescription = "Démarrer ${data.nextSessionName}" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (wide) "▶  Go" else "▶", style = TextStyle(color = OnHeat, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }

    companion object {
        private val SMALL = DpSize(180.dp, 110.dp)
        private val WIDE = DpSize(260.dp, 110.dp)

        private val Surface = ColorProvider(day = Color(0xFFFFFFFF), night = Color(0xFF17161B))
        private val OnSurface = ColorProvider(day = Color(0xFF141317), night = Color(0xFFF3F1EE))
        private val Muted = ColorProvider(day = Color(0xFF5E5A63), night = Color(0xFFA19DA8))
        private val Ember = ColorProvider(day = Color(0xFFC9380E), night = Color(0xFFFF5F2E))
        private val OnHeat = ColorProvider(day = Color(0xFF1C0700), night = Color(0xFF1C0700))

        suspend fun refresh(context: Context) {
            runCatching { WeekWidget().updateAll(context) }
        }
    }
}

class WeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekWidget()
}
