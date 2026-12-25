package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.LocalAppStrings
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ObsidianNight

object AppBranding {
    const val AUTHOR_NAME = "Nicoli Rocha"
    const val AUTHOR_EMAIL = "nicoli.rocha@unesp.br"
    const val AUTHOR_LINE = "Nicoli Rocha • nicoli.rocha@unesp.br"
    const val ADMIN_EMAIL = "nicoli.rocha@unesp.br"
}

/**
 * Persistent top branding bar with both remastered logos, full Grupo ORION name,
 * authorship, and top-right PT / EN / ES language selector.
 */
@Composable
fun AppBrandingHeader(
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = ObsidianNight,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_branding_header"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Circular ORION emblem
                Image(
                    painter = painterResource(id = R.drawable.logo_orion),
                    contentDescription = "Logo Orbital and Rotational Research in Irregular Objects and Observational Astronomy",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, CyanPrimary.copy(alpha = 0.45f), CircleShape),
                )

                // Full Group ORION title & authorship
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = strings.groupFullTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${strings.authorshipLabel}: ${AppBranding.AUTHOR_LINE}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // NR monogram (rendered on dark box for contrast)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianNight)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_nr),
                        contentDescription = "Monograma Nicoli Rocha",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(30.dp),
                    )
                }

                // Top-right PT / EN / ES selector (48.dp touch target)
                Box {
                    TextButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("language_selector_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "Selecionar idioma",
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = language.shortLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (lang == AppLanguage.PT) "${lang.label} (Oficial)" else lang.label,
                                        fontWeight = if (lang == language) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    onSelectLanguage(lang)
                                    menuExpanded = false
                                },
                                modifier = Modifier.testTag("language_option_${lang.code}"),
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
    }
}

/**
 * Reusable footer placed at the end of every tab and screen with translated
 * academic data-source attribution, the active-source note, both logos,
 * and Nicoli Rocha's authorship.
 */
@Composable
fun AppAttributionFooter(
    attributionText: String,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 20.dp)
            .testTag("app_attribution_footer"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        Surface(
            color = ObsidianNight,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = attributionText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = strings.activeSourceTemplate,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPrimary.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_orion),
                        contentDescription = "Logo ORION",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                    )
                    Spacer(Modifier.size(10.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${strings.authorshipLabel}: ${AppBranding.AUTHOR_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = AppBranding.AUTHOR_EMAIL,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPrimary,
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianNight)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_nr),
                            contentDescription = "Monograma NR",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}
