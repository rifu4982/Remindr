package com.remindr.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.data.AppTheme
import com.remindr.app.data.AppThemeStyle
import com.remindr.app.data.CustomThemeConfig
import com.remindr.app.data.toAppTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    currentTheme: AppTheme,
    customThemeConfig: CustomThemeConfig,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onSaveCustomTheme: (CustomThemeConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color.White else Color(0xFF101A1F)
    val sheetText = if (currentTheme.id == AppThemeStyle.CRIMSON_LIGHT.id) Color(0xFF1F1515) else Color(0xFFF4F8F8)

    var activeTab by remember { mutableIntStateOf(if (currentTheme.id == "custom-theme") 1 else 0) }

    var bgHex by remember(customThemeConfig) { mutableLongStateOf(customThemeConfig.backgroundHex) }
    var surfaceHex by remember(customThemeConfig) { mutableLongStateOf(customThemeConfig.surfaceHex) }
    var accentHex by remember(customThemeConfig) { mutableLongStateOf(customThemeConfig.accentHex) }
    var textHex by remember(customThemeConfig) { mutableLongStateOf(customThemeConfig.textHex) }
    var cornerDp by remember(customThemeConfig) { mutableIntStateOf(customThemeConfig.cornerDp) }
    var editingSlot by remember { mutableIntStateOf(0) } // 0=Bg, 1=Surface, 2=Accent, 3=Text

    val previewTheme = remember(bgHex, surfaceHex, accentHex, textHex, cornerDp) {
        CustomThemeConfig(
            enabled = true,
            backgroundHex = bgHex,
            surfaceHex = surfaceHex,
            accentHex = accentHex,
            textHex = textHex,
            cornerDp = cornerDp
        ).toAppTheme()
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
                    text = "Themes & Customizer",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sheetText
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = sheetText)
                }
            }

            // Tab Switcher: Presets vs Customize
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = sheetText.copy(alpha = 0.08f)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Presets (9)", "Customize Theme").forEachIndexed { idx, label ->
                        val selected = activeTab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { activeTab = idx },
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) Color(0xFF2DD4BF) else Color.Transparent
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF022026) else sheetText.copy(alpha = 0.72f),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (activeTab == 0) {
                Text(
                    text = "Compact, zero-lag themes saved automatically.",
                    fontSize = 12.sp,
                    color = sheetText.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                val rows = AppThemeStyle.entries.chunked(3)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { style ->
                            val isSelected = style.id == currentTheme.id
                            ThemeSwatchCard(
                                style = style,
                                isSelected = isSelected,
                                textColor = sheetText,
                                onClick = { onSelectTheme(style) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // Live Mini Preview Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(previewTheme.cardCornerDp.dp),
                    color = previewTheme.background,
                    border = BorderStroke(1.dp, previewTheme.border)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(previewTheme.cardCornerDp.dp),
                            color = previewTheme.surface,
                            border = BorderStroke(1.dp, previewTheme.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Quiz 3 in 2 days.",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = previewTheme.onCard
                                    )
                                    Text(
                                        text = "English • Sat, Dec 5 • 10:00 AM",
                                        fontSize = 11.sp,
                                        color = previewTheme.onCardMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = previewTheme.accent
                                ) {
                                    Text(
                                        text = "Preview",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = previewTheme.onAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Slot Selector: Background, Card, Accent, Text
                val slotColors = listOf(bgHex, surfaceHex, accentHex, textHex)
                val slotLabels = listOf("Background", "Card", "Accent", "Text")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slotLabels.forEachIndexed { idx, label ->
                        val selected = editingSlot == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { editingSlot = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Color(0x242DD4BF) else sheetText.copy(alpha = 0.06f),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) Color(0xFF2DD4BF) else sheetText.copy(alpha = 0.14f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(slotColors[idx]))
                                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = sheetText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Swatches for active slot
                val quickSwatches = listOf(
                    0xFF111512L, 0xFF01232CL, 0xFF0B192CL, 0xFF1E2420L,
                    0xFF2D1E2FL, 0xFF8E9E79L, 0xFFA9BA8EL, 0xFF2DD4BFL,
                    0xFFF59E0BL, 0xFFF43F5EL, 0xFFF2F4F0L, 0xFF1D1811L
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickSwatches.forEach { hex ->
                        val activeHex = slotColors[editingSlot]
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    if (activeHex == hex) 2.5.dp else 1.dp,
                                    if (activeHex == hex) Color(0xFF2DD4BF) else Color.White.copy(alpha = 0.35f),
                                    CircleShape
                                )
                                .clickable {
                                    when (editingSlot) {
                                        0 -> bgHex = hex
                                        1 -> surfaceHex = hex
                                        2 -> accentHex = hex
                                        3 -> textHex = hex
                                    }
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // RGB Sliders for fine-tuning selected slot
                val activeColor = Color(slotColors[editingSlot])
                var rVal = (activeColor.red * 255f).roundToInt()
                var gVal = (activeColor.green * 255f).roundToInt()
                var bVal = (activeColor.blue * 255f).roundToInt()

                fun updateRgb(newR: Int, newG: Int, newB: Int) {
                    val packed = Color(newR, newG, newB).toArgb().toLong() and 0xFFFFFFFFL
                    when (editingSlot) {
                        0 -> bgHex = packed
                        1 -> surfaceHex = packed
                        2 -> accentHex = packed
                        3 -> textHex = packed
                    }
                }

                RgbSliderRow("Red", rVal, Color(0xFFF43F5E), sheetText) { updateRgb(it, gVal, bVal) }
                RgbSliderRow("Green", gVal, Color(0xFF10B981), sheetText) { updateRgb(rVal, it, bVal) }
                RgbSliderRow("Blue", bVal, Color(0xFF38BDF8), sheetText) { updateRgb(rVal, gVal, it) }

                // Corner Radius Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Card Corner Radius", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = sheetText)
                    Text("${cornerDp}dp", fontSize = 12.sp, color = sheetText.copy(alpha = 0.72f))
                }
                Slider(
                    value = cornerDp.toFloat(),
                    onValueChange = { cornerDp = it.roundToInt() },
                    valueRange = 10f..26f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF2DD4BF),
                        activeTrackColor = Color(0xFF2DD4BF)
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val def = CustomThemeConfig()
                            bgHex = def.backgroundHex
                            surfaceHex = def.surfaceHex
                            accentHex = def.accentHex
                            textHex = def.textHex
                            cornerDp = def.cornerDp
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset", color = sheetText, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onSaveCustomTheme(
                                CustomThemeConfig(
                                    enabled = true,
                                    backgroundHex = bgHex,
                                    surfaceHex = surfaceHex,
                                    accentHex = accentHex,
                                    textHex = textHex,
                                    cornerDp = cornerDp
                                )
                            )
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.6f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2DD4BF),
                            contentColor = Color(0xFF022026)
                        )
                    ) {
                        Text("Save Custom Theme", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    trackColor: Color,
    textColor: Color,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label.take(1),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = trackColor,
            modifier = Modifier.padding(end = 2.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = trackColor,
                activeTrackColor = trackColor
            )
        )
        Text(
            text = value.toString(),
            fontSize = 11.sp,
            color = textColor.copy(alpha = 0.72f),
            modifier = Modifier.padding(start = 2.dp)
        )
    }
}

@Composable
private fun ThemeSwatchCard(
    style: AppThemeStyle,
    isSelected: Boolean,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color(0xFF2DD4BF) else textColor.copy(alpha = 0.14f)
    val bgTint = if (isSelected) Color(0x242DD4BF) else textColor.copy(alpha = 0.06f)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgTint,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.background)
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
            ) {
                when (style) {
                    AppThemeStyle.DAISY_MEADOW -> {
                        Box(
                            modifier = Modifier
                                .padding(5.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .align(Alignment.TopStart)
                        )
                        Box(
                            modifier = Modifier
                                .padding(5.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .align(Alignment.BottomEnd)
                        )
                    }
                    AppThemeStyle.TAUPE_AMOLED -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 7.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFFAA997F))
                        )
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp, top = 6.dp)
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD9C5A9))
                                .border(1.5.dp, Color.White, CircleShape)
                                .align(Alignment.TopStart)
                        )
                    }
                    AppThemeStyle.CRIMSON_LIGHT -> {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7A1E1F))
                                .align(Alignment.Center)
                        )
                    }
                    else -> Unit
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = style.displayName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = style.subtitle,
                fontSize = 9.5.sp,
                color = textColor.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
