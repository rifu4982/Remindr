package com.remindr.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remindr.app.data.AppThemeStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    currentTheme: AppThemeStyle,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = if (currentTheme == AppThemeStyle.CRIMSON_LIGHT) Color.White else Color(0xFF101A1F)
    val sheetText = if (currentTheme == AppThemeStyle.CRIMSON_LIGHT) Color(0xFF1F1515) else Color(0xFFF4F8F8)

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
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Background & Card Style",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = sheetText
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = sheetText)
                }
            }

            Text(
                text = "Compact, zero-lag themes saved automatically.",
                fontSize = 12.sp,
                color = sheetText.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 x 3 grid of all 9 exact lightweight themes
            val rows = AppThemeStyle.entries.chunked(3)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { style ->
                        val isSelected = style == currentTheme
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
        }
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
