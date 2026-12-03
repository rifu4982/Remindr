package com.remindr.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.CustomThemeConfig
import com.remindr.app.data.toAppTheme
import com.remindr.app.data.CloudSyncService
import com.remindr.app.data.DeadlineRepository
import com.remindr.app.data.ThemePreferenceStore
import com.remindr.app.data.UserAccountStore
import com.remindr.app.notifications.ReminderAlarmScheduler
import com.remindr.app.notifications.ReminderNotificationHelper
import com.remindr.app.ui.LoginScreen
import com.remindr.app.ui.RemindrScreen
import com.remindr.app.updater.AppUpdater
import com.remindr.app.updater.UpdateInfo
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var themeStore: ThemePreferenceStore
    private lateinit var repository: DeadlineRepository
    private lateinit var accountStore: UserAccountStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        themeStore = ThemePreferenceStore(applicationContext)
        repository = DeadlineRepository(applicationContext)
        accountStore = UserAccountStore(applicationContext)
        ReminderNotificationHelper.ensureChannel(applicationContext)

        val currentVersion = AppUpdater.getCurrentVersionName(this)

        setContent {
            val currentTheme by themeStore.selectedTheme.collectAsStateWithLifecycle(
                initialValue = AppThemeStyle.MIDNIGHT_TEAL.toAppTheme()
            )
            val activeUser by accountStore.activeUserFlow.collectAsStateWithLifecycle(
                initialValue = null
            )
            val savedProfiles by accountStore.savedProfilesFlow.collectAsStateWithLifecycle(
                initialValue = emptyList()
            )
            val customThemeConfig by themeStore.customThemeConfig.collectAsStateWithLifecycle(
                initialValue = CustomThemeConfig()
            )
            val scope = rememberCoroutineScope()

            var notifEnabled by remember {
                mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(this))
            }
            var exactEnabled by remember {
                mutableStateOf(ReminderAlarmScheduler.canScheduleExactAlarms(this))
            }

            // In-App Auto-Update state
            var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
            var persistentUpdateBanner by remember { mutableStateOf<UpdateInfo?>(null) }
            var isDownloadingUpdate by remember { mutableStateOf(false) }
            var downloadProgress by remember { mutableFloatStateOf(0f) }

            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                notifEnabled = granted || ReminderNotificationHelper.hasNotificationPermission(this)
                exactEnabled = ReminderAlarmScheduler.canScheduleExactAlarms(this)
                if (notifEnabled && !exactEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    runCatching { startActivity(intent) }
                }
            }

            LaunchedEffect(Unit) {
                val found = AppUpdater.checkForUpdate(applicationContext)
                if (found != null) {
                    availableUpdate = found
                    persistentUpdateBanner = found
                }
            }

            LaunchedEffect(currentTheme) {
                val barStyle = if (currentTheme.isLight) {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val colorScheme = if (currentTheme.isLight) {
                lightColorScheme(
                    primary = currentTheme.accent,
                    onPrimary = currentTheme.onAccent,
                    background = currentTheme.background,
                    surface = currentTheme.surface
                )
            } else {
                darkColorScheme(
                    primary = currentTheme.accent,
                    onPrimary = currentTheme.onAccent,
                    background = currentTheme.background,
                    surface = currentTheme.surface
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                val user = activeUser
                if (user == null) {
                    LoginScreen(
                        theme = currentTheme,
                        savedProfiles = savedProfiles,
                        onSignIn = { email, name ->
                            scope.launch {
                                accountStore.signIn(email, name)
                                CloudSyncService.reportUserLogin(email, name)
                                val cloudDeadlines = CloudSyncService.pullUserDeadlines(email)
                                if (!cloudDeadlines.isNullOrEmpty()) {
                                    repository.saveDeadlines(cloudDeadlines, email)
                                }
                            }
                        }
                    )
                } else {
                    val userDeadlinesFlow = remember(user.email) {
                        repository.deadlinesFlowForUser(user.email)
                    }
                    val deadlines by userDeadlinesFlow.collectAsStateWithLifecycle(
                        initialValue = emptyList()
                    )

                    LaunchedEffect(user.email) {
                        CloudSyncService.reportUserLogin(user.email, user.displayName)
                    }

                    LaunchedEffect(deadlines) {
                        ReminderAlarmScheduler.rescheduleAll(applicationContext, deadlines)
                    }

                    RemindrScreen(
                        theme = currentTheme,
                        user = user,
                        savedProfiles = savedProfiles,
                        deadlines = deadlines,
                        notificationsEnabled = notifEnabled,
                        exactAlarmsEnabled = exactEnabled,
                        currentVersion = currentVersion,
                        pendingUpdateBanner = persistentUpdateBanner,
                        onOpenUpdatePopup = { availableUpdate = persistentUpdateBanner },
                        customThemeConfig = customThemeConfig,
                        onSelectTheme = { style ->
                            scope.launch { themeStore.saveTheme(style) }
                        },
                        onSaveCustomTheme = { cfg ->
                            scope.launch { themeStore.saveCustomTheme(cfg) }
                        },
                        onUpsertDeadline = { item ->
                            scope.launch {
                                val updatedList = repository.upsertDeadline(item, user.email)
                                ReminderAlarmScheduler.scheduleDeadline(applicationContext, item)
                                CloudSyncService.pushUserDeadlines(user.email, updatedList)
                            }
                        },
                        onToggleCompleted = { id ->
                            scope.launch {
                                val updated = repository.toggleCompleted(id, user.email)
                                if (updated != null) {
                                    ReminderAlarmScheduler.scheduleDeadline(applicationContext, updated)
                                    val list = repository.getDeadlinesOnce(user.email)
                                    CloudSyncService.pushUserDeadlines(user.email, list)
                                }
                            }
                        },
                        onDeleteDeadline = { id ->
                            scope.launch {
                                val updatedList = repository.deleteDeadline(id, user.email)
                                ReminderAlarmScheduler.cancelDeadline(applicationContext, id)
                                CloudSyncService.pushUserDeadlines(user.email, updatedList)
                            }
                        },
                        onRequestPermissions = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderNotificationHelper.hasNotificationPermission(this)
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                !ReminderAlarmScheduler.canScheduleExactAlarms(this)
                            ) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:$packageName")
                                }
                                runCatching { startActivity(intent) }
                            } else {
                                notifEnabled = ReminderNotificationHelper.hasNotificationPermission(this)
                                exactEnabled = ReminderAlarmScheduler.canScheduleExactAlarms(this)
                                ReminderNotificationHelper.showTestNotification(applicationContext)
                            }
                        },
                        onTestNotification = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderNotificationHelper.hasNotificationPermission(this)
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                ReminderNotificationHelper.showTestNotification(applicationContext)
                            }
                        },
                        onCheckForUpdate = {
                            scope.launch {
                                Toast.makeText(this@MainActivity, "Checking for updates...", Toast.LENGTH_SHORT).show()
                                val info = AppUpdater.checkForUpdate(applicationContext)
                                if (info != null) {
                                    availableUpdate = info
                                    persistentUpdateBanner = info
                                } else {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "You are on the latest version (v$currentVersion)",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onSignOut = {
                            scope.launch { accountStore.signOut() }
                        }
                    )
                }

                availableUpdate?.let { update ->
                    AlertDialog(
                        onDismissRequest = {
                            if (!isDownloadingUpdate) availableUpdate = null
                        },
                        title = {
                            Text(
                                text = "Update Available (v${update.latestVersion})",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column {
                                Text(text = update.releaseNotes)
                                if (isDownloadingUpdate) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    LinearProgressIndicator(
                                        progress = { downloadProgress },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "Downloading... ${(downloadProgress * 100).toInt()}%")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !isDownloadingUpdate,
                                onClick = {
                                    if (!AppUpdater.canInstallPackages(this@MainActivity)) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Allow 'Install unknown apps' for Remindr, then tap Update Now again.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        AppUpdater.openUnknownSourcesSettings(this@MainActivity)
                                        return@TextButton
                                    }
                                    scope.launch {
                                        isDownloadingUpdate = true
                                        downloadProgress = 0f
                                        val apkFile = AppUpdater.downloadApk(
                                            context = applicationContext,
                                            downloadUrl = update.apkDownloadUrl,
                                            onProgress = { p -> downloadProgress = p }
                                        )
                                        isDownloadingUpdate = false
                                        if (apkFile != null) {
                                            availableUpdate = null
                                            AppUpdater.installApk(this@MainActivity, apkFile)
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Download failed. Check your internet and try again.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    text = if (isDownloadingUpdate) "Downloading..." else "Update Now",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        dismissButton = {
                            if (!isDownloadingUpdate) {
                                TextButton(onClick = { availableUpdate = null }) {
                                    Text("Later")
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ReminderNotificationHelper.ensureChannel(applicationContext)
    }
}
