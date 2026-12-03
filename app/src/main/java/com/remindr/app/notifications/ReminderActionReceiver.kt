package com.remindr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.remindr.app.data.DeadlineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra(ReminderNotificationHelper.EXTRA_NOTIFICATION_ID, -1)
        if (notifId != -1) {
            NotificationManagerCompat.from(context).cancel(notifId)
        }

        val deadlineId = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DEADLINE_ID) ?: return
        when (intent.action) {
            ReminderNotificationHelper.ACTION_SNOOZE_10M -> {
                val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE)
                    ?: "Remindr Alert"
                val body = intent.getStringExtra(ReminderNotificationHelper.EXTRA_BODY)
                    ?: "Snoozed reminder"
                ReminderAlarmScheduler.scheduleSnooze10m(context, deadlineId, title, body)
            }
            ReminderNotificationHelper.ACTION_MARK_DONE -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        DeadlineRepository(context.applicationContext).markCompleted(deadlineId)
                        ReminderAlarmScheduler.cancelDeadline(context.applicationContext, deadlineId)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
