package com.remindr.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

object ExamAlarmScheduler {
    private const val PREFS = "remindr_exam_alarms_v3"
    private const val KEY_ALARMS = "saved_alarms"

    fun scheduleAlarm(
        context: Context,
        alarmId: Int,
        triggerAtMillis: Long,
        title: String,
        room: String,
        notes: String,
        msg: String,
        soundId: String = "phone_alarm",
        persist: Boolean = true
    ): Boolean {
        val safeTrigger = if (triggerAtMillis <= System.currentTimeMillis()) {
            System.currentTimeMillis() + 1500L
        } else {
            triggerAtMillis
        }

        val intent = Intent(context, ExamAlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarmId)
            putExtra("title", title)
            putExtra("room", room)
            putExtra("notes", notes)
            putExtra("msg", msg)
            putExtra("sound_id", soundId)
        }

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getBroadcast(context, alarmId, intent, flags)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val showIntent = Intent(context, MainActivity::class.java)
                val showPi = PendingIntent.getActivity(context, alarmId, showIntent, flags)
                val info = AlarmManager.AlarmClockInfo(safeTrigger, showPi)
                am.setAlarmClock(info, pi)
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
            }
        } catch (_: SecurityException) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, safeTrigger, pi)
                }
            } catch (_: Exception) {
                return false
            }
        } catch (_: Exception) {
            return false
        }

        if (persist) {
            saveAlarmRecord(context, alarmId, safeTrigger, title, room, notes, msg, soundId)
        }
        return true
    }

    fun cancelAlarm(context: Context, alarmId: Int) {
        val intent = Intent(context, ExamAlarmReceiver::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getBroadcast(context, alarmId, intent, flags)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi)
        removeAlarmRecord(context, alarmId)
    }

    fun rescheduleAll(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY_ALARMS, "[]") ?: "[]"
        val now = System.currentTimeMillis()
        try {
            val arr = JSONArray(raw)
            val kept = JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val trig = obj.optLong("triggerAt", 0L)
                if (trig > now) {
                    scheduleAlarm(
                        context = context,
                        alarmId = obj.optInt("id", 5000 + i),
                        triggerAtMillis = trig,
                        title = obj.optString("title", "Exam Reminder"),
                        room = obj.optString("room", ""),
                        notes = obj.optString("notes", ""),
                        msg = obj.optString("msg", "Exam time eshe gese!"),
                        soundId = obj.optString("soundId", "phone_alarm"),
                        persist = false
                    )
                    kept.put(obj)
                }
            }
            sp.edit().putString(KEY_ALARMS, kept.toString()).apply()
        } catch (_: Exception) {
        }
    }

    private fun saveAlarmRecord(
        context: Context,
        alarmId: Int,
        triggerAt: Long,
        title: String,
        room: String,
        notes: String,
        msg: String,
        soundId: String
    ) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY_ALARMS, "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            val updated = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                if (o.optInt("id") != alarmId) updated.put(o)
            }
            val item = JSONObject().apply {
                put("id", alarmId)
                put("triggerAt", triggerAt)
                put("title", title)
                put("room", room)
                put("notes", notes)
                put("msg", msg)
                put("soundId", soundId)
            }
            updated.put(item)
            sp.edit().putString(KEY_ALARMS, updated.toString()).apply()
        } catch (_: Exception) {
        }
    }

    private fun removeAlarmRecord(context: Context, alarmId: Int) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY_ALARMS, "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            val updated = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                if (o.optInt("id") != alarmId) updated.put(o)
            }
            sp.edit().putString(KEY_ALARMS, updated.toString()).apply()
        } catch (_: Exception) {
        }
    }
}
