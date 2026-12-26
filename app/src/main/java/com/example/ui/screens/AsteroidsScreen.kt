package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AstroObject
import com.example.data.JplResult
import com.example.data.NeoApproachRow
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

@Composable
fun AsteroidsScreen(
    objects: List<AstroObject>,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var neoApproaches by remember { mutableStateOf<List<NeoApproachRow>>(emptyList()) }
    var bodyList by remember { mutableStateOf<List<SmallBodySummaryRow>>(emptyList()) }

    val openUrl: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    val categories = listOf(
        0 to strings.astCatBright,
        1 to strings.astCatNeoApproaches,
        2 to strings.astCatBrightNeo,
        3 to strings.astCatTno,
        4 to strings.astCatMainBelt,
        5 to strings.astCatTrojans,
    )

    val sbClassForIndex: (Int) -> String = { idx ->
        when (idx) {
            0 -> "MBA"
            2 -> "APO"
            3 -> "TNO"
            4 -> "MBA"
            5 -> "TJN"
            else -> "MBA"
        }
    }

    val loadCategoryLive: (Int) -> Unit = { idx ->
        isLoading = true
        errorMsg = null
        scope.launch {
            if (idx == 1) {
                when (val res = SmallBodiesClient.fetchNeoApproaches(limit = 25)) {
                    is JplResult.Success -> neoApproaches = res.data
                    is JplResult.Error -> errorMsg = res.message
                }
            } else {
                when (val res = SmallBodiesClient.fetchAsteroidsByClass(sbClassForIndex(idx), limit = 20)) {
                    is JplResult.Success -> bodyList = res.data
                    is JplResult.Error -> errorMsg = res.message
                }
            }
            isLoading = false
        }
    }

    val localFiltered = remember(objects, selectedCategory) {
        when (selectedCategory) {
            0 -> objects.sortedBy { it.magnitude ?: 99.0 }.take(15)
            2 -> objects.filter { it.tipo.contains("neo", ignoreCase = true) }
            3 -> objects.filter { it.tipo.contains("tno", ignoreCase = true) || it.tipo.contains("trans", ignoreCase = true) }
            4 -> objects.filter { it.tipo.contains("asteroide", ignoreCase = true) || it.tipo.contains("main", ignoreCase = true) || it.tipo.contains("cint", ignoreCase = true) }
            5 -> objects.filter { it.tipo.contains("tro", ignoreCase = true) || it.nome.contains("Eurybates", ignoreCase = true) }
            else -> emptyList()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.asteroidsTitle, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(strings.asteroidsSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                categories.forEach { (idx, label) ->
                    FilterChip(
                        selected = selectedCategory == idx,
                        onClick = {
                            selectedCategory = idx
                            bodyList = emptyList()
                            errorMsg = null
                        },
                        label = { Text(label) },
                        modifier = Modifier.testTag("asteroids_cat_$idx"),
                    )
                }
            }
        }

        item {
            val activeLabel = categories.firstOrNull { it.first == selectedCategory }?.second.orEmpty()
            Card(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = EmeraldVisible)
                        Text(activeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { loadCategoryLive(selectedCategory) },
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("asteroids_load_jpl_button"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(if (selectedCategory == 1) "NASA/JPL CAD" else "NASA/JPL SBDB", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { openUrl("https://ssd.jpl.nasa.gov/tools/sbdb_query.html") },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("SBDB")
                        }
                    }
                }
            }
        }

        errorMsg?.let { err ->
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

        if (selectedCategory == 1 && neoApproaches.isNotEmpty()) {
            items(neoApproaches) { neo ->
                Card(
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(neo.designation, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(color = AmberSecondary.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                Text(neo.closeApproachDate, style = MaterialTheme.typography.labelSmall, color = AmberSecondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        val detail = buildList {
                            neo.distanceAu?.let { add("Dist: ${String.format(Locale.ROOT, "%.4f", it)} AU") }
                            neo.vRelKmS?.let { add("v_rel: ${String.format(Locale.ROOT, "%.2f", it)} km/s") }
                            neo.absoluteMagH?.let { add("H: ${String.format(Locale.ROOT, "%.1f", it)}") }
                        }.joinToString(" • ")
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (selectedCategory != 1 && bodyList.isNotEmpty()) {
            items(bodyList) { body ->
                SmallBodySummaryCard(item = body)
            }
        }

        if (localFiltered.isNotEmpty()) {
            item {
                Text(
                    text = "No seu catálogo local (${localFiltered.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyanPrimary,
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                )
            }
            items(localFiltered, key = { it.idObjeto }) { obj ->
                Card(
                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(obj.nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${obj.tipo} • RA ${obj.ra} • Dec ${obj.dec} • Mag ${obj.magnitude ?: "—"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            AppAttributionFooter(attributionText = strings.attributions.asteroids)
        }
    }
}
