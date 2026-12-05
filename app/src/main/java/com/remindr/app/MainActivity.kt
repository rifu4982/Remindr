package com.remindr.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private val NOTIF_PERM_REQ = 2001

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#6E866A"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
            }
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                cacheMode = WebSettings.LOAD_DEFAULT
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)
                useWideViewPort = true
                loadWithOverviewMode = true
            }

            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(RemindrBridge(), "RemindrBridge")
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIF_PERM_REQ)
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized) {
            webView.evaluateJavascript("window.handleAndroidBack ? window.handleAndroidBack() : 'exit'") { res ->
                if (res == null || !res.contains("handled")) {
                    runOnUiThread { super.onBackPressed() }
                }
            }
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }

    inner class RemindrBridge {
        @JavascriptInterface
        fun scheduleExamAlarm(
            alarmId: Int,
            triggerAtMillis: Long,
            title: String,
            room: String,
            notes: String,
            msg: String
        ): Boolean {
            runOnUiThread { requestNotificationPermissionIfNeeded() }
            return ExamAlarmScheduler.scheduleAlarm(
                context = this@MainActivity,
                alarmId = alarmId,
                triggerAtMillis = triggerAtMillis,
                title = title,
                room = room,
                notes = notes,
                msg = msg
            )
        }

        @JavascriptInterface
        fun cancelExamAlarm(alarmId: Int) {
            ExamAlarmScheduler.cancelAlarm(this@MainActivity, alarmId)
        }

        @JavascriptInterface
        fun triggerTestAlarmNow(title: String, room: String, notes: String, msg: String) {
            runOnUiThread {
                requestNotificationPermissionIfNeeded()
                ExamAlarmReceiver.showAlarmNotificationAndPopup(
                    context = this@MainActivity,
                    alarmId = 7999,
                    title = title,
                    room = room,
                    notes = notes,
                    msg = msg
                )
            }
        }

        @JavascriptInterface
        fun scheduleFiveSecAlarm(title: String, room: String, notes: String, msg: String): Boolean {
            runOnUiThread { requestNotificationPermissionIfNeeded() }
            val trig = System.currentTimeMillis() + 5000L
            return ExamAlarmScheduler.scheduleAlarm(
                context = this@MainActivity,
                alarmId = 7995,
                triggerAtMillis = trig,
                title = title,
                room = room,
                notes = notes,
                msg = msg,
                persist = false
            )
        }

        @JavascriptInterface
        fun openNotifSettings() {
            runOnUiThread {
                try {
                    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                        }
                    } else {
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                    }
                    startActivity(intent)
                } catch (_: Exception) {
                }
            }
        }
    }
}
