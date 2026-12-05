package com.remindr.app

import android.app.Activity
import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class ExamAlarmActivity : Activity() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var alarmId: Int = 7001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen & wake display like a real mobile alarm
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        alarmId = intent.getIntExtra("alarm_id", 7001)
        val title = intent.getStringExtra("title") ?: "Exam Time Reminder"
        val room = intent.getStringExtra("room") ?: ""
        val notes = intent.getStringExtra("notes") ?: ""
        val msg = intent.getStringExtra("msg") ?: "Exam time eshe gese! Preparation check koro."

        setContentView(buildAlarmUi(title, room, notes, msg))
        startAlarmSoundAndVibration()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun roundedBg(fillColor: Int, radiusDp: Int, strokeColor: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeColor != 0) setStroke(dp(1), strokeColor)
        }
    }

    private fun buildAlarmUi(title: String, room: String, notes: String, msg: String): ScrollView {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.parseColor("#12080A"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(42), dp(24), dp(36))
        }

        val iconCircle = TextView(this).apply {
            text = "⏰"
            textSize = 38f
            gravity = Gravity.CENTER
            background = roundedBg(Color.parseColor("#DC2626"), 44)
            layoutParams = LinearLayout.LayoutParams(dp(88), dp(88)).apply {
                bottomMargin = dp(18)
            }
        }
        root.addView(iconCircle)

        val kicker = TextView(this).apply {
            text = "🚨 EXAM TIME ALARM"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FCA5A5"))
            letterSpacing = 0.14f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(kicker)

        val titleView = TextView(this).apply {
            text = title
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(6))
        }
        root.addView(titleView)

        val subView = TextView(this).apply {
            text = if (room.isNotBlank()) "📍 $room\n$msg" else msg
            textSize = 14f
            setTextColor(Color.parseColor("#E5E7EB"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(18))
        }
        root.addView(subView)

        if (notes.isNotBlank()) {
            val noteBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(Color.parseColor("#241518"), 18, Color.parseColor("#523036"))
                setPadding(dp(16), dp(14), dp(16), dp(14))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(22) }
            }
            val noteLabel = TextView(this).apply {
                text = "📌 PINNED EXAM NOTE"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#FDE68A"))
                setPadding(0, 0, 0, dp(6))
            }
            val noteBody = TextView(this).apply {
                text = notes
                textSize = 13.5f
                setTextColor(Color.parseColor("#F8FAFC"))
                setLineSpacing(dp(3).toFloat(), 1f)
            }
            noteBox.addView(noteLabel)
            noteBox.addView(noteBody)
            root.addView(noteBox)
        }

        val dismissBtn = Button(this).apply {
            text = "✅  I'M READY (STOP ALARM)"
            textSize = 15f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#052E16"))
            background = roundedBg(Color.parseColor("#4ADE80"), 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply { bottomMargin = dp(10) }
            setOnClickListener {
                stopAlarmAndClearNotification()
                Toast.makeText(this@ExamAlarmActivity, "Best of luck for your exam!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(dismissBtn)

        val snoozeBtn = Button(this).apply {
            text = "⏱️  SNOOZE 10 MINUTES"
            textSize = 14.5f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = roundedBg(Color.parseColor("#2C2426"), 16, Color.parseColor("#524548"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply { bottomMargin = dp(10) }
            setOnClickListener {
                stopAlarmAndClearNotification()
                val nextTrigger = System.currentTimeMillis() + 10 * 60 * 1000L
                ExamAlarmScheduler.scheduleAlarm(
                    context = this@ExamAlarmActivity,
                    alarmId = alarmId,
                    triggerAtMillis = nextTrigger,
                    title = title,
                    room = room,
                    notes = notes,
                    msg = msg
                )
                Toast.makeText(this@ExamAlarmActivity, "Snoozed for 10 minutes", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        root.addView(snoozeBtn)

        val openBtn = Button(this).apply {
            text = "📝  OPEN IN REMINDR"
            textSize = 14f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FDE68A"))
            background = roundedBg(Color.parseColor("#2E2616"), 16, Color.parseColor("#6B5A32"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            )
            setOnClickListener {
                stopAlarmAndClearNotification()
                val launch = Intent(this@ExamAlarmActivity, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                startActivity(launch)
                finish()
            }
        }
        root.addView(openBtn)

        scroll.addView(root)
        return scroll
    }

    private fun startAlarmSoundAndVibration() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@ExamAlarmActivity, uri)
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
        }

        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val pattern = longArrayOf(0, 600, 400, 600, 400)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
        }
    }

    private fun stopAlarmAndClearNotification() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(alarmId)
    }

    override fun onDestroy() {
        stopAlarmAndClearNotification()
        super.onDestroy()
    }
}
