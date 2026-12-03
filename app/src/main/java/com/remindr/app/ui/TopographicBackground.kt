package com.remindr.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.remindr.app.data.AppThemeStyle
import kotlin.random.Random

/**
 * Lightweight, zero-lag procedural background engine.
 * All Path curves and deterministic grain points are memoized via remember + drawWithCache
 * so LazyColumn scrolling remains 60-120fps on low-RAM Android devices with zero PNG/JPEG assets.
 */
@Composable
fun TopographicBackground(
    theme: AppThemeStyle,
    modifier: Modifier = Modifier
) {
    // Precompute deterministic normalized grain dots once
    val grainSeeds = remember {
        val rng = Random(4207)
        FloatArray(1600) { rng.nextFloat() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .drawWithCache {
                val w = size.width
                val h = size.height

                // Cache topographic wave paths only when canvas dimensions change
                val topoPaths: List<Path> = if (theme.topoAlpha > 0f) {
                    val spacing = 140f
                    val rows = (h / spacing).toInt() + 2
                    List(rows) { row ->
                        val baseY = row * spacing + 40f
                        Path().apply {
                            moveTo(0f, baseY)
                            val segW = w / 3f
                            var x = 0f
                            var dir = if (row % 2 == 0) -1f else 1f
                            while (x < w + segW) {
                                quadraticTo(
                                    x + segW * 0.5f,
                                    baseY + dir * 42f,
                                    x + segW,
                                    baseY
                                )
                                x += segW
                                dir = -dir
                            }
                        }
                    }
                } else {
                    emptyList()
                }

                // Cache grain coordinates in screen pixels
                val grainOffsets: List<Offset> = if (theme.grainAlpha > 0f) {
                    val count = grainSeeds.size / 2
                    List(count) { i ->
                        Offset(grainSeeds[i * 2] * w, grainSeeds[i * 2 + 1] * h)
                    }
                } else {
                    emptyList()
                }

                val topoColor = (if (theme.isLight) Color(0xFF7A1E1F) else Color.White)
                    .copy(alpha = theme.topoAlpha)
                val grainLight = Color.White.copy(alpha = theme.grainAlpha * 0.45f)
                val grainDark = Color.Black.copy(alpha = theme.grainAlpha * 0.35f)
                val strokeStyle = Stroke(width = 1.6f, cap = StrokeCap.Round)

                onDrawBehind {
                    // 1. Cached topographic contours
                    for (path in topoPaths) {
                        drawPath(path = path, color = topoColor, style = strokeStyle)
                    }

                    // 2. Cached lightweight grain noise
                    if (grainOffsets.isNotEmpty()) {
                        for (i in grainOffsets.indices) {
                            drawCircle(
                                color = if (i % 2 == 0) grainLight else grainDark,
                                radius = if (i % 3 == 0) 1.6f else 1.1f,
                                center = grainOffsets[i]
                            )
                        }
                    }

                    // 3. Minimal vector white daisies (3 top-left & 3 bottom-right) for Daisy Meadow
                    if (theme.showDaisies) {
                        val density = this.density
                        val r = 10.5f * density
                        val leftX = 16f * density
                        val startTopY = 58f * density
                        val gap = 28f * density
                        for (i in 0 until 3) {
                            drawVectorDaisy(Offset(leftX, startTopY + i * gap), r)
                        }

                        val rightX = w - 24f * density
                        val startBottomY = h - 180f * density
                        for (i in 0 until 3) {
                            drawVectorDaisy(Offset(rightX, startBottomY + i * gap), r)
                        }
                    }
                }
            }
    )
}

private fun DrawScope.drawVectorDaisy(center: Offset, radius: Float) {
    val petalColor = Color.White.copy(alpha = 0.90f)
    val petalWidth = radius * 0.42f
    val petalHeight = radius * 0.88f

    for (angle in 0 until 360 step 45) {
        rotate(degrees = angle.toFloat(), pivot = center) {
            drawOval(
                color = petalColor,
                topLeft = Offset(
                    x = center.x - petalWidth / 2f,
                    y = center.y - radius
                ),
                size = Size(petalWidth, petalHeight)
            )
        }
    }
    drawCircle(
        color = Color(0xFFF5B041),
        radius = radius * 0.32f,
        center = center
    )
}
