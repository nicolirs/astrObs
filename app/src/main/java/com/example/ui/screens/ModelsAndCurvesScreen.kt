package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import com.example.ui.theme.VioletAccent

@Composable
fun ModelsAndCurvesScreen(
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = strings.linksTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Acesso direto aos portais oficiais de modelos de forma 3D, curvas de luz, elementos orbitais e efemérides.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // DAMIT Card
        item {
            PortalLinkCard(
                title = "DAMIT — Modelos de Forma 3D",
                subtitle = "Database of Asteroid Models from Inversion Techniques (Charles University, Praga).",
                description = "Consulte modelos 3D, orientação do polo (λ, β), período sideral, curvas sintéticas e arquivos .obj diretamente no site oficial.",
                badge = "Forma & Polo",
                accent = CyanPrimary,
                icon = Icons.Rounded.ViewInAr,
                primaryLabel = "Abrir DAMIT (Portal)",
                primaryTag = "link_damit_home",
                onPrimaryClick = { openUrl("https://damit.cuni.cz/projects/damit/") },
                secondaryLabel = "Lista de Asteroides",
                secondaryTag = "link_damit_asteroids",
                onSecondaryClick = { openUrl("https://damit.cuni.cz/projects/damit/asteroids") },
            )
        }

        // ALCDEF Card
        item {
            PortalLinkCard(
                title = "ALCDEF — Curvas de Luz",
                subtitle = "Asteroid Lightcurve Data Exchange Format (MinorPlanet.info).",
                description = "Pesquise arquivos de fotometria por número ou nome do objeto, verifique anos observados, filtros/bandas, ângulo de fase, PABL/PABB e baixe os dados.",
                badge = "Fotometria",
                accent = AmberSecondary,
                icon = Icons.Rounded.ShowChart,
                primaryLabel = "Abrir ALCDEF (Portal)",
                primaryTag = "link_alcdef_home",
                onPrimaryClick = { openUrl("https://alcdef.org/") },
                secondaryLabel = "Gerar Página de Objeto",
                secondaryTag = "link_alcdef_search",
                onSecondaryClick = { openUrl("https://alcdef.org/php/alcdef_GenerateALCDEFPage.php") },
            )
        }

        // MPC Card
        item {
            PortalLinkCard(
                title = "MPC — Minor Planet Center",
                subtitle = "Centro oficial de designações, observações astrométricas e elementos orbitais de pequenos corpos.",
                description = "Verifique efemérides oficiais, circulares (MPEC) e designações de asteroides e cometas.",
                badge = "Elementos Orbitais",
                accent = EmeraldVisible,
                icon = Icons.Rounded.Public,
                primaryLabel = "Abrir MPC",
                primaryTag = "link_mpc_home",
                onPrimaryClick = { openUrl("https://www.minorplanetcenter.net/iau/mpc.html") },
                secondaryLabel = "Database Search",
                secondaryTag = "link_mpc_db",
                onSecondaryClick = { openUrl("https://www.minorplanetcenter.net/db_search") },
            )
        }

        // NASA/JPL SBDB & Horizons Card
        item {
            PortalLinkCard(
                title = "NASA/JPL — SBDB & Horizons",
                subtitle = "Small-Body Database Lookup e gerador de efemérides topocêntricas de alta precisão.",
                description = "Complemento oficial às consultas rápidas integradas na aba Planejar.",
                badge = "Efemérides JPL",
                accent = VioletAccent,
                icon = Icons.Rounded.TravelExplore,
                primaryLabel = "Abrir JPL SBDB",
                primaryTag = "link_jpl_sbdb",
                onPrimaryClick = { openUrl("https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/") },
                secondaryLabel = "Abrir JPL Horizons",
                secondaryTag = "link_jpl_horizons",
                onSecondaryClick = { openUrl("https://ssd.jpl.nasa.gov/horizons/app.html#/") },
            )
        }

        // VizieR / CDS Card
        item {
            PortalLinkCard(
                title = "VizieR (CDS) — Catálogos Estelares",
                subtitle = "Strasbourg astronomical Data Center (inclui UCAC4, Gaia DR3, 2MASS).",
                description = "Referência para calibração astrométrica e fotométrica de campos estelares.",
                badge = "Catálogos",
                accent = CyanPrimary,
                icon = Icons.Rounded.AutoAwesome,
                primaryLabel = "Abrir VizieR",
                primaryTag = "link_vizier",
                onPrimaryClick = { openUrl("https://vizier.cds.unistra.fr/viz-bin/VizieR") },
                secondaryLabel = null,
                secondaryTag = null,
                onSecondaryClick = null,
            )
        }

        item {
            AppAttributionFooter(attributionText = strings.attributions.links)
        }
    }
}

@Composable
private fun PortalLinkCard(
    title: String,
    subtitle: String,
    description: String,
    badge: String,
    accent: Color,
    icon: ImageVector,
    primaryLabel: String,
    primaryTag: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String?,
    secondaryTag: String?,
    onSecondaryClick: (() -> Unit)?,
) {
    Card(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(color = accent.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(primaryTag),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(primaryLabel, maxLines = 1)
                }
                if (secondaryLabel != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .let { if (secondaryTag != null) it.testTag(secondaryTag) else it },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(secondaryLabel, maxLines = 1)
                    }
                }
            }
        }
    }
}
