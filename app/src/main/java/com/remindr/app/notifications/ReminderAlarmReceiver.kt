package com.remindr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "Remindr:ReminderWakeLock"
        )
        try {
            wakeLock?.acquire(5_000L)
            val deadlineId = intent.getStringExtra(ReminderNotificationHelper.EXTRA_DEADLINE_ID)
                ?: "remindr_${System.currentTimeMillis()}"
            val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE)
                ?: "Remindr Deadline Alert"
            val body = intent.getStringExtra(ReminderNotificationHelper.EXTRA_BODY)
                ?: "You have an upcoming exam or deadline."

            ReminderNotificationHelper.showReminderNotification(
                context = context,
                deadlineId = deadlineId,
                title = title,
                body = body
            )
        } finally {
            if (wakeLock?.isHeld == true) {
                wakeLock.release()
            }
        }
    }
}
