package vn.lichgiadinhviet.app.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.lichgiadinhviet.app.LichGiaDinhVietApp
import vn.lichgiadinhviet.app.MainActivity
import vn.lichgiadinhviet.app.data.local.EventWithDetails
import vn.lichgiadinhviet.app.data.repository.EventRepository
import vn.lichgiadinhviet.app.data.repository.SettingsRepository
import vn.lichgiadinhviet.app.domain.Occurrence
import vn.lichgiadinhviet.app.domain.RecurrenceCalculator
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** Current permission state of reminders, shown honestly in the UI. */
enum class ReminderPermissionState { GRANTED, NOTIFICATION_DENIED, CHANNEL_DISABLED, EXACT_ALARM_DENIED }

@Singleton
class ReminderScheduler @Inject constructor(
    private val context: Context,
    private val eventRepository: EventRepository,
    private val settingsRepository: SettingsRepository,
    private val engine: VietnameseCalendarEngine,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun permissionState(): ReminderPermissionState {
        val nm = context.getSystemService(NotificationManager::class.java)
        val notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!notificationsOn) return ReminderPermissionState.NOTIFICATION_DENIED
        if (nm.getNotificationChannel(LichGiaDinhVietApp.REMINDER_CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
            return ReminderPermissionState.CHANNEL_DISABLED
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            return ReminderPermissionState.EXACT_ALARM_DENIED
        }
        return ReminderPermissionState.GRANTED
    }

    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Recomputes and sets the next alarm for every event that has reminders. Returns the count scheduled. */
    suspend fun rescheduleAll(): Int {
        val events = eventRepository.getAllOnce()
        val today = LocalDate.now()
        var scheduled = 0
        for (item in events) {
            cancelForEvent(item.event.id, item.reminders.map { it.offsetDays }.distinct())
            if (item.reminders.isEmpty()) continue
            val next = RecurrenceCalculator.nextOccurrence(item.event, item.exceptions, today, engine) ?: continue
            for (reminder in item.reminders) {
                val at = triggerMillis(next, reminder.offsetDays, reminder.hour, reminder.minute)
                if (at > System.currentTimeMillis()) {
                    scheduleAlarm(item, next, reminder.offsetDays, reminder.hour, reminder.minute, at)
                    scheduled++
                }
            }
            scheduled += scheduleFollowingYearIfRecurring(item, next, today)
        }
        return scheduled
    }

    private suspend fun scheduleFollowingYearIfRecurring(item: EventWithDetails, next: Occurrence, today: LocalDate): Int {
        if (item.event.recurrence == "NONE") return 0
        // Schedule one extra occurrence after `next` so a yearly reminder still fires if the app is not opened.
        val after = RecurrenceCalculator.occurrencesInRange(
            item.event, item.exceptions, next.date.plusDays(30), next.date.plusYears(2), engine, today,
        ).firstOrNull() ?: return 0
        var count = 0
        for (reminder in item.reminders) {
            val at = triggerMillis(after, reminder.offsetDays, reminder.hour, reminder.minute)
            if (at > System.currentTimeMillis()) {
                scheduleAlarm(item, after, reminder.offsetDays, reminder.hour, reminder.minute, at, requestExtra = 1)
                count++
            }
        }
        return count
    }

    private fun triggerMillis(occurrence: Occurrence, offsetDays: Int, hour: Int, minute: Int): Long {
        val date = occurrence.date.minusDays(offsetDays.toLong())
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return LocalDateTime.of(date, time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun pendingIntent(item: EventWithDetails, occurrence: Occurrence, offsetDays: Int, extra: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "${ReminderReceiver.ACTION_REMIND}.${item.event.id}.$extra"
            putExtra(ReminderReceiver.EXTRA_TITLE, occurrence.title)
            putExtra(ReminderReceiver.EXTRA_EVENT_ID, item.event.id)
            putExtra(ReminderReceiver.EXTRA_DAY, occurrence.date.toEpochDay())
            putExtra(ReminderReceiver.EXTRA_OFFSET, offsetDays)
        }
        return PendingIntent.getBroadcast(
            context,
            (item.event.id + "_" + extra + "_" + offsetDays).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun scheduleAlarm(
        item: EventWithDetails,
        occurrence: Occurrence,
        offsetDays: Int,
        hour: Int,
        minute: Int,
        at: Long,
        requestExtra: Int = 0,
    ) {
        val pi = pendingIntent(item, occurrence, offsetDays, requestExtra)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            // Without the exact alarm permission Android may delay the reminder; the UI states this.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    private fun cancelForEvent(eventId: String, offsets: List<Int>) {
        for (extra in 0..1) {
            for (offset in offsets) {
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    action = "${ReminderReceiver.ACTION_REMIND}.$eventId.$extra"
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    (eventId + "_" + extra + "_" + offset).hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                alarmManager.cancel(pi)
            }
        }
    }
}

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Sự kiện"
        val offset = intent.getIntExtra(EXTRA_OFFSET, 0)
        val day = intent.getLongExtra(EXTRA_DAY, 0L)
        val date = if (day != 0L) LocalDate.ofEpochDay(day) else LocalDate.now()
        val text = if (offset > 0) "Còn $offset ngày • ${date.dayOfMonth}/${date.monthValue}/${date.year}" else "Hôm nay • ${date.dayOfMonth}/${date.monthValue}/${date.year}"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // Android did not allow notifications; do not pretend a reminder was shown.
        }
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, LichGiaDinhVietApp.REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        NotificationManagerCompat.from(context).notify(title.hashCode(), notification)
        // After a reminder fires, reschedule from the new current time.
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                scheduler.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "vn.lichgiadinhviet.app.action.REMIND"
        const val EXTRA_TITLE = "title"
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_DAY = "day"
        const val EXTRA_OFFSET = "offset"
    }
}

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                scheduler.rescheduleAll()
            } finally {
                pending.finish()
            }
        }
    }
}
