package com.remindr.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.R
import com.remindr.app.data.AppTheme
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.UserProfile

@Composable
fun LoginScreen(
    theme: AppTheme,
    savedProfiles: List<UserProfile>,
    onSignIn: (email: String, displayName: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = theme.onCard,
        unfocusedTextColor = theme.onCard,
        focusedBorderColor = theme.accent,
        unfocusedBorderColor = theme.border,
        focusedLabelColor = theme.accent,
        unfocusedLabelColor = theme.onCardMuted
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TopographicBackground(theme = theme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF3D5444)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Remindr logo",
                    modifier = Modifier.size(82.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Welcome to Remindr",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = theme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sign in with your Gmail so your exams, quizzes & reminders stay saved privately under your account.",
                fontSize = 12.5.sp,
                color = theme.onBackgroundMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = theme.surface,
                border = BorderStroke(1.dp, theme.border)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Sign in with Gmail",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.onCard
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorText = null
                        },
                        label = { Text("Gmail Address *") },
                        placeholder = { Text("yourname@gmail.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Your Name (Optional)") },
                        placeholder = { Text("e.g., Rifat") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorText!!,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF43F5E)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val trimmed = email.trim().lowercase()
                            val valid = trimmed.contains("@") && trimmed.substringAfter("@").contains(".")
                            if (!valid) {
                                errorText = "Please enter a valid Gmail address (e.g. name@gmail.com)"
                            } else {
                                onSignIn(trimmed, displayName.trim())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent,
                            contentColor = theme.onAccent
                        )
                    ) {
                        Text(
                            text = "Continue with Gmail",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (savedProfiles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "RECENT ACCOUNTS ON THIS DEVICE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                    color = theme.onBackgroundMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, bottom = 8.dp)
                )
                savedProfiles.forEach { profile ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSignIn(profile.email, profile.displayName) },
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surface,
                        border = BorderStroke(1.dp, theme.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(theme.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.initial,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = theme.onAccent,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName.ifBlank { profile.email.substringBefore("@") },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.onCard
                                )
                                Text(
                                    text = profile.email,
                                    fontSize = 12.sp,
                                    color = theme.onCardMuted
                                )
                            }
                            Text(
                                text = "Sign in",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.accent
                            )
                        }
                    }
                }
            }
        }
    }
}
