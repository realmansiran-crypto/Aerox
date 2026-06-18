package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * A beautiful vector-drawn real-time network activity speed curve graph component.
 * Avoids default grey grids and shows high-performance, smooth curved gradients for upload/download feeds.
 */
@Composable
fun SpeedGraphMetric(
    downloadMs: Float,
    uploadMs: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NavyCard)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DYNAMIC NETWORK METRICS", color = SlateText, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Curved Flow Metrics", color = WhitePure, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Row {
                    MetricBadge(label = "DL: ${downloadMs} MB/s", dotColor = CyberCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    MetricBadge(label = "UL: ${uploadMs} MB/s", dotColor = ActiveRose)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Graph drawing Canvas
            Canvas(modifier = Modifier.fillMaxWidth().weight(1f)) {
                val width = size.width
                val height = size.height

                // Simple grid indicators
                val gridAlpha = 0.08f
                drawLine(color = WhitePure.copy(alpha = gridAlpha), start = Offset(0f, height * 0.33f), end = Offset(width, height * 0.33f), strokeWidth = 1.dp.toPx())
                drawLine(color = WhitePure.copy(alpha = gridAlpha), start = Offset(0f, height * 0.66f), end = Offset(width, height * 0.66f), strokeWidth = 1.dp.toPx())

                // Simulated dynamic curves logic based on metric values
                val dpPoints = listOf(
                    Offset(width * 0.0f, height * 0.9f),
                    Offset(width * 0.15f, height * (0.8f - (downloadMs * 0.003f).coerceAtMost(0.4f))),
                    Offset(width * 0.3f, height * (0.4f - (downloadMs * 0.002f).coerceAtMost(0.3f))),
                    Offset(width * 0.45f, height * (0.6f - (downloadMs * 0.004f).coerceAtMost(0.5f))),
                    Offset(width * 0.6f, height * (0.3f - (downloadMs * 0.005f).coerceAtMost(0.2f))),
                    Offset(width * 0.75f, height * (0.7f - (downloadMs * 0.003f).coerceAtMost(0.4f))),
                    Offset(width * 0.9f, height * (0.2f - (downloadMs * 0.006f).coerceAtMost(0.1f))),
                    Offset(width * 1.0f, height * (0.8f - (downloadMs * 0.002f).coerceAtMost(0.2f)))
                )

                val upPoints = listOf(
                    Offset(width * 0.0f, height * 0.95f),
                    Offset(width * 0.2f, height * (0.85f - (uploadMs * 0.008f).coerceAtMost(0.4f))),
                    Offset(width * 0.4f, height * (0.55f - (uploadMs * 0.012f).coerceAtMost(0.3f))),
                    Offset(width * 0.6f, height * (0.75f - (uploadMs * 0.010f).coerceAtMost(0.5f))),
                    Offset(width * 0.8f, height * (0.45f - (uploadMs * 0.015f).coerceAtMost(0.2f))),
                    Offset(width * 1.0f, height * (0.9f - (uploadMs * 0.006f).coerceAtMost(0.1f)))
                )

                // Render Download curves path
                val dlPath = Path().apply {
                    moveTo(dpPoints[0].x, dpPoints[0].y)
                    for (i in 1 until dpPoints.size) {
                        val prev = dpPoints[i - 1]
                        val next = dpPoints[i]
                        cubicTo(
                            (prev.x + next.x) / 2, prev.y,
                            (prev.x + next.x) / 2, next.y,
                            next.x, next.y
                        )
                    }
                }

                // Render Upload curves path
                val ulPath = Path().apply {
                    moveTo(upPoints[0].x, upPoints[0].y)
                    for (i in 1 until upPoints.size) {
                        val prev = upPoints[i - 1]
                        val next = upPoints[i]
                        cubicTo(
                            (prev.x + next.x) / 2, prev.y,
                            (prev.x + next.x) / 2, next.y,
                            next.x, next.y
                        )
                    }
                }

                // Draw filled gradient under the download line
                val dlFillPath = Path().apply {
                    addPath(dlPath)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = dlFillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.22f), Color.Transparent),
                        startY = 0f,
                        endY = height
                    )
                )

                // Stroke actual lines
                drawPath(
                    path = dlPath,
                    color = CyberCyan,
                    style = Stroke(width = 2.dp.toPx())
                )

                drawPath(
                    path = ulPath,
                    color = ActiveRose,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun MetricBadge(label: String, dotColor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(NavyLight)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, color = WhitePure, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
