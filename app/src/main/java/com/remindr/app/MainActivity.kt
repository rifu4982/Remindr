package com.remindr.app

import android.Manifest
import android.accounts.AccountManager
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var previewPlayer: MediaPlayer? = null
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private val NOTIF_PERM_REQ = 2001
    private val GOOGLE_ACCT_REQ = 2004
    private val FILE_CHOOSER_REQ = 2005

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#6F866A"))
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
                allowContentAccess = true
                cacheMode = WebSettings.LOAD_DEFAULT
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)
                useWideViewPort = true
                loadWithOverviewMode = true
            }

            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = callback
                    return try {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "image/*"
                        }
                        startActivityForResult(Intent.createChooser(intent, "Select Background Image"), FILE_CHOOSER_REQ)
                        true
                    } catch (_: Exception) {
                        filePathCallback = null
                        false
                    }
                }
            }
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
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == FILE_CHOOSER_REQ) {
            val res = if (resultCode == RESULT_OK && data?.data != null) arrayOf(data.data!!) else null
            filePathCallback?.onReceiveValue(res)
            filePathCallback = null
            return
        }
        if (requestCode == GOOGLE_ACCT_REQ) {
            if (resultCode == RESULT_OK && data != null) {
                val email = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                if (!email.isNullOrBlank() && this::webView.isInitialized) {
                    val safe = email.replace("'", "\\'")
                    runOnUiThread {
                        webView.evaluateJavascript("window.onGoogleAccountPicked && window.onGoogleAccountPicked('$safe')", null)
                    }
                }
            } else if (this::webView.isInitialized) {
                runOnUiThread {
                    webView.evaluateJavascript("window.onGoogleAccountCancelled && window.onGoogleAccountCancelled()", null)
                }
            }
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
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

    private fun stopPreview() {
        try {
            previewPlayer?.stop()
            previewPlayer?.release()
        } catch (_: Exception) {
        }
        previewPlayer = null
    }

    override fun onDestroy() {
        stopPreview()
        if (this::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }

    inner class RemindrBridge {
        @JavascriptInterface
        fun getAppVersion(): String {
            return try {
                packageManager.getPackageInfo(packageName, 0).versionName ?: "3.3.0"
            } catch (_: Exception) {
                "3.3.0"
            }
        }

        @JavascriptInterface
        fun openExternalUrl(url: String) {
            runOnUiThread {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                } catch (_: Exception) {
                }
            }
        }

        @JavascriptInterface
        fun pickGoogleAccount() {
            runOnUiThread {
                try {
                    val intent = AccountManager.newChooseAccountIntent(
                        null, null, arrayOf("com.google"),
                        "Choose your main Gmail account for Remindr",
                        null, null, null
                    )
                    startActivityForResult(intent, GOOGLE_ACCT_REQ)
                } catch (_: Exception) {
                    if (this@MainActivity::webView.isInitialized) {
                        webView.evaluateJavascript("window.onGoogleAccountCancelled && window.onGoogleAccountCancelled()", null)
                    }
                }
            }
        }

        @JavascriptInterface
        fun previewNativeSound(soundId: String) {
            runOnUiThread {
                stopPreview()
                try {
                    val uri = ExamAlarmReceiver.resolveSoundUri(this@MainActivity, soundId)
                    previewPlayer = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        setDataSource(this@MainActivity, uri)
                        isLooping = false
                        setOnCompletionListener { stopPreview() }
                        prepare()
                        start()
                    }
                } catch (_: Exception) {
                }
            }
        }

        @JavascriptInterface
        fun scheduleExamAlarm(
            alarmId: Int,
            triggerAtMillis: Long,
            title: String,
            room: String,
            notes: String,
            msg: String,
            soundId: String
        ): Boolean {
            runOnUiThread { requestNotificationPermissionIfNeeded() }
            return ExamAlarmScheduler.scheduleAlarm(
                context = this@MainActivity,
                alarmId = alarmId,
                triggerAtMillis = triggerAtMillis,
                title = title,
                room = room,
                notes = notes,
                msg = msg,
                soundId = soundId
            )
        }

        @JavascriptInterface
        fun cancelExamAlarm(alarmId: Int) {
            ExamAlarmScheduler.cancelAlarm(this@MainActivity, alarmId)
        }

        @JavascriptInterface
        fun triggerTestAlarmNow(title: String, room: String, notes: String, msg: String, soundId: String) {
            runOnUiThread {
                requestNotificationPermissionIfNeeded()
                ExamAlarmReceiver.showAlarmNotificationAndPopup(
                    context = this@MainActivity,
                    alarmId = 7999,
                    title = title,
                    room = room,
                    notes = notes,
                    msg = msg,
                    soundId = soundId
                )
            }
        }

        @JavascriptInterface
        fun scheduleFiveSecAlarm(title: String, room: String, notes: String, msg: String, soundId: String): Boolean {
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
                soundId = soundId,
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
