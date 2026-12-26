package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AstroObject
import com.example.data.JplResult
import com.example.data.Observation
import com.example.data.SmallBodiesClient
import com.example.data.SmallBodySummaryRow
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import kotlinx.coroutines.launch
import java.util.Locale

private data class PlanetariumLink(val name: String, val url: String, val note: String? = null)

private val cometElementLinks = listOf(
    PlanetariumLink("Minor Planet Center (Soft00Cmt)", "https://www.minorplanetcenter.net/iau/Ephemerides/Comets/Soft00Cmt.txt"),
    PlanetariumLink("Guide (Project Pluto)", "https://www.projectpluto.com/"),
    PlanetariumLink("Starry Night (Sienna Software)", "https://starrynight.com/"),
    PlanetariumLink("TheSky (Software Bisque)", "https://www.bisque.com/", "¹"),
    PlanetariumLink("MegaStar V4.x (E.L.B. Software)", "https://www.willbell.com/"),
    PlanetariumLink("SkyMap (SkyMap Software)", "https://www.skymap.com/"),
    PlanetariumLink("Xephem (E. Downey)", "https://www.clearskyinstitute.com/xephem/"),
    PlanetariumLink("SkyTools v2 (Skyhound)", "https://www.skyhound.com/", "²"),
    PlanetariumLink("KStars (KDE)", "https://kstars.kde.org/", "³"),
)

@Composable
fun CometsScreen(
    objects: List<AstroObject>,
    observations: List<Observation>,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var section by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var cometsList by remember { mutableStateOf<List<SmallBodySummaryRow>>(emptyList()) }

    val openUrl: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    val loadCometsFromJpl: (String) -> Unit = { sortExpr ->
        isLoading = true
        loadError = null
        scope.launch {
            when (val res = SmallBodiesClient.fetchCometsFromSbdb(sortExpr = sortExpr, limit = 20)) {
                is JplResult.Success -> {
                    cometsList = res.data
                    isLoading = false
                }
                is JplResult.Error -> {
                    loadError = res.message
                    isLoading = false
                }
            }
        }
    }

    val cometCatalogCount = remember(objects) {
        objects.count { it.tipo.contains("cometa", ignoreCase = true) || it.tipo.contains("comet", ignoreCase = true) }
    }
    val cometObsList = remember(observations, objects) {
        val cometNames = objects
            .filter { it.tipo.contains("cometa", ignoreCase = true) || it.tipo.contains("comet", ignoreCase = true) }
            .map { it.nome.trim().lowercase(Locale.ROOT) }
            .toSet()
        observations.filter { obs ->
            val n = obs.objeto.trim().lowercase(Locale.ROOT)
            n in cometNames || n.startsWith("c/") || Regex("^\\d+p").containsMatchIn(n)
        }
    }
    val uniqueCometsObserved = remember(cometObsList) {
        cometObsList.map { it.objeto.trim().lowercase(Locale.ROOT) }.toSet().size
    }

    val footerText = when (section) {
        0 -> strings.attributions.cometsBright
        1 -> strings.attributions.cometsNew
        2 -> strings.attributions.cometsElements
        else -> strings.attributions.cometsObs
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.cometsTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(strings.cometsSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    0 to strings.cometSecBright,
                    1 to strings.cometSecNew,
                    2 to strings.cometSecElements,
                    3 to strings.cometSecObs,
                ).forEach { (idx, label) ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("comets_section_$idx"),
                    )
                }
            }
        }

        when (section) {
            0, 1 -> {
                val isNew = section == 1
                item {
                    Card(
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isNew) strings.cometNewTitle else strings.cometBrightTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isNew) strings.cometNewDesc else strings.cometBrightDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (isNew) {
                                OutlinedButton(
                                    onClick = { openUrl("https://www.minorplanetcenter.net/iau/NEO/pccp_tabular.html") },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("MPC PCCP")
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { loadCometsFromJpl(if (isNew) "-tp" else "H") },
                                    enabled = !isLoading,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("comets_load_jpl_button"),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    } else {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(6.dp))
                                        Text(strings.cometLoadLiveBtn, maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { openUrl("https://cobs.si/") },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text("COBS")
                                }
                            }
                        }
                    }
                }

                // All-sky globe chart (zero text baked into generated image)
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_allsky_globe_1798294627442)
                    } else null

                    Card(
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsyncImage(
                                model = R.drawable.img_allsky_globe_1798294627442,
                                contentDescription = "Carta celeste de todo o céu em projeção de Mollweide",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Text(
                                text = strings.cometChartCaption,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                loadError?.let { err ->
                    item {
                        Card(
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralWarning)
                                Text(err, style = MaterialTheme.typography.bodySmall, color = CoralWarning)
                            }
                        }
                    }
                }

                if (cometsList.isNotEmpty()) {
                    items(cometsList) { c ->
                        SmallBodySummaryCard(item = c)
                    }
                }

                // Terminology Card
                item {
                    TerminologyCard(
                        items = buildList {
                            add("delta" to "Distance between comet and Earth in AU")
                            add("radius" to "Distance between comet and Sun in AU")
                            add("magn" to "Magnitude (brightness) estimate")
                            add("elong" to "Elongation in degrees (angle Sun–Earth–comet)")
                            add("AU" to "Astronomical Unit (149,597,870.7 km)")
                            add("Perihelion" to "Date when the comet is closest to the Sun")
                            if (isNew) add("H₀" to "Absolute magnitude (at 1 AU distance)")
                        }
                    )
                }
            }

            2 -> {
                item {
                    Card(
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(strings.cometElementsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.cometElementsDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            cometElementLinks.forEach { link ->
                                OutlinedButton(
                                    onClick = { openUrl(link.url) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${link.name}${link.note.orEmpty()}", maxLines = 1)
                                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    TerminologyCard(
                        items = listOf(
                            "¹ TheSky" to "TheSky6 has a 1000-comet limit and e < 2 (no 2I/Borisov). TheSkyX supports up to 1100 comets with e <= 5.",
                            "² SkyTools v2" to "Format for retired version 2 only. Newer versions fetch directly from Skyhound.",
                            "³ KStars" to "Disable 'Auto Online Update' in Solar System settings and replace comets.dat locally.",
                        )
                    )
                }
            }

            else -> {
                item {
                    Card(
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyanPrimary)
                                Text(strings.cometObsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(strings.cometObsDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CometStatBox("No catálogo", "$cometCatalogCount", CyanPrimary, Modifier.weight(1f))
                                CometStatBox("Únicos obs.", "$uniqueCometsObserved", AmberSecondary, Modifier.weight(1f))
                                CometStatBox("Sessões", "${cometObsList.size}", EmeraldVisible, Modifier.weight(1f))
                            }
                        }
                    }
                }
                item {
                    TerminologyCard(
                        items = listOf(
                            "magnitude" to "Brightness estimate of the comet",
                            "coma" to "Size estimate of the comet's coma, measured in arcminutes",
                            "condensation" to "Degree of condensation (0 = completely diffuse, 9 = completely stellar)",
                        )
                    )
                }
            }
        }

        item {
            AppAttributionFooter(attributionText = footerText)
        }
    }
}

@Composable
private fun CometStatBox(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TerminologyCard(items: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(18.dp))
                Text("Terminology / Terminologia", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items.forEach { (term, desc) ->
                Text(
                    text = "$term: $desc",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun SmallBodySummaryCard(item: SmallBodySummaryRow) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (item.orbitClass.isNotBlank()) {
                    Surface(color = CyanPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                        Text(item.orbitClass, style = MaterialTheme.typography.labelSmall, color = CyanPrimary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            val meta = buildList {
                item.absoluteMagH?.let { add("H = ${String.format(Locale.ROOT, "%.2f", it)}") }
                item.perihelionAu?.let { add("q = ${String.format(Locale.ROOT, "%.3f", it)} AU") }
                item.eccentricity?.let { add("e = ${String.format(Locale.ROOT, "%.3f", it)}") }
                item.inclinationDeg?.let { add("i = ${String.format(Locale.ROOT, "%.1f", it)}°") }
            }.joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (item.perihelionDate.isNotBlank()) {
                Text("Perihelion: ${item.perihelionDate}", style = MaterialTheme.typography.labelSmall, color = AmberSecondary)
            }
        }
    }
}
