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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.ObsidianNight

object AppBranding {
    const val AUTHOR_NAME = "Nicoli Rocha"
    const val AUTHOR_EMAIL = "nicoli.rocha@unesp.br"
    const val AUTHOR_LINE = "Nicoli Rocha • nicoli.rocha@unesp.br"
    const val ADMIN_EMAIL = "nicoli.rocha@unesp.br"
}

object TabAttributions {
    const val DASHBOARD =
        "Observation logs and target catalog curated by Nicoli Rocha (Observacoes_Astro.xlsx).\n" +
            "Visual summaries and session aggregations generated locally from the group's database.\n" +
            "Platform developed for observational campaigns of minor bodies (OPD, Goytacazes, OASI)."

    const val CATALOG =
        "Object catalog, observatory coordinates, and session logs sourced from Observacoes_Astro.xlsx.\n" +
            "Optional orbital reference metadata cross-checked via the MPC (Minor Planet Center) and JPL SBDB.\n" +
            "Auxiliary summary columns (U–W / Unnamed) are filtered out automatically on import."

    const val PLANNER =
        "Orbital elements and ephemerides provided by the NASA/JPL Small-Body Database (SBDB) and Horizons System.\n" +
            "Sidereal time and horizontal coordinate transformations based on algorithms presented in " +
            "\"Astronomical Algorithms\" by Jean Meeus.\n" +
            "Atmospheric airmass estimated using the Kasten & Young (1989) empirical relation."

    const val LINKS =
        "3D asteroid shape models and spin states provided by DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).\n" +
            "Lightcurve photometry records archived by ALCDEF (Asteroid Lightcurve Data Exchange Format).\n" +
            "Orbital elements and ephemerides links provided by the MPC (Minor Planet Center) and NASA/JPL Solar System Dynamics."

    const val ARTICLES =
        "Published literature metadata retrieved from OpenAlex and arXiv APIs (title-matching query).\n" +
            "Collaborative manuscript links (Overleaf & Google Drive) managed exclusively by ${AppBranding.ADMIN_EMAIL}.\n" +
            "Always verify DOIs, publication metadata, and dataset versions prior to citation."

    const val REGISTER =
        "Local database entries stored on-device with Room (SQLite) and compatible with Observacoes_Astro.xlsx CSV exports.\n" +
            "Coordinate validation follows standard equatorial sexagesimal notation (RA/Dec, J2000) as described by Jean Meeus.\n" +
            "Auxiliary summary columns (U–W / Unnamed) are safely ignored during spreadsheet import."
}

/**
 * Persistent top branding bar with both remastered logos and authorship.
 * Displayed across every screen and tab of the app.
 */
@Composable
fun AppBrandingHeader(modifier: Modifier = Modifier) {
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
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Circular ORION emblem
                Image(
                    painter = painterResource(id = R.drawable.logo_orion),
                    contentDescription = "Logo Orbital and Rotational Research in Irregular Objects and Observational Astronomy",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.dp, CyanPrimary.copy(alpha = 0.45f), CircleShape),
                )

                // Title & authorship
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = "AstroPlan • ORION",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = AppBranding.AUTHOR_LINE,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // NR monogram (always rendered over dark ObsidianNight box for contrast)
                Box(
                    modifier = Modifier
                        .size(42.dp)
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
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
    }
}

/**
 * Reusable footer placed at the end of every tab and screen with both logos,
 * academic data-source attribution, and Nicoli Rocha's authorship.
 */
@Composable
fun AppAttributionFooter(
    attributionText: String,
    modifier: Modifier = Modifier,
) {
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
                            text = "Autoria: ${AppBranding.AUTHOR_NAME}",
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
