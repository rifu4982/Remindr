package com.remindr.app

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlarmActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_DISMISS = "com.remindr.app.ACTION_DISMISS"
        const val ACTION_SNOOZE = "com.remindr.app.ACTION_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", 7001)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(alarmId)

        if (intent.action == ACTION_SNOOZE) {
            val title = intent.getStringExtra("title") ?: "Exam Reminder"
            val room = intent.getStringExtra("room") ?: ""
            val notes = intent.getStringExtra("notes") ?: ""
            val msg = intent.getStringExtra("msg") ?: "Exam time eshe gese!"
            val soundId = intent.getStringExtra("sound_id") ?: "phone_alarm"
            val nextTrigger = System.currentTimeMillis() + 10 * 60 * 1000L
            ExamAlarmScheduler.scheduleAlarm(context, alarmId, nextTrigger, title, room, notes, msg, soundId)
            Toast.makeText(context, "Exam alarm snoozed for 10 min", Toast.LENGTH_SHORT).show()
        }
    }
}
