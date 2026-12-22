package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AlcdefSearchResult
import com.example.data.AstroObject
import com.example.data.DamitSearchResult
import com.example.ui.ResearchState
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible

@Composable
fun ModelsAndCurvesScreen(
    state: ResearchState,
    objects: List<AstroObject>,
    onQueryChange: (String) -> Unit,
    onSearchDamit: () -> Unit,
    onSearchAlcdef: () -> Unit,
    onExportAlcdefExcel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = DAMIT, 1 = ALCDEF

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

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
                    text = "Modelos & Curvas de Luz",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Pesquise modelos 3D no DAMIT (damit.cuni.cz) e curvas fotométricas no ALCDEF.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Sub-tab selector
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            ) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("models_tab_damit"),
                ) {
                    Text("DAMIT (Forma)", maxLines = 1)
                }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("models_tab_alcdef"),
                ) {
                    Text("ALCDEF (Curvas)", maxLines = 1)
                }
            }
        }

        // Shared search card
        item {
            Card(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (objects.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            objects.take(8).forEach { obj ->
                                FilterChip(
                                    selected = state.targetQuery.equals(obj.nome, ignoreCase = true),
                                    onClick = { onQueryChange(obj.nome) },
                                    label = { Text(obj.nome) },
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = state.targetQuery,
                            onValueChange = onQueryChange,
                            placeholder = { Text("Ex: 3548 Eurybates") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("research_target_input"),
                        )
                        Button(
                            onClick = { if (subTab == 0) onSearchDamit() else onSearchAlcdef() },
                            enabled = if (subTab == 0) !state.isLoadingDamit else !state.isLoadingAlcdef,
                            modifier = Modifier.height(52.dp).testTag("research_search_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            val loading = if (subTab == 0) state.isLoadingDamit else state.isLoadingAlcdef
                            if (loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = "Pesquisar")
                            }
                        }
                    }
                }
            }
        }

        if (subTab == 0) {
            state.damitError?.let { err ->
                item { ErrorCard(err) }
            }
            state.damitResult?.let { result ->
                item {
                    DamitResultCard(result = result, onOpenUrl = openUrl)
                }
            }
        } else {
            state.alcdefError?.let { err ->
                item { ErrorCard(err) }
            }
            state.alcdefResult?.let { result ->
                item {
                    AlcdefResultSection(
                        result = result,
                        onOpenUrl = openUrl,
                        onExportExcel = onExportAlcdefExcel,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun DamitResultCard(
    result: DamitSearchResult,
    onOpenUrl: (String) -> Unit,
) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(22.dp))
                    Text(result.matchedName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                val badgeColor = if (result.hasShapeModel) EmeraldVisible else AmberSecondary
                Surface(color = badgeColor.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = if (result.hasShapeModel) "${result.modelCount} modelo(s)" else "Não encontrado",
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(result.sourceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (result.models.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                result.models.forEach { m ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(m.label, style = MaterialTheme.typography.titleSmall, color = CyanPrimary, modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = { onOpenUrl(m.url) },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text("Abrir")
                                }
                            }
                            if (m.poleLambdaDeg != null || m.periodHours != null) {
                                Text(
                                    text = "λ: ${m.poleLambdaDeg ?: "—"}°  •  β: ${m.poleBetaDeg ?: "—"}°  •  P: ${m.periodHours ?: "—"} h",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { onOpenUrl(result.portalUrl) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_damit_portal_button"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Abrir página no DAMIT (damit.cuni.cz)")
            }
        }
    }
}

@Composable
private fun AlcdefResultSection(
    result: AlcdefSearchResult,
    onOpenUrl: (String) -> Unit,
    onExportExcel: () -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(18.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(22.dp))
                        Text("ALCDEF Lightcurves — ${result.query}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Text(result.sourceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatMini("Arquivos", "${result.totalCount}")
                    StatMini("Anos", if (result.yearsSummary.isEmpty()) "—" else result.yearsSummary.keys.joinToString(", "))
                    StatMini("Filtros", if (result.filtersSummary.isEmpty()) "—" else result.filtersSummary.keys.joinToString(", "))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onOpenUrl(result.portalUrl) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("open_alcdef_portal_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Abrir ALCDEF", maxLines = 1)
                    }
                    if (result.rows.isNotEmpty()) {
                        Button(
                            onClick = onExportExcel,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("export_alcdef_excel_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Excel (.xlsx)", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Lightcurve table matching Mid-Date | Filter | Band | Phase | PABL | PABB | Contact
        if (result.rows.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                            .padding(vertical = 8.dp, horizontal = 8.dp),
                    ) {
                        TableCell("Mid-Date", 156.dp, bold = true)
                        TableCell("Filter", 64.dp, bold = true)
                        TableCell("Band", 64.dp, bold = true)
                        TableCell("Phase", 70.dp, bold = true)
                        TableCell("PABL", 74.dp, bold = true)
                        TableCell("PABB", 70.dp, bold = true)
                        TableCell("Contact", 130.dp, bold = true)
                    }
                    result.rows.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .background(
                                    if (idx % 2 == 0) MaterialTheme.colorScheme.surfaceVariant
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                )
                                .padding(vertical = 7.dp, horizontal = 8.dp),
                        ) {
                            TableCell(row.midDate, 156.dp)
                            TableCell(row.filter, 64.dp)
                            TableCell(row.band, 64.dp)
                            TableCell(row.phase, 70.dp)
                            TableCell(row.pabl, 74.dp)
                            TableCell(row.pabb, 70.dp)
                            TableCell(row.contact, 130.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(text: String, width: androidx.compose.ui.unit.Dp, bold: Boolean = false) {
    Box(modifier = Modifier.width(width).padding(end = 6.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) CyanPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralWarning)
            Text(message, style = MaterialTheme.typography.bodySmall, color = CoralWarning)
        }
    }
}
