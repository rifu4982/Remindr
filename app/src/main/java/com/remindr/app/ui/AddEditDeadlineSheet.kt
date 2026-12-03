package com.remindr.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.data.AppTheme
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.Deadline
import com.remindr.app.data.DeadlineCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val REMINDER_OPTIONS = listOf(
    0 to "Exact",
    15 to "15m",
    30 to "30m",
    60 to "1h",
    180 to "3h",
    1440 to "1 day"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDeadlineSheet(
    currentTheme: AppTheme,
    existing: Deadline?,
    onSave: (Deadline) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color.White else Color(0xFF101A1F)
    val sheetText = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color(0xFF1F1515) else Color(0xFFF4F8F8)

    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var course by remember(existing) { mutableStateOf(existing?.course ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: DeadlineCategory.EXAM) }
    var dueAtMillis by remember(existing) {
        mutableLongStateOf(existing?.dueAtMillis ?: (System.currentTimeMillis() + 24L * 3600_000L))
    }
    var reminderOffset by remember(existing) { mutableIntStateOf(existing?.reminderOffsetMinutes ?: 30) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }

    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = sheetText,
        unfocusedTextColor = sheetText,
        focusedBorderColor = Color(0xFF2DD4BF),
        unfocusedBorderColor = sheetText.copy(alpha = 0.28f),
        focusedLabelColor = Color(0xFF2DD4BF),
        unfocusedLabelColor = sheetText.copy(alpha = 0.7f)
    )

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
                    text = if (existing == null) "New Exam Date" else "Edit Exam Date",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sheetText
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = sheetText)
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title *") },
                placeholder = { Text("e.g., Algorithm Midterm Exam") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = course,
                onValueChange = { course = it },
                label = { Text("Course / Subject") },
                placeholder = { Text("e.g., SWE-321") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = sheetText.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(6.dp))
            DeadlineCategory.entries.chunked(3).forEach { rowCats ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowCats.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = {
                                Text(
                                    text = cat.label,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Exam Date & Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = sheetText.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val cal = Calendar.getInstance().apply { timeInMillis = dueAtMillis }
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    val updated = Calendar.getInstance().apply {
                                        timeInMillis = dueAtMillis
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, day)
                                    }
                                    dueAtMillis = updated.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = sheetText.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, sheetText.copy(alpha = 0.24f))
                ) {
                    Text(
                        text = dateFormatter.format(Date(dueAtMillis)),
                        color = sheetText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val cal = Calendar.getInstance().apply { timeInMillis = dueAtMillis }
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val updated = Calendar.getInstance().apply {
                                        timeInMillis = dueAtMillis
                                        set(Calendar.HOUR_OF_DAY, hour)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                    }
                                    dueAtMillis = updated.timeInMillis
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                false
                            ).show()
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = sheetText.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, sheetText.copy(alpha = 0.24f))
                ) {
                    Text(
                        text = timeFormatter.format(Date(dueAtMillis)),
                        color = sheetText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Smart Reminder Before Exam Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = sheetText.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                REMINDER_OPTIONS.take(3).forEach { (mins, lbl) ->
                    FilterChip(
                        selected = reminderOffset == mins,
                        onClick = { reminderOffset = mins },
                        label = { Text(lbl, fontSize = 11.5.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                REMINDER_OPTIONS.drop(3).forEach { (mins, lbl) ->
                    FilterChip(
                        selected = reminderOffset == mins,
                        onClick = { reminderOffset = mins },
                        label = { Text(lbl, fontSize = 11.5.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Room number, syllabus topics, or link...") },
                maxLines = 3,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) return@Button
                    val saved = Deadline(
                        id = existing?.id ?: "d_${System.currentTimeMillis()}",
                        title = trimmed,
                        course = course.trim(),
                        category = category,
                        dueAtMillis = dueAtMillis,
                        reminderOffsetMinutes = reminderOffset,
                        notes = notes.trim(),
                        completed = existing?.completed ?: false
                    )
                    onSave(saved)
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color(0xFF7A1E1F) else Color(0xFF2DD4BF),
                    contentColor = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color.White else Color(0xFF032227)
                )
            ) {
                Text(
                    text = if (existing == null) "Save Exam Date" else "Save Changes",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
