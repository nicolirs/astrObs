package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.astronomy.DateYmd
import com.example.data.AstroObject
import com.example.data.Observatory
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppAttributionFooter
import com.example.ui.theme.CyanPrimary

@Composable
fun RegisterScreen(
    objects: List<AstroObject>,
    observatories: List<Observatory>,
    onAddObject: (nome: String, ra: String, dec: String, tipo: String, mag: String, obs: String, link: String) -> Boolean,
    onAddObservatory: (nome: String, lat: String, lon: String, alt: String, tels: String, link: String) -> Boolean,
    onAddObservation: (
        objeto: String,
        dataObs: String,
        observatorio: String,
        telescopio: String,
        instrumento: String,
        filtros: String,
        expS: String,
        horas: String,
        observador: String,
        projeto: String,
        notas: String,
    ) -> Boolean,
    onImportObjectsCsv: () -> Unit,
    onImportObservatoriesCsv: () -> Unit,
    onImportObservationsCsv: () -> Unit,
    onExportObservationsCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var formTab by remember { mutableIntStateOf(0) } // 0=Observação, 1=Objeto, 2=Observatório

    // Observation form fields
    var obsObjeto by remember { mutableStateOf(objects.firstOrNull()?.nome.orEmpty()) }
    var obsData by remember { mutableStateOf(DateYmd.todayUtc().formatIso()) }
    var obsLocal by remember { mutableStateOf(observatories.firstOrNull()?.nome.orEmpty()) }
    var obsTelescopio by remember { mutableStateOf("") }
    var obsInstrumento by remember { mutableStateOf("") }
    var obsFiltros by remember { mutableStateOf("") }
    var obsExpS by remember { mutableStateOf("") }
    var obsHoras by remember { mutableStateOf("") }
    var obsObservador by remember { mutableStateOf("") }
    var obsProjeto by remember { mutableStateOf("") }
    var obsNotas by remember { mutableStateOf("") }

    // Object form fields
    var objNome by remember { mutableStateOf("") }
    var objRa by remember { mutableStateOf("") }
    var objDec by remember { mutableStateOf("") }
    var objTipo by remember { mutableStateOf("Asteroide") }
    var objMag by remember { mutableStateOf("") }
    var objObs by remember { mutableStateOf("") }
    var objLink by remember { mutableStateOf("") }

    // Observatory form fields
    var siteNome by remember { mutableStateOf("") }
    var siteLat by remember { mutableStateOf("") }
    var siteLon by remember { mutableStateOf("") }
    var siteAlt by remember { mutableStateOf("") }
    var siteTels by remember { mutableStateOf("") }
    var siteLink by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Novos Cadastros",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Adicione sessões, objetos e observatórios ou importe os CSVs de Observacoes_Astro.xlsx.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                val labels = listOf("Observação", "Objeto", "Observatório")
                labels.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = formTab == idx,
                        onClick = { formTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, labels.size),
                        modifier = Modifier.testTag("register_segment_$idx"),
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (formTab) {
                        0 -> {
                            FormHeader(Icons.Rounded.NightsStay, "Registrar Nova Observação")
                            OutlinedTextField(obsObjeto, { obsObjeto = it }, label = { Text("Objeto *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_obs_objeto"))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(obsData, { obsData = it }, label = { Text("Data (AAAA-MM-DD)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(obsLocal, { obsLocal = it }, label = { Text("Observatório") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(obsTelescopio, { obsTelescopio = it }, label = { Text("Telescópio") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(obsInstrumento, { obsInstrumento = it }, label = { Text("Instrumento") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(obsFiltros, { obsFiltros = it }, label = { Text("Filtros") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(obsExpS, { obsExpS = it }, label = { Text("Exposição (s)") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(obsHoras, { obsHoras = it }, label = { Text("Tempo total (h)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(obsObservador, { obsObservador = it }, label = { Text("Observador") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(obsProjeto, { obsProjeto = it }, label = { Text("Projeto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(obsNotas, { obsNotas = it }, label = { Text("Notas / Condições do céu") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    if (onAddObservation(obsObjeto, obsData, obsLocal, obsTelescopio, obsInstrumento, obsFiltros, obsExpS, obsHoras, obsObservador, obsProjeto, obsNotas)) {
                                        obsTelescopio = ""
                                        obsInstrumento = ""
                                        obsFiltros = ""
                                        obsExpS = ""
                                        obsHoras = ""
                                        obsNotas = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reg_obs_submit"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Salvar Observação")
                            }
                        }

                        1 -> {
                            FormHeader(Icons.Rounded.Public, "Cadastrar Novo Objeto Celeste")
                            OutlinedTextField(objNome, { objNome = it }, label = { Text("Nome * (ex: 3548 Eurybates)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_obj_nome"))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(objRa, { objRa = it }, label = { Text("RA * (13h34m24s)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(objDec, { objDec = it }, label = { Text("Dec * (-08d19m35s)") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(objTipo, { objTipo = it }, label = { Text("Tipo") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(objMag, { objMag = it }, label = { Text("Magnitude") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(objObs, { objObs = it }, label = { Text("Observatórios observados") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(objLink, { objLink = it }, label = { Text("Link / Fonte") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    if (onAddObject(objNome, objRa, objDec, objTipo, objMag, objObs, objLink)) {
                                        objNome = ""
                                        objRa = ""
                                        objDec = ""
                                        objMag = ""
                                        objObs = ""
                                        objLink = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reg_obj_submit"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Salvar Objeto")
                            }
                        }

                        else -> {
                            FormHeader(Icons.Rounded.LocationOn, "Cadastrar Novo Observatório")
                            OutlinedTextField(siteNome, { siteNome = it }, label = { Text("Nome *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_site_nome"))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(siteLat, { siteLat = it }, label = { Text("Latitude * (graus)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(siteLon, { siteLon = it }, label = { Text("Longitude * (graus)") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(siteAlt, { siteAlt = it }, label = { Text("Altitude (m)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(siteTels, { siteTels = it }, label = { Text("Telescópios disponíveis") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(siteLink, { siteLink = it }, label = { Text("Link / Fonte") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    if (onAddObservatory(siteNome, siteLat, siteLon, siteAlt, siteTels, siteLink)) {
                                        siteNome = ""
                                        siteLat = ""
                                        siteLon = ""
                                        siteAlt = ""
                                        siteTels = ""
                                        siteLink = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reg_site_submit"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Salvar Observatório")
                            }
                        }
                    }
                }
            }
        }

        // CSV Import / Export Card
        item {
            Card(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormHeader(Icons.Rounded.UploadFile, "Importar / Exportar Planilhas (CSV)")
                    Text(
                        text = "Exporte cada aba de Observacoes_Astro.xlsx (ou Google Sheets) em CSV. As colunas auxiliares de resumo (U, V, W / Unnamed) são ignoradas automaticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onImportObjectsCsv,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Objetos", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onImportObservatoriesCsv,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Locais", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onImportObservationsCsv,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Sessões", maxLines = 1)
                        }
                    }
                    Button(
                        onClick = onExportObservationsCsv,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_csv_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("Exportar Observações (CSV)")
                    }
                }
            }
        }

        item {
            AppAttributionFooter(attributionText = strings.attributions.register)
        }
    }
}

@Composable
private fun FormHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
