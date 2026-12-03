package com.remindr.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.data.AppTheme
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.Deadline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrgentNotificationsSheet(
    currentTheme: AppTheme,
    urgentDeadlines: List<Deadline>,
    notificationsEnabled: Boolean,
    exactAlarmsEnabled: Boolean,
    currentVersion: String,
    onTestNotification: () -> Unit,
    onRequestPermissions: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color.White else Color(0xFF101A1F)
    val sheetText = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color(0xFF1F1515) else Color(0xFFF4F8F8)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = sheetText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Urgent & Reminders",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sheetText
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = sheetText)
                }
            }

            Text(
                text = "Deadlines due within 48 hours and mobile alarm controls.",
                fontSize = 12.sp,
                color = sheetText.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestNotification,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2DD4BF),
                        contentColor = Color(0xFF032227)
                    )
                ) {
                    Text(
                        text = "Test Notification",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onRequestPermissions,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7A1E1F),
                        contentColor = Color.White
                    )
                ) {
                    val label = if (notificationsEnabled && exactAlarmsEnabled) "Alerts Active" else "Enable Alerts"
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onCheckForUpdate,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "Check for App Updates (v$currentVersion)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = sheetText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (urgentDeadlines.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = sheetText.copy(alpha = 0.08f)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No urgent deadlines in the next 48 hours",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = sheetText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "You are comfortably ahead of schedule.",
                            fontSize = 12.sp,
                            color = sheetText.copy(alpha = 0.70f)
                        )
                    }
                }
            } else {
                urgentDeadlines.forEach { d ->
                    val cd = formatCountdown(d.dueAtMillis)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(sheetText.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = d.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = sheetText
                            )
                            Text(
                                text = "${formatDueDate(d.dueAtMillis)} · ${formatOffset(d.reminderOffsetMinutes)}",
                                fontSize = 11.5.sp,
                                color = sheetText.copy(alpha = 0.72f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF7A1E1F)
                        ) {
                            Text(
                                text = cd.first,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
