package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnalyticsSummary
import com.example.data.HazardCategory
import com.example.data.K3Defaults
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.DonutSegment
import com.example.ui.components.HealthDonutChart
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.RiskMatrixHeatmap
import com.example.ui.theme.RiskCritical
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskMedium
import java.util.Locale

@Composable
fun DashboardScreen(
    analytics: AnalyticsSummary,
    profileState: UiState<UserProfile?>,
    isAdmin: Boolean,
    hazardsLoading: Boolean,
    conditionsLoading: Boolean,
    unreadAlerts: Int,
    onQuickAddHazard: () -> Unit,
    onQuickAddCondition: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenEmergency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: "Tim K3 QM-GP"

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Industrial Steel Slab Hero Readiness Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0E2238),
                                    Color(0xFF163252),
                                    Color(0xFF0E4A62)
                                )
                            )
                        )
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = if (isAdmin) {
                                            "${K3Defaults.COMPANY} • ${K3Defaults.DIVISION} • PANTAU ADMIN"
                                        } else {
                                            "${K3Defaults.COMPANY} • ${K3Defaults.DIVISION} • SLAB BAJA"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Halo, $displayName",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${K3Defaults.DEPARTMENT} • Kawasan IMIP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                val statusText = when {
                                    analytics.readinessScore >= 80 -> "Status K3: Terkendali & Aman"
                                    analytics.readinessScore >= 60 -> "Status K3: Perlu Pengawasan"
                                    else -> "Status K3: Prioritas Mitigasi"
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            ReadinessGauge(score = analytics.readinessScore)
                        }
                        // Industrial K3 safety chevron accent strip
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        ) {
                            val stripeWidth = 22.dp.toPx()
                            var x = -stripeWidth
                            var toggle = true
                            while (x < size.width + stripeWidth) {
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(x, size.height)
                                    lineTo(x + stripeWidth * 0.55f, 0f)
                                    lineTo(x + stripeWidth * 1.55f, 0f)
                                    lineTo(x + stripeWidth, size.height)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    color = if (toggle) Color(0xFFF59E0B) else Color(0xFF0A1624)
                                )
                                x += stripeWidth
                                toggle = !toggle
                            }
                        }
                    }
                }
            }

            // 2. Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onQuickAddHazard,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quick_add_hazard_btn"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lapor Bahaya",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onQuickAddCondition,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quick_add_condition_btn"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cek Kondisi",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }

            // Emergency + Docs Quick Banner Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onOpenEmergency,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = com.example.ui.theme.RiskCriticalBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAlert,
                                contentDescription = null,
                                tint = RiskCritical,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Darurat IMIP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RiskCritical
                                )
                                Text(
                                    text = "Hotline 24 Jam",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RiskCritical.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = onOpenDocuments,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Dokumen K3",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "SOP, JSA & APD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Unread alert banner if any
            if (unreadAlerts > 0) {
                item {
                    Surface(
                        onClick = onOpenAlerts,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_unread_alert_banner"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAlert,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "$unreadAlerts notifikasi K3 real-time belum dibaca",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Lihat",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (hazardsLoading || conditionsLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }

            // 3. 2x2 KPI Metrics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMetricCard(
                            icon = Icons.Rounded.WarningAmber,
                            accent = RiskHigh,
                            label = "Temuan Bahaya",
                            value = "${analytics.totalHazards}",
                            footnote = "${analytics.openHazards} terbuka • ${analytics.resolvedHazards} selesai",
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            icon = Icons.Rounded.Shield,
                            accent = RiskCritical,
                            label = "Risiko Tinggi/Kritis",
                            value = "${analytics.criticalHighHazards}",
                            footnote = "Aktif perlu mitigasi",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiMetricCard(
                            icon = Icons.Rounded.CheckCircle,
                            accent = RiskLow,
                            label = "Kepatuhan APD",
                            value = "${analytics.apdCompliancePercent}%",
                            footnote = "${analytics.totalConditions} laporan kondisi",
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            icon = Icons.Rounded.HealthAndSafety,
                            accent = MaterialTheme.colorScheme.tertiary,
                            label = "Rata-rata Kelelahan",
                            value = if (analytics.totalConditions == 0) "-" else String.format(Locale.US, "%.1f/5", analytics.averageFatigue),
                            footnote = "${analytics.fitCount} karyawan fit",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. 5x5 Risk Matrix Heatmap
            item {
                AnalyticsSectionCard(
                    title = "Matriks Risiko 5×5 (L × S)",
                    subtitle = "Distribusi temuan bahaya aktif & selesai berdasarkan kemungkinan (L) dan keparahan (S)."
                ) {
                    RiskMatrixHeatmap(counts = analytics.riskMatrixCounts)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MatrixLegendDot("Rendah (1-4)", RiskLow)
                        MatrixLegendDot("Sedang (5-9)", RiskMedium)
                        MatrixLegendDot("Tinggi (10-15)", RiskHigh)
                        MatrixLegendDot("Kritis (16-25)", RiskCritical)
                    }
                }
            }

            // 5. Employee Condition Donut Chart
            item {
                AnalyticsSectionCard(
                    title = "Kesehatan & Kesiapan Karyawan",
                    subtitle = "Ringkasan laporan kondisi harian lintas shift divisi QM-GP."
                ) {
                    HealthDonutChart(
                        segments = listOf(
                            DonutSegment("Fit Bekerja", analytics.fitCount, RiskLow),
                            DonutSegment("Perlu Perhatian", analytics.attentionCount, RiskMedium),
                            DonutSegment("Tidak Fit", analytics.unfitCount, RiskHigh),
                            DonutSegment("Insiden Medis", analytics.incidentCount, RiskCritical)
                        )
                    )
                }
            }

            // 6. Category Breakdown Bars
            item {
                AnalyticsSectionCard(
                    title = "Kategori Sumber Bahaya",
                    subtitle = "Klasifikasi faktor bahaya di area kerja Quality Management."
                ) {
                    val maxCount = (analytics.hazardByCategory.values.maxOrNull() ?: 1).coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HazardCategory.entries.forEach { category ->
                            val count = analytics.hazardByCategory[category] ?: 0
                            val fraction = count.toFloat() / maxCount.toFloat()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(106.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction.coerceAtLeast(0.06f))
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 7. Hotspot Locations
            item {
                AnalyticsSectionCard(
                    title = "Lokasi Temuan Terbanyak",
                    subtitle = "Prioritas inspeksi K3 berdasarkan jumlah laporan per zona."
                ) {
                    if (analytics.hazardByLocation.isEmpty()) {
                        Text(
                            text = "Belum ada data lokasi temuan bahaya. Kirim laporan pertama untuk memantau peta risiko zona.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            analytics.hazardByLocation.take(5).forEachIndexed { idx, (loc, count) ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = if (idx == 0) RiskHigh else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = loc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "$count",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun KpiMetricCard(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    footnote: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = footnote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnalyticsSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun MatrixLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
