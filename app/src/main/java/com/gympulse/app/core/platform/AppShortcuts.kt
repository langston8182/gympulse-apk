package com.gympulse.app.core.platform

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.gympulse.app.MainActivity
import com.gympulse.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Where an external entry point (launcher shortcut, widget, notification) asks the app to go. */
enum class AppEntry(val key: String) {
    QUICK_START("quick_start"),
    START_SESSION("start_session"),
    PLANS("plans"),
    PROGRESS("progress"),
    ;

    companion object {
        const val EXTRA_ENTRY = "gympulse_entry"
        const val EXTRA_SESSION_ID = "gympulse_session_id"

        fun from(key: String?): AppEntry? = entries.firstOrNull { it.key == key }

        fun intent(context: Context, entry: AppEntry, sessionId: Long? = null): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_ENTRY, entry.key)
                .apply { if (sessionId != null) putExtra(EXTRA_SESSION_ID, sessionId) }
    }
}

/**
 * Long-press menu of the launcher icon: start today's suggested workout in one tap, open the sessions or
 * the progress. Everything is published at runtime because the preprod and prod builds have different
 * package names, which static shortcuts cannot express.
 */
@Singleton
class AppShortcuts @Inject constructor(@ApplicationContext private val context: Context) {

    /** Plans and progress, published once at start-up. */
    fun publishFixed() {
        runCatching {
            val fixed = listOf(
                shortcut(PLANS_ID, "Mes séances", "Mes séances et programmes", R.drawable.ic_shortcut_plans, AppEntry.PLANS, rank = 1),
                shortcut(PROGRESS_ID, "Progression", "Ma progression", R.drawable.ic_shortcut_progress, AppEntry.PROGRESS, rank = 2),
            )
            fixed.forEach { ShortcutManagerCompat.pushDynamicShortcut(context, it) }
        }
    }

    private fun shortcut(id: String, short: String, long: String, icon: Int, entry: AppEntry, rank: Int) =
        ShortcutInfoCompat.Builder(context, id)
            .setShortLabel(short)
            .setLongLabel(long)
            .setIcon(IconCompat.createWithResource(context, icon))
            .setIntent(AppEntry.intent(context, entry))
            .setRank(rank)
            .build()

    fun publishSuggested(sessionId: Long?, sessionName: String?) {
        runCatching {
            if (sessionId == null || sessionName == null) {
                ShortcutManagerCompat.removeDynamicShortcuts(context, listOf(SUGGESTED_ID))
                return
            }
            val shortcut = ShortcutInfoCompat.Builder(context, SUGGESTED_ID)
                .setShortLabel(sessionName.take(24))
                .setLongLabel("Démarrer « ${sessionName.take(40)} »")
                .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_start))
                .setIntent(AppEntry.intent(context, AppEntry.START_SESSION, sessionId))
                .setRank(0)
                .build()
            ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
        }
    }

    private companion object {
        const val SUGGESTED_ID = "start_suggested"
        const val PLANS_ID = "plans"
        const val PROGRESS_ID = "progress"
    }
}
