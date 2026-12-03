package com.remindr.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.remindr.app.MainActivity
import com.remindr.app.data.Deadline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReminderAlarmScheduler {

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleDeadline(context: Context, deadline: Deadline) {
        if (deadline.completed) {
            cancelDeadline(context, deadline.id)
            return
        }
        val triggerAt = deadline.triggerAtMillis
        if (triggerAt <= System.currentTimeMillis()) return

        val dueText = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
            .format(Date(deadline.dueAtMillis))
        val title = "${deadline.category.label}: ${deadline.title}"
        val body = buildString {
            if (deadline.course.isNotBlank()) {
                append(deadline.course)
                append(" · ")
            }
            append("Due ")
            append(dueText)
        }

        scheduleAtMillis(
            context = context,
            deadlineId = deadline.id,
            triggerAtMillis = triggerAt,
            title = title,
            body = body
        )
    }

    fun scheduleSnooze10m(context: Context, deadlineId: String, title: String, body: String) {
        val snoozeTime = System.currentTimeMillis() + 10L * 60_000L
        scheduleAtMillis(
            context = context,
            deadlineId = "${deadlineId}_snooze",
            triggerAtMillis = snoozeTime,
            title = "Snoozed: $title",
            body = body
        )
    }

    fun scheduleAtMillis(
        context: Context,
        deadlineId: String,
        triggerAtMillis: Long,
        title: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = deadlineId.hashCode() and 0x7FFFFFFF

        val receiverIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderNotificationHelper.EXTRA_DEADLINE_ID, deadlineId)
            putExtra(ReminderNotificationHelper.EXTRA_TITLE, title)
            putExtra(ReminderNotificationHelper.EXTRA_BODY, body)
        }
        val alarmPending = PendingIntent.getBroadcast(
            context,
            requestCode,
            receiverIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showAppIntent = Intent(context, MainActivity::class.java)
        val showAppPending = PendingIntent.getActivity(
            context,
            requestCode,
            showAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Primary: AlarmManager.setAlarmClock() for maximum reliability in Doze mode / app closed
        try {
            if (canScheduleExactAlarms(context)) {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showAppPending)
                alarmManager.setAlarmClock(alarmClockInfo, alarmPending)
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    alarmPending
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                alarmPending
            )
        }
    }

    fun cancelDeadline(context: Context, deadlineId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val requestCode = deadlineId.hashCode() and 0x7FFFFFFF
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    fun rescheduleAll(context: Context, deadlines: List<Deadline>) {
        deadlines.forEach { scheduleDeadline(context, it) }
    }
}
