package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.ConditionStatus
import com.example.data.HazardStatus
import com.example.data.HealthStatus
import com.example.data.NotificationSeverity
import com.example.data.RiskLevel
import com.example.ui.theme.RiskCritical
import com.example.ui.theme.RiskCriticalBg
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskLowBg
import com.example.ui.theme.RiskMedium
import com.example.ui.theme.RiskMediumBg

fun riskColor(level: RiskLevel): Color = when (level) {
    RiskLevel.RENDAH -> RiskLow
    RiskLevel.SEDANG -> RiskMedium
    RiskLevel.TINGGI -> RiskHigh
    RiskLevel.KRITIS -> RiskCritical
}

fun riskBgColor(level: RiskLevel): Color = when (level) {
    RiskLevel.RENDAH -> RiskLowBg
    RiskLevel.SEDANG -> RiskMediumBg
    RiskLevel.TINGGI -> RiskHighBg
    RiskLevel.KRITIS -> RiskCriticalBg
}

fun healthColor(status: HealthStatus): Color = when (status) {
    HealthStatus.FIT_BEKERJA -> RiskLow
    HealthStatus.PERLU_PERHATIAN -> RiskMedium
    HealthStatus.TIDAK_FIT -> RiskHigh
    HealthStatus.INSIDEN_MEDIS -> RiskCritical
}

fun healthBgColor(status: HealthStatus): Color = when (status) {
    HealthStatus.FIT_BEKERJA -> RiskLowBg
    HealthStatus.PERLU_PERHATIAN -> RiskMediumBg
    HealthStatus.TIDAK_FIT -> RiskHighBg
    HealthStatus.INSIDEN_MEDIS -> RiskCriticalBg
}

fun severityColor(severity: NotificationSeverity): Color = when (severity) {
    NotificationSeverity.INFO -> RiskLow
    NotificationSeverity.PERINGATAN -> RiskMedium
    NotificationSeverity.KRITIS -> RiskCritical
}

fun severityBgColor(severity: NotificationSeverity): Color = when (severity) {
    NotificationSeverity.INFO -> RiskLowBg
    NotificationSeverity.PERINGATAN -> RiskMediumBg
    NotificationSeverity.KRITIS -> RiskCriticalBg
}

@Composable
fun RiskBadge(
    level: RiskLevel,
    score: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = riskBgColor(level)
    ) {
        Text(
            text = "${level.label.uppercase()} • $score",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = riskColor(level),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusPill(
    status: HazardStatus,
    modifier: Modifier = Modifier
) {
    val bg = when (status) {
        HazardStatus.TERBUKA -> RiskHighBg
        HazardStatus.DALAM_PENANGANAN -> RiskMediumBg
        HazardStatus.SELESAI -> RiskLowBg
    }
    val fg = when (status) {
        HazardStatus.TERBUKA -> RiskHigh
        HazardStatus.DALAM_PENANGANAN -> RiskMedium
        HazardStatus.SELESAI -> RiskLow
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ConditionStatusPill(
    status: ConditionStatus,
    modifier: Modifier = Modifier
) {
    val bg = when (status) {
        ConditionStatus.TERCATAT -> RiskMediumBg
        ConditionStatus.DITINDAKLANJUTI -> MaterialTheme.colorScheme.tertiaryContainer
        ConditionStatus.SELESAI -> RiskLowBg
    }
    val fg = when (status) {
        ConditionStatus.TERCATAT -> RiskMedium
        ConditionStatus.DITINDAKLANJUTI -> MaterialTheme.colorScheme.onTertiaryContainer
        ConditionStatus.SELESAI -> RiskLow
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun HealthBadge(
    health: HealthStatus,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = healthBgColor(health)
    ) {
        Text(
            text = health.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = healthColor(health),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun K3EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ReadinessGauge(
    score: Int,
    size: Dp = 84.dp,
    trackColor: Color = Color.White.copy(alpha = 0.22f)
) {
    val sweep = (score.coerceIn(0, 100) / 100f) * 280f
    val arcColor = when {
        score >= 80 -> Color(0xFF4ADE80)
        score >= 60 -> Color(0xFFFBBF24)
        else -> Color(0xFFF87171)
    }
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 130f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = 130f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "SKOR",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun RiskMatrixHeatmap(
    counts: Map<Pair<Int, Int>, Int>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (likelihood in 5 downTo 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "L$likelihood",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(24.dp)
                )
                for (severity in 1..5) {
                    val score = likelihood * severity
                    val level = RiskLevel.fromScore(likelihood, severity)
                    val count = counts[likelihood to severity] ?: 0
                    val cellColor = riskBgColor(level)
                    val textColor = riskColor(level)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.25f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(cellColor)
                            .then(
                                if (count > 0) {
                                    Modifier.border(
                                        width = 1.5.dp,
                                        color = textColor,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (count > 0) "$count" else "$score",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (count > 0) textColor else textColor.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(24.dp))
            for (severity in 1..5) {
                Text(
                    text = "S$severity",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

data class DonutSegment(
    val label: String,
    val count: Int,
    val color: Color
)

@Composable
fun HealthDonutChart(
    segments: List<DonutSegment>,
    modifier: Modifier = Modifier
) {
    val total = segments.sumOf { it.count }
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 16.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                if (total <= 0) {
                    drawArc(
                        color = emptyColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                } else {
                    var startAngle = -90f
                    segments.filter { it.count > 0 }.forEach { seg ->
                        val sweep = (seg.count.toFloat() / total.toFloat()) * 360f
                        drawArc(
                            color = seg.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "LAPORAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(18.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            segments.forEach { seg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(seg.color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = seg.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${seg.count}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
