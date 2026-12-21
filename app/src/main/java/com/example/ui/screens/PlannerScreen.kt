package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.astronomy.AstronomyEngine
import com.example.astronomy.ObjectVisibilityResult
import com.example.astronomy.ObservatoryVisibilityResult
import com.example.astronomy.VisibilityStatus
import com.example.data.AstroObject
import com.example.data.Observatory
import com.example.data.orNotInformed
import com.example.ui.PlannerMode
import com.example.ui.PlannerState
import com.example.ui.components.ElevationAirmassChart
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import java.util.Locale

@Composable
fun PlannerScreen(
    state: PlannerState,
    objects: List<AstroObject>,
    observatories: List<Observatory>,
    onUpdatePlanner: ((PlannerState) -> PlannerState) -> Unit,
    onCalculate: () -> Unit,
    onSelectChartObservatory: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Planejador de Visibilidade",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Cálculo de elevação, massa de ar (airmass) e noite astronômica (Sol < -18°).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Mode selector
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            ) {
                SegmentedButton(
                    selected = state.mode == PlannerMode.BY_OBJECT,
                    onClick = { onUpdatePlanner { it.copy(mode = PlannerMode.BY_OBJECT) } },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("planner_mode_object"),
                ) {
                    Text("Por Objeto", maxLines = 1)
                }
                SegmentedButton(
                    selected = state.mode == PlannerMode.BY_OBSERVATORY,
                    onClick = { onUpdatePlanner { it.copy(mode = PlannerMode.BY_OBSERVATORY) } },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("planner_mode_observatory"),
                ) {
                    Text("Por Observatório", maxLines = 1)
                }
            }
        }

        // Input Card
        item {
            Card(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.mode == PlannerMode.BY_OBJECT) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Digitar RA/Dec manualmente", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = state.useManualCoords,
                                onCheckedChange = { checked ->
                                    onUpdatePlanner { it.copy(useManualCoords = checked) }
                                },
                                modifier = Modifier.testTag("planner_manual_switch"),
                            )
                        }

                        if (!state.useManualCoords) {
                            Text("Objeto do catálogo", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                objects.forEach { obj ->
                                    FilterChip(
                                        selected = state.selectedObjectName == obj.nome,
                                        onClick = {
                                            onUpdatePlanner {
                                                it.copy(
                                                    selectedObjectName = obj.nome,
                                                    manualRa = obj.ra,
                                                    manualDec = obj.dec,
                                                )
                                            }
                                        },
                                        label = { Text(obj.nome) },
                                    )
                                }
                            }
                            objects.find { it.nome == state.selectedObjectName }?.let { sel ->
                                Text(
                                    text = "RA ${sel.ra}  •  Dec ${sel.dec}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanPrimary,
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = state.manualLabel,
                                onValueChange = { v -> onUpdatePlanner { it.copy(manualLabel = v) } },
                                label = { Text("Nome do Alvo") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = state.manualRa,
                                    onValueChange = { v -> onUpdatePlanner { it.copy(manualRa = v) } },
                                    label = { Text("RA (ex: 13h34m24.2s)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("planner_ra_input"),
                                )
                                OutlinedTextField(
                                    value = state.manualDec,
                                    onValueChange = { v -> onUpdatePlanner { it.copy(manualDec = v) } },
                                    label = { Text("Dec (ex: -08d19m35s)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("planner_dec_input"),
                                )
                            }
                        }
                    } else {
                        Text("Selecione o Observatório", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            observatories.forEach { site ->
                                FilterChip(
                                    selected = state.selectedObservatoryId == site.idObservatorio,
                                    onClick = { onUpdatePlanner { it.copy(selectedObservatoryId = site.idObservatorio) } },
                                    label = { Text(site.nome, maxLines = 1) },
                                )
                            }
                        }
                    }

                    // Dates
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = state.startDateText,
                            onValueChange = { v -> onUpdatePlanner { it.copy(startDateText = v) } },
                            label = { Text("Data inicial") },
                            placeholder = { Text("AAAA-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("planner_start_date"),
                        )
                        OutlinedTextField(
                            value = state.endDateText,
                            onValueChange = { v -> onUpdatePlanner { it.copy(endDateText = v) } },
                            label = { Text("Data final") },
                            placeholder = { Text("AAAA-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("planner_end_date"),
                        )
                    }

                    // Min elevation slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Elevação mínima", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${state.minElevationDeg.toInt()}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldVisible,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Slider(
                            value = state.minElevationDeg,
                            onValueChange = { v -> onUpdatePlanner { it.copy(minElevationDeg = v) } },
                            valueRange = 10f..70f,
                            steps = 11,
                        )
                    }

                    state.errorMessage?.let { err ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralWarning)
                            Text(err, style = MaterialTheme.typography.bodySmall, color = CoralWarning)
                        }
                    }

                    Button(
                        onClick = onCalculate,
                        enabled = !state.isCalculating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("planner_calculate_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (state.isCalculating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.size(8.dp))
                            Text("Calculando...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Calcular Visibilidade")
                        }
                    }
                }
            }
        }

        // Results
        if (state.hasCalculated) {
            if (state.mode == PlannerMode.BY_OBJECT) {
                val activeChartResult = state.objectResults.find {
                    it.observatory.idObservatorio == state.selectedChartObservatoryId
                } ?: state.objectResults.firstOrNull()

                if (activeChartResult != null) {
                    item {
                        Card(
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "${state.targetLabelComputed} — ${activeChartResult.observatory.nome}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Melhor noite: ${activeChartResult.bestNight.formatBr()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                ElevationAirmassChart(
                                    samples = activeChartResult.profile,
                                    minElevationDeg = state.minElevationDeg.toDouble(),
                                )
                            }
                        }
                    }
                }

                items(state.objectResults, key = { it.observatory.idObservatorio }) { res ->
                    ObservatoryVisibilityCard(
                        result = res,
                        isSelected = res.observatory.idObservatorio == activeChartResult?.observatory?.idObservatorio,
                        onClick = { onSelectChartObservatory(res.observatory.idObservatorio) },
                    )
                }
            } else {
                items(state.observatoryResults, key = { it.astroObject.idObjeto }) { res ->
                    ObjectVisibilityCard(result = res)
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun ObservatoryVisibilityCard(
    result: ObservatoryVisibilityResult,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val (statusColor, statusIcon) = statusStyle(result.status)
    Card(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                    Text(result.observatory.nome, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Surface(color = statusColor.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(14.dp))
                        Text(result.status.label, style = MaterialTheme.typography.labelMedium, color = statusColor)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricMini("Noites aptas", "${result.suitableNightsCount}/${result.totalNightsChecked}")
                MetricMini("Alt. Máx.", String.format(Locale.ROOT, "%.1f°", result.maxAltitudeDeg))
                MetricMini("Airmass", AstronomyEngine.formatAirmass(result.minAirmass))
                MetricMini("Pico", AstronomyEngine.formatLocalHour(result.peakHourLocal))
            }

            Text(
                text = "Telescópios: ${result.observatory.telescopios.orNotInformed()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (result.sampleSuitableNights.isNotEmpty()) {
                Text(
                    text = "Amostra noites aptas: ${result.sampleSuitableNights.joinToString(", ") { it.formatBr() }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldVisible,
                )
            }
        }
    }
}

@Composable
private fun ObjectVisibilityCard(result: ObjectVisibilityResult) {
    val (statusColor, statusIcon) = statusStyle(result.status)
    Card(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                    Text(result.astroObject.nome, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Surface(color = statusColor.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(14.dp))
                        Text(result.status.label, style = MaterialTheme.typography.labelMedium, color = statusColor)
                    }
                }
            }
            if (result.parseError != null) {
                Text(result.parseError, style = MaterialTheme.typography.bodySmall, color = CoralWarning)
            } else {
                Text(
                    text = "RA ${result.astroObject.ra} • Dec ${result.astroObject.dec}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MetricMini("Noites aptas", "${result.suitableNightsCount}/${result.totalNightsChecked}")
                    MetricMini("Alt. Máx.", String.format(Locale.ROOT, "%.1f°", result.maxAltitudeDeg))
                    MetricMini("Airmass", AstronomyEngine.formatAirmass(result.minAirmass))
                    MetricMini("Janela", String.format(Locale.ROOT, "%.1fh", result.visibleHoursBestNight))
                }
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

private fun statusStyle(status: VisibilityStatus) = when (status) {
    VisibilityStatus.VISIBLE -> EmeraldVisible to Icons.Rounded.CheckCircle
    VisibilityStatus.PARTIAL -> AmberSecondary to Icons.Rounded.WarningAmber
    VisibilityStatus.NOT_VISIBLE -> CoralWarning to Icons.Rounded.VisibilityOff
}
