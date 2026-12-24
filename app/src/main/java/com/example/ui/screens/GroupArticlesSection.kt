package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GroupArticle
import com.example.data.allowedEmailsList
import com.example.ui.components.AppBranding
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldVisible

@Composable
fun GroupAccessCard(
    activeEmail: String,
    isAdmin: Boolean,
    hasAnyAccess: Boolean,
    onApplyEmail: (String) -> Unit,
) {
    var inputEmail by remember(activeEmail) { mutableStateOf(activeEmail) }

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
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (isAdmin) EmeraldVisible else AmberSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Controle de Acesso por E-mail",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val (badgeText, badgeColor) = when {
                    isAdmin -> "Admin" to EmeraldVisible
                    hasAnyAccess -> "Colaborador" to CyanPrimary
                    activeEmail.isNotBlank() -> "Restrito" to CoralWarning
                    else -> "Identifique-se" to AmberSecondary
                }
                Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "Apenas ${AppBranding.ADMIN_EMAIL} pode adicionar ou remover e-mails autorizados e editar links (Overleaf e Drive).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputEmail,
                    onValueChange = { inputEmail = it },
                    placeholder = { Text("seu.email@unesp.br") },
                    label = { Text("Seu e-mail") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("group_email_input"),
                )
                Button(
                    onClick = { onApplyEmail(inputEmail) },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("group_email_apply_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Entrar", maxLines = 1)
                }
            }

            Text(
                text = "Nota de segurança: neste app local a verificação é feita no dispositivo. Para proteção real entre vários usuários na nuvem, conecte Google Sign-In / Firebase Auth ou Streamlit OIDC.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun GroupArticleCard(
    article: GroupArticle,
    isAdmin: Boolean,
    onOpenUrl: (String) -> Unit,
    onUpdateLinks: (overleafUrl: String, driveUrl: String, notes: String) -> Unit,
    onAddEmail: (String) -> Unit,
    onRemoveEmail: (String) -> Unit,
    onDeleteArticle: () -> Unit,
) {
    val members = article.allowedEmailsList()
    var editLinks by remember(article.id) { mutableStateOf(false) }
    var overleafInput by remember(article.id, article.overleafUrl) { mutableStateOf(article.overleafUrl) }
    var driveInput by remember(article.id, article.driveUrl) { mutableStateOf(article.driveUrl) }
    var notesInput by remember(article.id, article.notes) { mutableStateOf(article.notes) }
    var newEmailInput by remember(article.id) { mutableStateOf("") }

    Card(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
            .testTag("group_article_card_${article.id}"),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = article.targetCollaboratorsNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                    )
                }
                if (isAdmin) {
                    Row {
                        IconButton(
                            onClick = { editLinks = !editLinks },
                            modifier = Modifier.testTag("edit_article_links_${article.id}"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar links de ${article.title}", tint = CyanPrimary)
                        }
                        IconButton(
                            onClick = onDeleteArticle,
                            modifier = Modifier.testTag("delete_article_${article.id}"),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remover ${article.title}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (article.notes.isNotBlank()) {
                Text(
                    text = article.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Overleaf & Drive link buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onOpenUrl(article.overleafUrl) },
                    enabled = article.overleafUrl.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_overleaf_${article.id}"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (article.overleafUrl.isNotBlank()) "Overleaf" else "Sem Overleaf", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenUrl(article.driveUrl) },
                    enabled = article.driveUrl.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_drive_${article.id}"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.FolderShared, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (article.driveUrl.isNotBlank()) "Drive (Dados)" else "Sem Drive", maxLines = 1)
                }
            }

            // Admin edit links panel
            if (isAdmin && editLinks) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                OutlinedTextField(
                    value = overleafInput,
                    onValueChange = { overleafInput = it },
                    label = { Text("Link do Overleaf") },
                    placeholder = { Text("https://www.overleaf.com/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = driveInput,
                    onValueChange = { driveInput = it },
                    label = { Text("Link do Google Drive (dados)") },
                    placeholder = { Text("https://drive.google.com/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Observações") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onUpdateLinks(overleafInput, driveInput, notesInput)
                        editLinks = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Salvar Links")
                }
            }

            // Members access list (visible to admin)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Group, contentDescription = null, tint = EmeraldVisible, modifier = Modifier.size(16.dp))
                Text(
                    text = "${members.size} e-mail(s) com acesso",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (isAdmin) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    members.forEach { email ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (email.equals(AppBranding.ADMIN_EMAIL, ignoreCase = true)) "$email (admin)" else email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (!email.equals(AppBranding.ADMIN_EMAIL, ignoreCase = true)) {
                                    IconButton(onClick = { onRemoveEmail(email) }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Remover acesso de $email",
                                            tint = CoralWarning,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newEmailInput,
                        onValueChange = { newEmailInput = it },
                        placeholder = { Text("colaborador@instituicao.br") },
                        label = { Text("Adicionar e-mail") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onAddEmail(newEmailInput)
                            newEmailInput = ""
                        },
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Liberar acesso")
                    }
                }
            }
        }
    }
}

@Composable
fun AddGroupArticleCard(
    onAddArticle: (title: String, targetNote: String, overleafUrl: String, driveUrl: String, notes: String) -> Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var targetNote by remember { mutableStateOf("") }
    var overleafUrl by remember { mutableStateOf("") }
    var driveUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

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
            if (!expanded) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_group_article_toggle"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Novo Artigo do Grupo")
                }
            } else {
                Text("Cadastrar Novo Artigo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(title, { title = it }, label = { Text("Título *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(targetNote, { targetNote = it }, label = { Text("Meta de colaboradores (ex: 5 pessoas)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(overleafUrl, { overleafUrl = it }, label = { Text("Link do Overleaf") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(driveUrl, { driveUrl = it }, label = { Text("Link do Google Drive (dados)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Notas") }, minLines = 2, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expanded = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("Cancelar") }
                    Button(
                        onClick = {
                            if (onAddArticle(title, targetNote, overleafUrl, driveUrl, notes)) {
                                title = ""
                                targetNote = ""
                                overleafUrl = ""
                                driveUrl = ""
                                notes = ""
                                expanded = false
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("Criar Artigo") }
                }
            }
        }
    }
}
