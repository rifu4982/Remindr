package com.remindr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.remindr.app.data.DeadlineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val repo = DeadlineRepository(context.applicationContext)
                    val deadlines = repo.getDeadlinesOnce()
                    ReminderAlarmScheduler.rescheduleAll(context.applicationContext, deadlines)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
