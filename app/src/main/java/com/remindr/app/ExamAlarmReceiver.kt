package com.remindr.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build

class ExamAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra("alarm_id", 7001)
        val title = intent.getStringExtra("title") ?: "Exam Time Reminder"
        val room = intent.getStringExtra("room") ?: ""
        val notes = intent.getStringExtra("notes") ?: ""
        val msg = intent.getStringExtra("msg") ?: "Exam time eshe gese! Preparation check koro."
        val soundId = intent.getStringExtra("sound_id") ?: "phone_alarm"

        showAlarmNotificationAndPopup(context, alarmId, title, room, notes, msg, soundId)
    }

    companion object {
        fun resolveSoundUri(context: Context, soundId: String): Uri {
            val rawRes = when (soundId) {
                "urgent_bell" -> R.raw.sound_urgent_bell
                "soft_chime" -> R.raw.sound_soft_chime
                "digital_beep" -> R.raw.sound_digital_beep
                "radar_pulse" -> R.raw.sound_radar_pulse
                "zen_gong" -> R.raw.sound_zen_gong
                else -> 0
            }
            if (rawRes != 0) {
                return Uri.parse("android.resource://${context.packageName}/$rawRes")
            }
            return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        fun showAlarmNotificationAndPopup(
            context: Context,
            alarmId: Int,
            title: String,
            room: String,
            notes: String,
            msg: String,
            soundId: String = "phone_alarm"
        ) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val chId = "remindr_exam_alarm_$soundId"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val alarmSound = resolveSoundUri(context, soundId)
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val channel = NotificationChannel(
                    chId,
                    "Exam Alarm ($soundId)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Full-screen alarm-style alerts for pinned exams"
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 500, 300, 500, 300, 700)
                    setSound(alarmSound, attrs)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setBypassDnd(true)
                }
                nm.createNotificationChannel(channel)
            }

            val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val alarmScreenIntent = Intent(context, ExamAlarmActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra("alarm_id", alarmId)
                putExtra("title", title)
                putExtra("room", room)
                putExtra("notes", notes)
                putExtra("msg", msg)
                putExtra("sound_id", soundId)
            }
            val fullScreenPi = PendingIntent.getActivity(context, alarmId, alarmScreenIntent, piFlags)

            val snoozeIntent = Intent(context, AlarmActionReceiver::class.java).apply {
                action = AlarmActionReceiver.ACTION_SNOOZE
                putExtra("alarm_id", alarmId)
                putExtra("title", title)
                putExtra("room", room)
                putExtra("notes", notes)
                putExtra("msg", msg)
                putExtra("sound_id", soundId)
            }
            val snoozePi = PendingIntent.getBroadcast(context, alarmId + 10000, snoozeIntent, piFlags)

            val dismissIntent = Intent(context, AlarmActionReceiver::class.java).apply {
                action = AlarmActionReceiver.ACTION_DISMISS
                putExtra("alarm_id", alarmId)
            }
            val dismissPi = PendingIntent.getBroadcast(context, alarmId + 20000, dismissIntent, piFlags)

            val bodyText = if (room.isNotBlank()) "$msg · $room" else msg
            val bigText = if (notes.isNotBlank()) "$bodyText\n\n$notes" else bodyText

            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, chId)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(context)
            }

            builder
                .setSmallIcon(R.drawable.ic_notification_mountain)
                .setContentTitle("🚨 $title")
                .setContentText(bodyText)
                .setStyle(Notification.BigTextStyle().bigText(bigText))
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setOngoing(true)
                .setContentIntent(fullScreenPi)
                .setFullScreenIntent(fullScreenPi, true)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                builder.addAction(Notification.Action.Builder(null, "Snooze 10m", snoozePi).build())
                builder.addAction(Notification.Action.Builder(null, "Dismiss", dismissPi).build())
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                builder.setPriority(Notification.PRIORITY_MAX)
                @Suppress("DEPRECATION")
                builder.setDefaults(Notification.DEFAULT_ALL)
            }

            nm.notify(alarmId, builder.build())

            try {
                context.startActivity(alarmScreenIntent)
            } catch (_: Exception) {
            }
        }
    }
}
