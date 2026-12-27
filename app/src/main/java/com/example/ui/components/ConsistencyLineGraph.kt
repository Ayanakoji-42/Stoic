package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.model.ConsistencyPoint

@Composable
fun ConsistencyLineGraph(
    points: List<ConsistencyPoint>,
    rangeLabel: String,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillTop = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    val fillBottom = MaterialTheme.colorScheme.primary.copy(alpha = 0.01f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val dotCenter = MaterialTheme.colorScheme.surfaceContainerLow

    val totalCount = points.sumOf { it.count }
    val summaryDescription = "$rangeLabel consistency line graph showing $totalCount recorded entries."

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = summaryDescription }
    ) {
        if (points.isEmpty()) {
            Text(
                text = "No activity recorded yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 32.dp)
            )
            return@Column
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            val topPad = 16.dp.toPx()
            val bottomPad = 14.dp.toPx()
            val horizPad = 10.dp.toPx()
            val chartWidth = (size.width - horizPad * 2f).coerceAtLeast(1f)
            val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val baselineY = topPad + chartHeight

            // Hairline horizontal reference guides
            val levels = listOf(0f, 0.5f, 1f)
            levels.forEach { level ->
                val y = topPad + chartHeight * (1f - level)
                drawLine(
                    color = gridColor,
                    start = Offset(horizPad, y),
                    end = Offset(horizPad + chartWidth, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size == 1) {
                    horizPad + chartWidth / 2f
                } else {
                    horizPad + (idx.toFloat() / (points.size - 1).toFloat()) * chartWidth
                }
                val normalized = (pt.value / maxVal).coerceIn(0f, 1f)
                val y = topPad + chartHeight * (1f - normalized)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val smoothPath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val ctrlX = (p0.x + p1.x) / 2f
                        cubicTo(
                            ctrlX, p0.y,
                            ctrlX, p1.y,
                            p1.x, p1.y
                        )
                    }
                }

                val fillPath = Path().apply {
                    addPath(smoothPath)
                    lineTo(coords.last().x, baselineY)
                    lineTo(coords.first().x, baselineY)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillTop, fillBottom),
                        startY = topPad,
                        endY = baselineY
                    )
                )

                drawPath(
                    path = smoothPath,
                    color = lineColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            coords.forEachIndexed { idx, point ->
                val isActive = points[idx].count > 0
                if (isActive || points.size <= 12) {
                    drawCircle(
                        color = if (isActive) lineColor else gridColor,
                        radius = if (isActive) 4.5.dp.toPx() else 2.5.dp.toPx(),
                        center = point
                    )
                    if (isActive) {
                        drawCircle(
                            color = dotCenter,
                            radius = 2.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val labelStride = when {
            points.size <= 8 -> 1
            points.size <= 12 -> 2
            else -> (points.size / 6).coerceAtLeast(1)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEachIndexed { index, point ->
                if (index % labelStride == 0 || index == points.lastIndex) {
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Unspecified.let { MaterialTheme.colorScheme.onSurfaceVariant }
                    )
                }
            }
        }
    }
}
