package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.astronomy.AstronomyEngine
import com.example.astronomy.NightSample
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import com.example.ui.theme.VioletAccent
import java.util.Locale

@Composable
fun HorizontalBarChart(
    items: List<Pair<String, Int>>,
    barColor: Color = CyanPrimary,
    modifier: Modifier = Modifier,
) {
    val maxValue = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { (label, count) ->
            val fraction = count.toFloat() / maxValue.toFloat()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor,
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    drawRoundRect(
                        color = barColor.copy(alpha = 0.14f),
                        size = size,
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                    drawRoundRect(
                        color = barColor,
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                }
            }
        }
    }
}

@Composable
fun DistributionDonutChart(
    items: List<Pair<String, Int>>,
    modifier: Modifier = Modifier,
) {
    val palette = listOf(CyanPrimary, AmberSecondary, EmeraldVisible, VioletAccent)
    val total = items.sumOf { it.second }.coerceAtLeast(1)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(116.dp),
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val strokeWidth = 22.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                var startAngle = -90f
                items.forEachIndexed { idx, (_, value) ->
                    val sweep = (value.toFloat() / total.toFloat()) * 360f
                    drawArc(
                        color = palette[idx % palette.size],
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "sessões",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.take(5).forEachIndexed { idx, (label, value) ->
                val pct = (value * 100.0 / total)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(palette[idx % palette.size])
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = String.format(Locale.ROOT, "%.0f%%", pct),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun VerticalYearChart(
    items: List<Pair<String, Int>>,
    modifier: Modifier = Modifier,
) {
    val maxVal = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val accent = AmberSecondary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        items.takeLast(8).forEach { (year, count) ->
            val ratio = (count.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height((90f * ratio).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(accent, accent.copy(alpha = 0.45f))
                            )
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = year,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ElevationAirmassChart(
    samples: List<NightSample>,
    minElevationDeg: Double,
    modifier: Modifier = Modifier,
) {
    if (samples.isEmpty()) return

    val surfaceLine = MaterialTheme.colorScheme.outline
    val altColor = CyanPrimary
    val airmassColor = AmberSecondary
    val minElevColor = EmeraldVisible
    val nightShadeColor = Color(0xFF060B18)

    val peakSample = samples.filter { it.isAstronomicalNight }.maxByOrNull { it.altitudeDeg }
        ?: samples.maxByOrNull { it.altitudeDeg }

    Column(modifier = modifier.fillMaxWidth()) {
        // Top axis labels + legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendChip(color = altColor, label = "Elevação (°)")
                LegendChip(color = airmassColor, label = "Airmass")
                LegendChip(color = minElevColor, label = "Mín. ${minElevationDeg.toInt()}°")
            }
            Text(
                text = "90°",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E1629))
            ) {
                val w = size.width
                val h = size.height
                val padX = 16.dp.toPx()
                val padTop = 14.dp.toPx()
                val padBottom = 18.dp.toPx()
                val plotW = (w - padX * 2).coerceAtLeast(1f)
                val plotH = (h - padTop - padBottom).coerceAtLeast(1f)
                val n = (samples.size - 1).coerceAtLeast(1)

                fun xFor(idx: Int): Float = padX + (idx.toFloat() / n.toFloat()) * plotW
                fun yForAlt(altDeg: Double): Float {
                    val clamped = altDeg.coerceIn(0.0, 90.0)
                    return padTop + ((90.0 - clamped) / 90.0).toFloat() * plotH
                }
                fun yForAirmass(am: Double): Float {
                    val clamped = am.coerceIn(1.0, 4.0)
                    return padTop + ((clamped - 1.0) / 3.0).toFloat() * plotH
                }

                // Shade astronomical night (Sun <= -18°)
                var nightStart: Int? = null
                samples.forEachIndexed { idx, s ->
                    if (s.isAstronomicalNight && nightStart == null) {
                        nightStart = idx
                    } else if (!s.isAstronomicalNight && nightStart != null) {
                        drawRect(
                            color = nightShadeColor.copy(alpha = 0.72f),
                            topLeft = Offset(xFor(nightStart!!), padTop),
                            size = Size(xFor(idx) - xFor(nightStart!!), plotH),
                        )
                        nightStart = null
                    }
                }
                if (nightStart != null) {
                    drawRect(
                        color = nightShadeColor.copy(alpha = 0.72f),
                        topLeft = Offset(xFor(nightStart!!), padTop),
                        size = Size(xFor(n) - xFor(nightStart!!), plotH),
                    )
                }

                // Horizontal grid lines (0, 30, 60, 90)
                listOf(0.0, 30.0, 60.0, 90.0).forEach { deg ->
                    val y = yForAlt(deg)
                    drawLine(
                        color = surfaceLine.copy(alpha = 0.35f),
                        start = Offset(padX, y),
                        end = Offset(padX + plotW, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // Dashed minimum elevation threshold
                val minY = yForAlt(minElevationDeg)
                drawLine(
                    color = minElevColor.copy(alpha = 0.85f),
                    start = Offset(padX, minY),
                    end = Offset(padX + plotW, minY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                )

                // Airmass curve (dashed amber)
                val amPath = Path()
                var amStarted = false
                samples.forEachIndexed { idx, s ->
                    val am = s.airmass
                    if (am != null && am in 1.0..4.5 && s.altitudeDeg > 10.0) {
                        val px = xFor(idx)
                        val py = yForAirmass(am)
                        if (!amStarted) {
                            amPath.moveTo(px, py)
                            amStarted = true
                        } else {
                            amPath.lineTo(px, py)
                        }
                    } else {
                        amStarted = false
                    }
                }
                drawPath(
                    path = amPath,
                    color = airmassColor.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                    ),
                )

                // Altitude curve (solid cyan + subtle glow area)
                val altPath = Path()
                val fillPath = Path()
                var started = false
                var firstX = padX
                var lastX = padX
                samples.forEachIndexed { idx, s ->
                    if (s.altitudeDeg >= 0.0) {
                        val px = xFor(idx)
                        val py = yForAlt(s.altitudeDeg)
                        if (!started) {
                            altPath.moveTo(px, py)
                            fillPath.moveTo(px, padTop + plotH)
                            fillPath.lineTo(px, py)
                            firstX = px
                            started = true
                        } else {
                            altPath.lineTo(px, py)
                            fillPath.lineTo(px, py)
                        }
                        lastX = px
                    } else if (started) {
                        fillPath.lineTo(lastX, padTop + plotH)
                        fillPath.close()
                        started = false
                    }
                }
                if (started) {
                    fillPath.lineTo(lastX, padTop + plotH)
                    fillPath.close()
                }
                if (lastX > firstX) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(altColor.copy(alpha = 0.25f), Color.Transparent),
                            startY = padTop,
                            endY = padTop + plotH,
                        ),
                    )
                }
                drawPath(
                    path = altPath,
                    color = altColor,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
                )

                // Peak marker during night
                peakSample?.let { peak ->
                    val peakIdx = samples.indexOf(peak).coerceAtLeast(0)
                    if (peak.altitudeDeg > 0.0) {
                        val px = xFor(peakIdx)
                        val py = yForAlt(peak.altitudeDeg)
                        drawCircle(color = altColor.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = Offset(px, py))
                        drawCircle(color = altColor, radius = 4.5.dp.toPx(), center = Offset(px, py))
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        // Bottom time axis labels
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val tickIndices = listOf(0, samples.size / 4, samples.size / 2, (samples.size * 3) / 4, samples.lastIndex)
            tickIndices.forEach { idx ->
                val s = samples.getOrNull(idx.coerceIn(0, samples.lastIndex))
                Text(
                    text = s?.let { AstronomyEngine.formatLocalHour(it.hourLocal) } ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Área escura: noite astronômica (Sol < -18°) • Horário solar local",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        peakSample?.let { peak ->
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Pico noturno: ${String.format(Locale.ROOT, "%.1f°", peak.altitudeDeg)} às ${AstronomyEngine.formatLocalHour(peak.hourLocal)} (airmass ${AstronomyEngine.formatAirmass(peak.airmass)})",
                style = MaterialTheme.typography.labelSmall,
                color = CyanPrimary,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
