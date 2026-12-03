package com.remindr.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.data.AppTheme
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.CloudSyncService
import com.remindr.app.data.UserProfile
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ADMIN_PIN = "2026"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelSheet(
    currentTheme: AppTheme,
    localProfiles: List<UserProfile>,
    activeEmail: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color.White else Color(0xFF101A1F)
    val sheetText = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color(0xFF1F1515) else Color(0xFFF4F8F8)

    var pinInput by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    var isLoadingCloud by remember { mutableStateOf(false) }
    var cloudError by remember { mutableStateOf(false) }
    var displayedProfiles by remember(localProfiles) { mutableStateOf(localProfiles) }

    val scope = rememberCoroutineScope()
    val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    fun refreshFromCloud() {
        scope.launch {
            isLoadingCloud = true
            cloudError = false
            val cloudUsers = CloudSyncService.fetchAllUsers()
            isLoadingCloud = false
            if (cloudUsers != null) {
                val merged = (cloudUsers + localProfiles)
                    .distinctBy { it.email.trim().lowercase() }
                    .sortedByDescending { it.lastLoginMillis }
                displayedProfiles = merged
            } else {
                cloudError = true
            }
        }
    }

    LaunchedEffect(unlocked) {
        if (unlocked) refreshFromCloud()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = sheetText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Admin Access Panel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sheetText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (unlocked) {
                        IconButton(onClick = { refreshFromCloud() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Live Users", tint = Color(0xFF2DD4BF))
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = sheetText)
                    }
                }
            }

            if (!unlocked) {
                Text(
                    text = "Enter Admin PIN to view all live logged-in Gmail accounts across all devices.",
                    fontSize = 12.sp,
                    color = sheetText.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter(Char::isDigit).take(6)
                        pinError = null
                    },
                    label = { Text("Admin PIN") },
                    placeholder = { Text("Enter 4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = sheetText,
                        unfocusedTextColor = sheetText,
                        focusedBorderColor = Color(0xFF2DD4BF),
                        unfocusedBorderColor = sheetText.copy(alpha = 0.28f),
                        focusedLabelColor = Color(0xFF2DD4BF),
                        unfocusedLabelColor = sheetText.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (pinError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pinError!!,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF43F5E)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (pinInput == ADMIN_PIN) {
                            unlocked = true
                        } else {
                            pinError = "Incorrect Admin PIN. Try again."
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2DD4BF),
                        contentColor = Color(0xFF032227)
                    )
                ) {
                    Text("Unlock Admin Panel", fontWeight = FontWeight.ExtraBold)
                }
            } else {
                val totalLogins = displayedProfiles.sumOf { it.loginCount }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = sheetText.copy(alpha = 0.08f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOTAL USERS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = sheetText.copy(alpha = 0.65f))
                            Text(displayedProfiles.size.toString(), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = sheetText)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = sheetText.copy(alpha = 0.08f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TOTAL LOGINS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = sheetText.copy(alpha = 0.65f))
                            Text(totalLogins.toString(), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = sheetText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isLoadingCloud) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF2DD4BF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Syncing live users from Firebase...", fontSize = 12.sp, color = Color(0xFF2DD4BF))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else if (cloudError) {
                    Text(
                        text = "Offline mode: showing cached local logins (tap refresh when online).",
                        fontSize = 11.5.sp,
                        color = Color(0xFFF59E0B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = "LIVE LOGGED-IN GMAIL ACCOUNTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                    color = sheetText.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (displayedProfiles.isEmpty()) {
                    Text(
                        text = "No login records yet.",
                        fontSize = 13.sp,
                        color = sheetText.copy(alpha = 0.7f)
                    )
                } else {
                    displayedProfiles.forEach { p ->
                        val isCurrent = p.email.equals(activeEmail, ignoreCase = true)
                        val lastSeen = if (p.lastLoginMillis > 0L) {
                            dateFmt.format(Date(p.lastLoginMillis))
                        } else {
                            "Active"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(sheetText.copy(alpha = 0.08f))
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) Color(0xFF2DD4BF) else Color(0xFF3D5444)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p.initial,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCurrent) Color(0xFF032227) else Color.White,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = p.displayName.ifBlank { p.email.substringBefore("@") },
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = sheetText
                                    )
                                    if (isCurrent) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xFF2DD4BF)
                                        ) {
                                            Text(
                                                text = "You",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF032227),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = p.email,
                                    fontSize = 12.sp,
                                    color = sheetText.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "Logins: ${p.loginCount} · Last: $lastSeen",
                                    fontSize = 11.sp,
                                    color = sheetText.copy(alpha = 0.60f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
