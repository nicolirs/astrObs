package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.LocalAppStrings
import com.example.ui.OrionSubTab

/**
 * Container for the Grupo ORION workspace hosting every tool built previously:
 * Painel, Catálogo, Planejar, Links (DAMIT/ALCDEF), Artigos & Referências,
 * Equipe & Agradecimentos, and Cadastrar.
 */
@Composable
fun OrionWorkspaceScreen(
    activeSubTab: OrionSubTab,
    onSelectSubTab: (OrionSubTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (OrionSubTab) -> Unit,
) {
    val strings = LocalAppStrings.current
    val items = listOf(
        OrionSubTab.DASHBOARD to strings.tabDashboard,
        OrionSubTab.CATALOG to strings.tabCatalog,
        OrionSubTab.PLANNER to strings.tabPlanner,
        OrionSubTab.MODELS to strings.tabLinks,
        OrionSubTab.REFERENCES to strings.tabArticles,
        OrionSubTab.TEAM to strings.tabTeam,
        OrionSubTab.REGISTER to strings.tabRegister,
    )

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items.forEach { (tab, label) ->
                        FilterChip(
                            selected = activeSubTab == tab,
                            onClick = { onSelectSubTab(tab) },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("orion_subtab_${tab.name.lowercase()}"),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            content(activeSubTab)
        }
    }
}
