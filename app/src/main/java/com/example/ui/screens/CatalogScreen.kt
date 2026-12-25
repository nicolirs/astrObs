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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AstroObject
import com.example.data.Observation
import com.example.data.Observatory
import com.example.data.orNotInformed
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    objects: List<AstroObject>,
    observatories: List<Observatory>,
    observations: List<Observation>,
    onPlanObject: (AstroObject) -> Unit,
    onDeleteObservation: (Observation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Objetos, 1 = Observações, 2 = Observatórios
    var searchQuery by remember { mutableStateOf("") }
    var filterObsSite by remember { mutableStateOf<String?>(null) }
    var filterYear by remember { mutableStateOf<String?>(null) }
    var filterTelescope by remember { mutableStateOf<String?>(null) }
    var inspectedObject by remember { mutableStateOf<AstroObject?>(null) }

    val availableSites by remember(observations) {
        derivedStateOf {
            observations.map { it.observatorio.orNotInformed() }.distinct().sorted()
        }
    }
    val availableYears by remember(observations) {
        derivedStateOf {
            observations.mapNotNull { it.ano?.toString() }.distinct().sortedDescending()
        }
    }
    val availableTelescopes by remember(observations) {
        derivedStateOf {
            observations.map { it.telescopio.orNotInformed() }.distinct().sorted()
        }
    }

    val filteredObjects by remember(objects, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            if (q.isEmpty()) objects else objects.filter {
                it.nome.lowercase(Locale.ROOT).contains(q) ||
                    it.tipo.lowercase(Locale.ROOT).contains(q) ||
                    it.ra.lowercase(Locale.ROOT).contains(q) ||
                    it.dec.lowercase(Locale.ROOT).contains(q)
            }
        }
    }

    val filteredObservations by remember(observations, searchQuery, filterObsSite, filterYear, filterTelescope) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            observations.filter { obs ->
                val matchesSearch = q.isEmpty() ||
                    obs.objeto.lowercase(Locale.ROOT).contains(q) ||
                    obs.observatorio.lowercase(Locale.ROOT).contains(q) ||
                    obs.observador.lowercase(Locale.ROOT).contains(q) ||
                    obs.projeto.lowercase(Locale.ROOT).contains(q) ||
                    obs.telescopio.lowercase(Locale.ROOT).contains(q)
                val matchesSite = filterObsSite == null || obs.observatorio.orNotInformed() == filterObsSite
                val matchesYear = filterYear == null || obs.ano?.toString() == filterYear
                val matchesTel = filterTelescope == null || obs.telescopio.orNotInformed() == filterTelescope
                matchesSearch && matchesSite && matchesYear && matchesTel
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.catalogTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    "Objetos (${objects.size})",
                    "Sessões (${observations.size})",
                    "Locais (${observatories.size})",
                )
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("catalog_segment_$idx"),
                    ) {
                        Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        when (selectedSection) {
                            0 -> "Buscar objeto, tipo, RA ou Dec..."
                            1 -> "Buscar objeto, observador, projeto..."
                            else -> "Buscar observatório..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("catalog_search_input"),
            )

            if (selectedSection == 1 && (availableSites.isNotEmpty() || availableYears.isNotEmpty())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.FilterList,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    availableYears.forEach { year ->
                        FilterChip(
                            selected = filterYear == year,
                            onClick = { filterYear = if (filterYear == year) null else year },
                            label = { Text(year) },
                        )
                    }
                    availableSites.forEach { site ->
                        FilterChip(
                            selected = filterObsSite == site,
                            onClick = { filterObsSite = if (filterObsSite == site) null else site },
                            label = { Text(site, maxLines = 1) },
                        )
                    }
                    availableTelescopes.forEach { tel ->
                        FilterChip(
                            selected = filterTelescope == tel,
                            onClick = { filterTelescope = if (filterTelescope == tel) null else tel },
                            label = { Text(tel, maxLines = 1) },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp),
        ) {
            when (selectedSection) {
                0 -> {
                    items(filteredObjects, key = { it.idObjeto }) { obj ->
                        val linkedCount = observations.count {
                            it.objeto.equals(obj.nome, ignoreCase = true)
                        }
                        ObjectCatalogCard(
                            obj = obj,
                            sessionCount = linkedCount,
                            onClick = { inspectedObject = obj },
                            onPlanClick = { onPlanObject(obj) },
                        )
                    }
                }
                1 -> {
                    if (filteredObservations.isEmpty()) {
                        item {
                            EmptyListNotice(
                                title = "Nenhuma observação encontrada",
                                subtitle = "Ajuste os filtros ou importe/registre sessões na aba Cadastros.",
                            )
                        }
                    } else {
                        items(filteredObservations, key = { it.idObs }) { obs ->
                            ObservationLogCard(
                                obs = obs,
                                onDelete = { onDeleteObservation(obs) },
                            )
                        }
                    }
                }
                else -> {
                    val q = searchQuery.trim().lowercase(Locale.ROOT)
                    val filteredSites = observatories.filter {
                        q.isEmpty() || it.nome.lowercase(Locale.ROOT).contains(q) ||
                            it.telescopios.lowercase(Locale.ROOT).contains(q)
                    }
                    items(filteredSites, key = { it.idObservatorio }) { site ->
                        ObservatoryCard(site = site)
                    }
                }
            }

            item {
                AppAttributionFooter(attributionText = strings.attributions.catalog)
            }
        }
    }

    inspectedObject?.let { obj ->
        val relatedLogs = observations.filter { it.objeto.equals(obj.nome, ignoreCase = true) }
        ModalBottomSheet(
            onDismissRequest = { inspectedObject = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(obj.nome, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BadgeTag(text = obj.tipo.orNotInformed(), color = CyanPrimary)
                    obj.magnitude?.let {
                        BadgeTag(text = String.format(Locale.ROOT, "Mag %.1f", it), color = AmberSecondary)
                    }
                    BadgeTag(text = "${relatedLogs.size} sessões", color = EmeraldVisible)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                DetailRow("Ascensão Reta (RA)", obj.ra.orNotInformed(), mono = true)
                DetailRow("Declinação (Dec)", obj.dec.orNotInformed(), mono = true)
                DetailRow("Observatórios", obj.observatoriosObservados.orNotInformed())
                DetailRow("Tempo acumulado", String.format(Locale.ROOT, "%.2f h", obj.tempoTotalObsH))
                if (obj.linkFonte.isNotBlank()) {
                    DetailRow("Fonte", obj.linkFonte)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        inspectedObject = null
                        onPlanObject(obj)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sheet_plan_visibility_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Planejar Visibilidade")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ObjectCatalogCard(
    obj: AstroObject,
    sessionCount: Int,
    onClick: () -> Unit,
    onPlanClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("object_card_${obj.idObjeto}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                    Text(obj.nome, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    text = "RA ${obj.ra.orNotInformed()}  •  Dec ${obj.dec.orNotInformed()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BadgeTag(text = obj.tipo.orNotInformed(), color = CyanPrimary)
                    obj.magnitude?.let {
                        BadgeTag(text = String.format(Locale.ROOT, "Mag %.1f", it), color = AmberSecondary)
                    }
                    if (sessionCount > 0) {
                        BadgeTag(text = "$sessionCount obs", color = EmeraldVisible)
                    }
                }
            }
            IconButton(
                onClick = onPlanClick,
                modifier = Modifier.testTag("plan_object_btn_${obj.idObjeto}"),
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = "Planejar visibilidade de ${obj.nome}",
                    tint = CyanPrimary,
                )
            }
        }
    }
}

@Composable
private fun ObservationLogCard(
    obs: Observation,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                    Text(obs.objeto.orNotInformed(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = obs.dataObs.orNotInformed(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                    )
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Remover observação",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Text(
                text = "${obs.observatorio.orNotInformed()} • ${obs.telescopio.orNotInformed()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeTag(text = "Obs: ${obs.observador.orNotInformed()}", color = CyanPrimary)
                BadgeTag(text = "Proj: ${obs.projeto.orNotInformed()}", color = AmberSecondary)
            }
            val expLabel = obs.tempoExposicaoS?.let { String.format(Locale.ROOT, "%.0f s", it) } ?: "Não informado"
            val hoursLabel = obs.tempoObservadoH?.let { String.format(Locale.ROOT, "%.2f h", it) } ?: "Não informado"
            Text(
                text = "Instrumento: ${obs.instrumento.orNotInformed()} • Filtros: ${obs.filtros.orNotInformed()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Exposição: $expLabel • Tempo: $hoursLabel",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (obs.notas.isNotBlank()) {
                Text(
                    text = obs.notas,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ObservatoryCard(site: Observatory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EmeraldVisible, modifier = Modifier.size(18.dp))
                Text(site.nome, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                text = String.format(Locale.ROOT, "Lat %.4f°  •  Lon %.4f°  •  Alt %.0f m", site.latitude, site.longitude, site.altitudeM),
                style = MaterialTheme.typography.labelSmall,
                color = CyanPrimary,
            )
            Text(
                text = "Telescópios: ${site.telescopios.orNotInformed()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BadgeTag(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = if (mono) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun EmptyListNotice(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
