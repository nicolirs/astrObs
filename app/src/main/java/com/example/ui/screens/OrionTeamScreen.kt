package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.OrionTeamData
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CyanPrimary
import java.util.Locale

@Composable
fun OrionTeamScreen(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val openUrl: (String) -> Unit = { url ->
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    val q = query.trim().lowercase(Locale.ROOT)
    val researchers = remember(q) {
        if (q.isEmpty()) OrionTeamData.researchers
        else OrionTeamData.researchers.filter {
            it.fullName.lowercase(Locale.ROOT).contains(q) || it.institution.lowercase(Locale.ROOT).contains(q)
        }
    }
    val students = remember(q) {
        if (q.isEmpty()) OrionTeamData.students
        else OrionTeamData.students.filter {
            it.fullName.lowercase(Locale.ROOT).contains(q) || it.institution.lowercase(Locale.ROOT).contains(q)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item { OrionAckIntroCard() }
        item { OrionSearchCard(query = query, onQueryChange = { query = it }) }
        item {
            Text(
                text = "${strings.ackResearchersHeading} (${researchers.size})",
                style = MaterialTheme.typography.titleMedium,
                color = AmberSecondary,
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            )
        }
        items(researchers, key = { "r_${it.fullName}" }) { member ->
            OrionMemberCard(member = member, onOpenUrl = openUrl)
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${strings.ackStudentsHeading} (${students.size})",
                style = MaterialTheme.typography.titleMedium,
                color = CyanPrimary,
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
            )
        }
        items(students, key = { "s_${it.fullName}" }) { member ->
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
        item {
            AppAttributionFooter(attributionText = strings.attributions.acknowledgments)
        }
    }
}
