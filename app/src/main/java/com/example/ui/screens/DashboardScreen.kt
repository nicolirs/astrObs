package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.DashboardStats
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.components.DistributionDonutChart
import com.example.ui.components.HorizontalBarChart
import com.example.ui.components.VerticalYearChart
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.VioletAccent
import java.util.Locale

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    onGoToPlanner: () -> Unit,
    onGoToRegister: () -> Unit,
    onGoToOrion: () -> Unit,
    onImportCsvClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_observatory_hero_1797810607628),
                    contentDescription = "Cúpula de observatório sob o céu estrelado",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianNight.copy(alpha = 0.92f),
                                    ObsidianNight.copy(alpha = 0.55f),
                                    Color.Transparent,
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.groupFullTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                    )
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // KPI Grid (2x2)
        item {
            Column(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        title = "Observações",
                        value = "${stats.totalObservations}",
                        subtitle = "sessões registradas",
                        icon = Icons.Rounded.NightsStay,
                        accent = CyanPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        title = "Objetos",
                        value = "${stats.totalCatalogObjects}",
                        subtitle = "${stats.uniqueObjects} únicos",
                        icon = Icons.Rounded.Public,
                        accent = AmberSecondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        title = "Observatórios",
                        value = "${stats.totalObservatories}",
                        subtitle = "OPD, Goytacazes, OASI+",
                        icon = Icons.Rounded.LocationOn,
                        accent = EmeraldVisible,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        title = "Tempo Total",
                        value = String.format(Locale.ROOT, "%.1f h", stats.totalHours),
                        subtitle = String.format(Locale.ROOT, "%.0f s exposição", stats.totalExposureSeconds),
                        icon = Icons.Rounded.Schedule,
                        accent = VioletAccent,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onGoToPlanner,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dashboard_plan_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Planejar Noite", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onGoToRegister,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dashboard_register_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Nova Sessão", maxLines = 1)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onGoToOrion,
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dashboard_orion_ack_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("${strings.ackTitle}", maxLines = 1)
            }
        }

        // Charts or Empty State Guidance
        if (stats.totalObservations == 0) {
            item {
                Card(
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = "Importar observações",
                            tint = CyanPrimary,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "Nenhuma sessão importada ainda",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Os 3 asteroides e 3 observatórios reais já estão carregados. Importe o CSV da aba observacoes (colunas U–W são ignoradas automaticamente) ou registre sessões na aba Cadastros.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onImportCsvClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_import_csv_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Importar CSV de Observações")
                        }
                    }
                }
            }
        } else {
            item {
                SectionCard(
                    title = "Top Objetos Mais Observados",
                    icon = Icons.Rounded.Public,
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                ) {
                    HorizontalBarChart(items = stats.topObjects, barColor = CyanPrimary)
                }
            }
            item {
                SectionCard(
                    title = "Distribuição por Observatório",
                    icon = Icons.Rounded.LocationOn,
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                ) {
                    DistributionDonutChart(items = stats.byObservatory)
                }
            }
            if (stats.byYear.isNotEmpty()) {
                item {
                    SectionCard(
                        title = "Sessões por Ano",
                        icon = Icons.Rounded.CalendarMonth,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    ) {
                        VerticalYearChart(items = stats.byYear)
                    }
                }
            }
        }

        item {
            AppAttributionFooter(attributionText = strings.attributions.dashboard)
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}
