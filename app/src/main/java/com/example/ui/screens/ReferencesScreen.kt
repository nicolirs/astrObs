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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AstroObject
import com.example.data.GroupArticle
import com.example.data.LiteratureReference
import com.example.data.OrionTeamData
import com.example.data.allowedEmailsList
import com.example.ui.LocalAppStrings
import com.example.ui.ResearchState
import com.example.ui.components.AppAttributionFooter
import com.example.ui.components.AppBranding
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible
import java.util.Locale

@Composable
fun ReferencesScreen(
    state: ResearchState,
    objects: List<AstroObject>,
    selectedSegment: Int,
    onSelectSegment: (Int) -> Unit,
    groupArticles: List<GroupArticle>,
    activeUserEmail: String,
    onSetActiveEmail: (String) -> Unit,
    onAddGroupArticle: (title: String, targetNote: String, overleafUrl: String, driveUrl: String, notes: String) -> Boolean,
    onUpdateGroupArticleLinks: (GroupArticle, String, String, String) -> Unit,
    onAddEmailToArticle: (GroupArticle, String) -> Unit,
    onRemoveEmailFromArticle: (GroupArticle, String) -> Unit,
    onDeleteGroupArticle: (GroupArticle) -> Unit,
    onQueryChange: (String) -> Unit,
    onStrictToggle: (Boolean) -> Unit,
    onSearchReferences: () -> Unit,
    onExportExcel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var orionSearchQuery by remember { mutableStateOf("") }

    val openUrl: (String) -> Unit = { url ->
        if (url.isNotBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    val cleanEmail = activeUserEmail.trim().lowercase()
    val isAdmin = cleanEmail.equals(AppBranding.ADMIN_EMAIL, ignoreCase = true)
    val visibleArticles = if (isAdmin) {
        groupArticles
    } else if (cleanEmail.isBlank()) {
        emptyList()
    } else {
        groupArticles.filter { cleanEmail in it.allowedEmailsList() }
    }

    val filteredResearchers = remember(orionSearchQuery) {
        val q = orionSearchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) OrionTeamData.researchers
        else OrionTeamData.researchers.filter {
            it.fullName.lowercase(Locale.ROOT).contains(q) ||
                it.institution.lowercase(Locale.ROOT).contains(q)
        }
    }
    val filteredStudents = remember(orionSearchQuery) {
        val q = orionSearchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) OrionTeamData.students
        else OrionTeamData.students.filter {
            it.fullName.lowercase(Locale.ROOT).contains(q) ||
                it.institution.lowercase(Locale.ROOT).contains(q)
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
                    text = strings.articlesTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (selectedSegment == 2) strings.ackSubtitle
                    else "Gerencie manuscritos (Overleaf + Drive), busque artigos ou conheça o Grupo ORION.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            ) {
                SegmentedButton(
                    selected = selectedSegment == 0,
                    onClick = { onSelectSegment(0) },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("articles_segment_group"),
                ) {
                    Text(strings.segGroupArticles, maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedSegment == 1,
                    onClick = { onSelectSegment(1) },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    modifier = Modifier.testTag("articles_segment_pubs"),
                ) {
                    Text(strings.segPublications, maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedSegment == 2,
                    onClick = { onSelectSegment(2) },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    modifier = Modifier.testTag("articles_segment_orion"),
                ) {
                    Text(strings.segOrionTeam, maxLines = 1)
                }
            }
        }

        when (selectedSegment) {
            0 -> {
                item {
                    GroupAccessCard(
                        activeEmail = activeUserEmail,
                        isAdmin = isAdmin,
                        hasAnyAccess = visibleArticles.isNotEmpty(),
                        onApplyEmail = onSetActiveEmail,
                    )
                }

                if (isAdmin) {
                    item {
                        AddGroupArticleCard(onAddArticle = onAddGroupArticle)
                    }
                }

                if (visibleArticles.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(34.dp))
                                Text(
                                    text = if (cleanEmail.isBlank()) "Informe seu e-mail para ver seus artigos" else "Nenhum artigo liberado para este e-mail",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Peça acesso para ${AppBranding.ADMIN_EMAIL} para liberar os links do Overleaf e Google Drive.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(visibleArticles, key = { it.id }) { article ->
                        GroupArticleCard(
                            article = article,
                            isAdmin = isAdmin,
                            onOpenUrl = openUrl,
                            onUpdateLinks = { ov, dr, notes -> onUpdateGroupArticleLinks(article, ov, dr, notes) },
                            onAddEmail = { email -> onAddEmailToArticle(article, email) },
                            onRemoveEmail = { email -> onRemoveEmailFromArticle(article, email) },
                            onDeleteArticle = { onDeleteGroupArticle(article) },
                        )
                    }
                }
            }

            1 -> {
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
                                    placeholder = { Text("Ex: 3548 Eurybates ou 623 Chimaera") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("refs_search_input"),
                                )
                                Button(
                                    onClick = onSearchReferences,
                                    enabled = !state.isLoadingRefs,
                                    modifier = Modifier.height(52.dp).testTag("refs_search_button"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    if (state.isLoadingRefs) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    } else {
                                        Icon(Icons.Rounded.Search, contentDescription = "Buscar artigos")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (state.strictRefTitleMatch) "Exigir nome no título (mais preciso)" else "Buscar nome ou número no título",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = state.strictRefTitleMatch,
                                    onCheckedChange = onStrictToggle,
                                )
                            }
                        }
                    }
                }

                state.refsError?.let { err ->
                    item {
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
                                Text(err, style = MaterialTheme.typography.bodySmall, color = CoralWarning)
                            }
                        }
                    }
                }

                if (state.references.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${state.references.size} referências encontradas",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldVisible,
                            )
                            OutlinedButton(
                                onClick = onExportExcel,
                                modifier = Modifier.height(48.dp).testTag("export_refs_excel_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Excel (.xlsx)")
                            }
                        }
                    }

                    items(state.references) { ref ->
                        ReferenceCard(ref = ref, onOpenUrl = openUrl)
                    }
                } else if (state.hasSearchedRefs && !state.isLoadingRefs && state.refsError == null) {
                    item {
                        Card(
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(34.dp))
                                Text("Nenhum artigo encontrado com esse título", style = MaterialTheme.typography.titleMedium)
                                Text("Tente desativar o filtro estrito ou buscar apenas pelo nome em inglês.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            else -> {
                item { OrionAckIntroCard() }
                item {
                    OrionSearchCard(
                        query = orionSearchQuery,
                        onQueryChange = { orionSearchQuery = it },
                    )
                }
                item {
                    Text(
                        text = "${strings.ackResearchersHeading} (${filteredResearchers.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberSecondary,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    )
                }
                items(filteredResearchers, key = { "res_${it.fullName}" }) { member ->
                    OrionMemberCard(member = member, onOpenUrl = openUrl)
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${strings.ackStudentsHeading} (${filteredStudents.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyanPrimary,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    )
                }
                items(filteredStudents, key = { "stu_${it.fullName}" }) { member ->
                    OrionMemberCard(member = member, onOpenUrl = openUrl)
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${strings.ackPubsHeading} (${OrionTeamData.publications.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberSecondary,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                    )
                }
                items(OrionTeamData.publications, key = { it.title }) { pub ->
                    OrionPublicationCard(pub = pub)
                }
            }
        }

        item {
            AppAttributionFooter(
                attributionText = if (selectedSegment == 2) strings.attributions.acknowledgments
                else strings.attributions.articles
            )
        }
    }
}

@Composable
private fun ReferenceCard(
    ref: LiteratureReference,
    onOpenUrl: (String) -> Unit,
) {
    Card(
        modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = CyanPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = ref.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                ref.year?.let {
                    Surface(color = AmberSecondary.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "$it",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                ref.citedByCount?.let {
                    Text(
                        text = "$it citações",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldVisible,
                    )
                }
            }

            Text(
                text = ref.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = ref.authors,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = ref.venue,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (ref.doiOrUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = { onOpenUrl(ref.doiOrUrl) },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Abrir Artigo / DOI")
                }
            }
        }
    }
}
