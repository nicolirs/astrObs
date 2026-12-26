package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.astronomy.AstronomyEngine
import com.example.astronomy.CoordParseResult
import com.example.astronomy.DateYmd
import com.example.astronomy.ObjectVisibilityResult
import com.example.astronomy.ObservatoryVisibilityResult
import com.example.data.AstroDatabase
import com.example.data.AstroObject
import com.example.data.AstroRepository
import com.example.data.AstroResearchClient
import com.example.data.CsvHelper
import com.example.data.ExcelExporter
import com.example.data.GroupArticle
import com.example.data.HorizonsEphemerisPoint
import com.example.data.JplAstroClient
import com.example.data.JplResult
import com.example.data.LiteratureReference
import com.example.data.Observation
import com.example.data.Observatory
import com.example.data.SbdbBodyInfo
import com.example.data.VisibilityExportRow
import com.example.data.allowedEmailsList
import com.example.ui.components.AppBranding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val index: Int) {
    HOME(0),
    COMETS(1),
    ASTEROIDS(2),
    ORION(3),
}

enum class OrionSubTab(val index: Int) {
    DASHBOARD(0),
    CATALOG(1),
    PLANNER(2),
    MODELS(3),
    REFERENCES(4),
    TEAM(5),
    REGISTER(6),
}

data class ResearchState(
    val targetQuery: String = "3548 Eurybates",
    val isLoadingRefs: Boolean = false,
    val strictRefTitleMatch: Boolean = true,
    val hasSearchedRefs: Boolean = false,
    val references: List<LiteratureReference> = emptyList(),
    val refsError: String? = null,
)

enum class PlannerMode {
    BY_OBJECT,
    BY_OBSERVATORY,
}

data class PlannerState(
    val mode: PlannerMode = PlannerMode.BY_OBJECT,
    val selectedObjectName: String = "",
    val useManualCoords: Boolean = false,
    val manualLabel: String = "Alvo Manual",
    val manualRa: String = "13h34m24.23s",
    val manualDec: String = "-08d19m34.99s",
    val startDateText: String = DateYmd.todayUtc().formatIso(),
    val endDateText: String = DateYmd.todayUtc().plusDays(14).formatIso(),
    val minElevationDeg: Float = 30f,
    val selectedObservatoryId: Long? = null,
    val selectedChartObservatoryId: Long? = null,
    val objectResults: List<ObservatoryVisibilityResult> = emptyList(),
    val observatoryResults: List<ObjectVisibilityResult> = emptyList(),
    val errorMessage: String? = null,
    val hasCalculated: Boolean = false,
    val isCalculating: Boolean = false,
    val targetLabelComputed: String = "",
    val targetMagnitudeComputed: Double? = null,
    // NASA/JPL Small-Body Database Lookup & Horizons
    val sbdbQuery: String = "",
    val isSearchingSbdb: Boolean = false,
    val sbdbInfo: SbdbBodyInfo? = null,
    val sbdbError: String? = null,
    val horizonsPoints: List<HorizonsEphemerisPoint> = emptyList(),
    val isFetchingHorizons: Boolean = false,
)

data class DashboardStats(
    val totalObservations: Int = 0,
    val uniqueObjects: Int = 0,
    val totalCatalogObjects: Int = 0,
    val totalObservatories: Int = 0,
    val totalHours: Double = 0.0,
    val totalExposureSeconds: Double = 0.0,
    val topObjects: List<Pair<String, Int>> = emptyList(),
    val byObservatory: List<Pair<String, Int>> = emptyList(),
    val byYear: List<Pair<String, Int>> = emptyList(),
)

data class MainUiState(
    val activeTab: AppTab = AppTab.HOME,
    val activeOrionSubTab: OrionSubTab = OrionSubTab.DASHBOARD,
    val language: AppLanguage = AppLanguage.PT,
    val articlesInitialSegment: Int = 0,
    val objects: List<AstroObject> = emptyList(),
    val observatories: List<Observatory> = emptyList(),
    val observations: List<Observation> = emptyList(),
    val groupArticles: List<GroupArticle> = emptyList(),
    val activeUserEmail: String = "",
    val stats: DashboardStats = DashboardStats(),
    val planner: PlannerState = PlannerState(),
    val research: ResearchState = ResearchState(),
)

class AstroViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AstroDatabase.getInstance(application)
    private val repository = AstroRepository(
        db.objectDao(),
        db.observatoryDao(),
        db.observationDao(),
        db.groupArticleDao(),
    )

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _orionSubTab = MutableStateFlow(OrionSubTab.DASHBOARD)
    private val _language = MutableStateFlow(AppLanguage.PT)
    private val _articlesSegment = MutableStateFlow(0)
    private val _planner = MutableStateFlow(PlannerState())
    private val _research = MutableStateFlow(ResearchState())
    private val _activeUserEmail = MutableStateFlow("")
    private val _snackbar = MutableSharedFlow<String>()
    val snackbar = _snackbar.asSharedFlow()

    val objects: StateFlow<List<AstroObject>> = repository.objects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val observatories: StateFlow<List<Observatory>> = repository.observatories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val observations: StateFlow<List<Observation>> = repository.observations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupArticles: StateFlow<List<GroupArticle>> = repository.groupArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _baseData = combine(
        _activeTab,
        objects,
        observatories,
        observations,
        _planner,
    ) { tab, objs, sites, logs, planner ->
        val syncedPlanner = planner.copy(
            selectedObjectName = planner.selectedObjectName.ifBlank { objs.firstOrNull()?.nome.orEmpty() },
            selectedObservatoryId = planner.selectedObservatoryId ?: sites.firstOrNull()?.idObservatorio,
        )
        MainUiState(
            activeTab = tab,
            objects = objs,
            observatories = sites,
            observations = logs,
            stats = computeStats(objs, sites, logs),
            planner = syncedPlanner,
        )
    }

    private data class MetaState(
        val language: AppLanguage,
        val articlesSegment: Int,
        val activeUserEmail: String,
        val orionSubTab: OrionSubTab,
    )

    private val _metaFlow = combine(_language, _articlesSegment, _activeUserEmail, _orionSubTab) { lang, seg, email, subTab ->
        MetaState(lang, seg, email, subTab)
    }

    val uiState: StateFlow<MainUiState> = combine(
        _baseData,
        _research,
        groupArticles,
        _metaFlow,
    ) { base, research, articles, meta ->
        base.copy(
            language = meta.language,
            articlesInitialSegment = meta.articlesSegment,
            activeUserEmail = meta.activeUserEmail,
            activeOrionSubTab = meta.orionSubTab,
            research = research,
            groupArticles = articles,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectOrionSubTab(subTab: OrionSubTab) {
        _orionSubTab.value = subTab
        _activeTab.value = AppTab.ORION
    }

    fun setLanguage(language: AppLanguage) {
        _language.value = language
    }

    fun setArticlesSegment(segment: Int) {
        _articlesSegment.value = segment
    }

    fun openOrionAcknowledgements() {
        _orionSubTab.value = OrionSubTab.TEAM
        _activeTab.value = AppTab.ORION
    }

    fun planVisibilityForObject(obj: AstroObject) {
        _planner.update {
            it.copy(
                mode = PlannerMode.BY_OBJECT,
                useManualCoords = false,
                selectedObjectName = obj.nome,
                manualRa = obj.ra,
                manualDec = obj.dec,
                errorMessage = null,
            )
        }
        _orionSubTab.value = OrionSubTab.PLANNER
        _activeTab.value = AppTab.ORION
        calculateVisibility()
    }

    fun updatePlanner(transform: (PlannerState) -> PlannerState) {
        _planner.update { transform(it).copy(errorMessage = null) }
    }

    fun calculateVisibility() {
        val currentObjs = objects.value
        val currentSites = observatories.value
        val p = _planner.value

        val startDate = DateYmd.parse(p.startDateText)
        val endDate = DateYmd.parse(p.endDateText)
        if (startDate == null || endDate == null) {
            _planner.update { it.copy(errorMessage = "Use datas válidas no formato AAAA-MM-DD ou DD/MM/AAAA.") }
            return
        }
        if (endDate < startDate) {
            _planner.update { it.copy(errorMessage = "A data final deve ser igual ou posterior à data inicial.") }
            return
        }
        if (currentSites.isEmpty()) {
            _planner.update { it.copy(errorMessage = "Cadastre ao menos um observatório antes de calcular.") }
            return
        }

        _planner.update { it.copy(isCalculating = true, errorMessage = null) }

        viewModelScope.launch {
            if (p.mode == PlannerMode.BY_OBJECT) {
                val chosenObj = currentObjs.find { it.nome == p.selectedObjectName } ?: currentObjs.firstOrNull()
                val ra = if (p.useManualCoords || chosenObj == null) p.manualRa else chosenObj.ra
                val dec = if (p.useManualCoords || chosenObj == null) p.manualDec else chosenObj.dec
                val label = if (p.useManualCoords || chosenObj == null) {
                    p.manualLabel.ifBlank { "Coordenadas Manuais" }
                } else {
                    chosenObj.nome
                }

                when (val parsed = AstronomyEngine.parseCoordinates(ra, dec)) {
                    is CoordParseResult.Error -> {
                        _planner.update {
                            it.copy(
                                isCalculating = false,
                                hasCalculated = false,
                                errorMessage = parsed.message,
                            )
                        }
                    }
                    is CoordParseResult.Success -> {
                        val results = withContext(Dispatchers.Default) {
                            AstronomyEngine.analyzeObjectAcrossObservatories(
                                coord = parsed.coord,
                                observatories = currentSites,
                                startDate = startDate,
                                endDate = endDate,
                                minElevationDeg = p.minElevationDeg.toDouble(),
                            )
                        }
                        _planner.update {
                            it.copy(
                                isCalculating = false,
                                hasCalculated = true,
                                targetLabelComputed = label,
                                targetMagnitudeComputed = if (p.useManualCoords) null else chosenObj?.magnitude,
                                objectResults = results,
                                selectedChartObservatoryId = results.firstOrNull()?.observatory?.idObservatorio,
                                errorMessage = null,
                            )
                        }
                    }
                }
            } else {
                val site = currentSites.find { it.idObservatorio == p.selectedObservatoryId } ?: currentSites.first()
                val results = withContext(Dispatchers.Default) {
                    AstronomyEngine.analyzeCatalogForObservatory(
                        objects = currentObjs,
                        observatory = site,
                        startDate = startDate,
                        endDate = endDate,
                        minElevationDeg = p.minElevationDeg.toDouble(),
                    )
                }
                _planner.update {
                    it.copy(
                        isCalculating = false,
                        hasCalculated = true,
                        targetLabelComputed = site.nome,
                        observatoryResults = results,
                        errorMessage = null,
                    )
                }
            }
        }
    }

    fun selectChartObservatory(observatoryId: Long) {
        _planner.update { it.copy(selectedChartObservatoryId = observatoryId) }
    }

    fun searchSbdb(query: String? = null) {
        val q = (query ?: _planner.value.sbdbQuery).trim()
        if (q.isEmpty()) {
            _planner.update { it.copy(sbdbError = "Digite um nome ou número (ex: 3548 ou 433 Eros).") }
            return
        }
        _planner.update { it.copy(sbdbQuery = q, isSearchingSbdb = true, sbdbError = null, sbdbInfo = null, horizonsPoints = emptyList()) }
        viewModelScope.launch {
            when (val res = JplAstroClient.lookupSmallBody(q)) {
                is JplResult.Success -> {
                    _planner.update {
                        it.copy(
                            isSearchingSbdb = false,
                            sbdbInfo = res.data,
                            sbdbError = null,
                            manualLabel = res.data.fullName,
                        )
                    }
                    emitMessage("Dados carregados do JPL SBDB para ${res.data.fullName}.")
                }
                is JplResult.Error -> {
                    _planner.update { it.copy(isSearchingSbdb = false, sbdbError = res.message) }
                }
            }
        }
    }

    fun fetchHorizonsForSbdb() {
        val p = _planner.value
        val cmd = p.sbdbInfo?.designation ?: p.sbdbQuery.trim()
        if (cmd.isEmpty()) {
            _planner.update { it.copy(sbdbError = "Consulte um objeto no SBDB primeiro.") }
            return
        }
        val site = observatories.value.find { it.idObservatorio == p.selectedChartObservatoryId }
            ?: observatories.value.find { it.idObservatorio == p.selectedObservatoryId }
            ?: observatories.value.firstOrNull()
        if (site == null) {
            _planner.update { it.copy(sbdbError = "Cadastre ao menos um observatório.") }
            return
        }
        val startDate = DateYmd.parse(p.startDateText) ?: DateYmd.todayUtc()
        val endDate = DateYmd.parse(p.endDateText) ?: startDate.plusDays(7)
        _planner.update { it.copy(isFetchingHorizons = true, sbdbError = null) }
        viewModelScope.launch {
            when (
                val res = JplAstroClient.fetchHorizonsEphemeris(
                    command = cmd,
                    latDeg = site.latitude,
                    lonDeg = site.longitude,
                    altM = site.altitudeM,
                    startDateIso = startDate.formatIso(),
                    stopDateIso = endDate.formatIso(),
                )
            ) {
                is JplResult.Success -> {
                    val firstPt = res.data.first()
                    _planner.update {
                        it.copy(
                            isFetchingHorizons = false,
                            horizonsPoints = res.data,
                            useManualCoords = true,
                            mode = PlannerMode.BY_OBJECT,
                            manualLabel = it.sbdbInfo?.fullName ?: cmd,
                            manualRa = firstPt.raStr,
                            manualDec = firstPt.decStr,
                            targetMagnitudeComputed = firstPt.apparentMag ?: it.targetMagnitudeComputed,
                        )
                    }
                    emitMessage("${res.data.size} efemérides carregadas do JPL Horizons (${site.nome})!")
                    calculateVisibility()
                }
                is JplResult.Error -> {
                    _planner.update { it.copy(isFetchingHorizons = false, sbdbError = res.message) }
                }
            }
        }
    }

    fun saveSbdbToCatalog() {
        val info = _planner.value.sbdbInfo ?: return
        val firstPt = _planner.value.horizonsPoints.firstOrNull()
        viewModelScope.launch {
            repository.addObject(
                AstroObject(
                    nome = info.fullName,
                    ra = firstPt?.raStr ?: _planner.value.manualRa,
                    dec = firstPt?.decStr ?: _planner.value.manualDec,
                    tipo = info.orbitClass,
                    magnitude = firstPt?.apparentMag ?: info.absoluteMagnitudeH,
                    observatoriosObservados = "",
                    linkFonte = info.lookupUrl,
                    tempoTotalObsH = 0.0,
                )
            )
            emitMessage("\"${info.fullName}\" salvo no catálogo!")
        }
    }

    fun buildVisibilityExcelBytes(): ByteArray {
        val p = _planner.value
        val rows = mutableListOf<VisibilityExportRow>()

        // Prefer Horizons ephemerides when available for the target
        if (p.mode == PlannerMode.BY_OBJECT && p.horizonsPoints.isNotEmpty()) {
            val activeSite = observatories.value.find { it.idObservatorio == p.selectedChartObservatoryId }
                ?: observatories.value.firstOrNull()
            val siteName = activeSite?.nome ?: "Não informado"
            val objName = p.sbdbInfo?.fullName ?: p.targetLabelComputed.ifBlank { p.manualLabel }
            p.horizonsPoints.forEach { pt ->
                val elev = pt.elevationDeg
                val st = when {
                    elev == null -> "Não informado"
                    elev >= p.minElevationDeg + 5.0 -> "Visível"
                    elev >= p.minElevationDeg -> "Parcial"
                    else -> "Não visível"
                }
                rows.add(
                    VisibilityExportRow(
                        data = pt.dateUtc,
                        elevacaoGraus = elev,
                        magnitudeAparente = pt.apparentMag,
                        objeto = objName,
                        observatorio = siteName,
                        airmass = elev?.let { AstronomyEngine.computeAirmass(it) },
                        horarioPico = "UT (Horizons)",
                        status = st,
                        fonte = "JPL Horizons",
                    )
                )
            }
        } else if (p.mode == PlannerMode.BY_OBJECT) {
            val objName = p.targetLabelComputed.ifBlank { p.selectedObjectName }
            val fallbackMag = p.targetMagnitudeComputed ?: p.sbdbInfo?.absoluteMagnitudeH
            p.objectResults.forEach { siteRes ->
                siteRes.nightlySummaries.forEach { ns ->
                    rows.add(
                        VisibilityExportRow(
                            data = ns.date.formatBr(),
                            elevacaoGraus = ns.maxAltitudeDeg,
                            magnitudeAparente = fallbackMag,
                            objeto = objName,
                            observatorio = siteRes.observatory.nome,
                            airmass = ns.minAirmass,
                            horarioPico = AstronomyEngine.formatLocalHour(ns.peakHourLocal),
                            status = ns.status.label,
                            fonte = "Cálculo Local",
                        )
                    )
                }
            }
        } else {
            val siteName = p.targetLabelComputed
            p.observatoryResults.forEach { objRes ->
                objRes.nightlySummaries.forEach { ns ->
                    rows.add(
                        VisibilityExportRow(
                            data = ns.date.formatBr(),
                            elevacaoGraus = ns.maxAltitudeDeg,
                            magnitudeAparente = objRes.astroObject.magnitude,
                            objeto = objRes.astroObject.nome,
                            observatorio = siteName,
                            airmass = ns.minAirmass,
                            horarioPico = AstronomyEngine.formatLocalHour(ns.peakHourLocal),
                            status = ns.status.label,
                            fonte = "Cálculo Local",
                        )
                    )
                }
            }
        }

        return ExcelExporter.buildVisibilityWorkbook(rows)
    }

    // ---- Referências (OpenAlex / arXiv) & Artigos do Grupo ----
    fun updateResearchQuery(q: String) {
        _research.update { it.copy(targetQuery = q, refsError = null) }
    }

    fun updateStrictRefTitleMatch(strict: Boolean) {
        _research.update { it.copy(strictRefTitleMatch = strict) }
    }

    fun searchReferences() {
        val q = _research.value.targetQuery.trim()
        val strict = _research.value.strictRefTitleMatch
        _research.update { it.copy(isLoadingRefs = true, refsError = null, hasSearchedRefs = true, references = emptyList()) }
        viewModelScope.launch {
            when (val res = AstroResearchClient.searchReferencesInTitle(q, strict)) {
                is JplResult.Success -> _research.update { it.copy(isLoadingRefs = false, references = res.data) }
                is JplResult.Error -> _research.update { it.copy(isLoadingRefs = false, refsError = res.message) }
            }
        }
    }

    fun buildReferencesExcelBytes(): ByteArray {
        val refs = _research.value.references
        val headers = listOf("Título", "Autores", "Ano", "Periódico", "Citações", "Fonte", "DOI / Link")
        val rows = refs.map {
            listOf(it.title, it.authors, it.year?.toString().orEmpty(), it.venue, it.citedByCount?.toString().orEmpty(), it.source, it.doiOrUrl)
        }
        return ExcelExporter.buildGenericWorkbook("Referencias", headers, rows)
    }

    fun setActiveUserEmail(email: String) {
        _activeUserEmail.value = email.trim().lowercase()
    }

    private fun isAdmin(): Boolean =
        _activeUserEmail.value.trim().equals(AppBranding.ADMIN_EMAIL, ignoreCase = true)

    fun addGroupArticle(title: String, targetNote: String, overleafUrl: String, driveUrl: String, notes: String): Boolean {
        if (!isAdmin()) {
            emitMessage("Apenas ${AppBranding.ADMIN_EMAIL} pode adicionar ou editar artigos.")
            return false
        }
        if (title.isBlank()) {
            emitMessage("Informe o título do artigo.")
            return false
        }
        viewModelScope.launch {
            repository.addGroupArticle(
                GroupArticle(
                    title = title.trim(),
                    targetCollaboratorsNote = targetNote.trim().ifBlank { "Compartilhamento restrito" },
                    overleafUrl = overleafUrl.trim(),
                    driveUrl = driveUrl.trim(),
                    allowedEmailsCsv = AppBranding.ADMIN_EMAIL,
                    notes = notes.trim(),
                )
            )
            emitMessage("Artigo \"$title\" criado!")
        }
        return true
    }

    fun updateGroupArticleLinks(article: GroupArticle, overleafUrl: String, driveUrl: String, notes: String) {
        if (!isAdmin()) {
            emitMessage("Apenas ${AppBranding.ADMIN_EMAIL} pode alterar links.")
            return
        }
        viewModelScope.launch {
            repository.updateGroupArticle(
                article.copy(
                    overleafUrl = overleafUrl.trim(),
                    driveUrl = driveUrl.trim(),
                    notes = notes.trim(),
                )
            )
            emitMessage("Links de \"${article.title}\" atualizados!")
        }
    }

    fun addEmailToArticle(article: GroupArticle, newEmail: String) {
        if (!isAdmin()) {
            emitMessage("Apenas ${AppBranding.ADMIN_EMAIL} pode liberar acessos.")
            return
        }
        val clean = newEmail.trim().lowercase()
        if (clean.isEmpty() || !clean.contains("@") || !clean.contains(".")) {
            emitMessage("Informe um e-mail válido.")
            return
        }
        val current = article.allowedEmailsList().toMutableList()
        if (clean in current) {
            emitMessage("Este e-mail já tem acesso a \"${article.title}\".")
            return
        }
        current.add(clean)
        viewModelScope.launch {
            repository.updateGroupArticle(article.copy(allowedEmailsCsv = current.joinToString(",")))
            emitMessage("Acesso liberado para $clean.")
        }
    }

    fun removeEmailFromArticle(article: GroupArticle, emailToRemove: String) {
        if (!isAdmin()) {
            emitMessage("Apenas ${AppBranding.ADMIN_EMAIL} pode remover acessos.")
            return
        }
        val clean = emailToRemove.trim().lowercase()
        if (clean == AppBranding.ADMIN_EMAIL.lowercase()) {
            emitMessage("A administradora principal não pode ser removida.")
            return
        }
        val updated = article.allowedEmailsList().filterNot { it == clean }
        viewModelScope.launch {
            repository.updateGroupArticle(article.copy(allowedEmailsCsv = updated.joinToString(",")))
            emitMessage("Acesso removido de $clean.")
        }
    }

    fun deleteGroupArticle(article: GroupArticle) {
        if (!isAdmin()) {
            emitMessage("Apenas ${AppBranding.ADMIN_EMAIL} pode remover artigos.")
            return
        }
        viewModelScope.launch {
            repository.deleteGroupArticle(article)
            emitMessage("Artigo \"${article.title}\" removido.")
        }
    }

    fun addObject(
        nome: String,
        ra: String,
        dec: String,
        tipo: String,
        magnitudeText: String,
        observatorios: String,
        linkFonte: String,
    ): Boolean {
        if (nome.isBlank()) {
            emitMessage("Informe o nome do objeto.")
            return false
        }
        val parseCheck = AstronomyEngine.parseCoordinates(ra, dec)
        if (parseCheck is CoordParseResult.Error) {
            emitMessage(parseCheck.message)
            return false
        }
        val mag = magnitudeText.trim().replace(",", ".").toDoubleOrNull()
        viewModelScope.launch {
            repository.addObject(
                AstroObject(
                    nome = nome.trim(),
                    ra = ra.trim(),
                    dec = dec.trim(),
                    tipo = tipo.trim().ifBlank { "Não informado" },
                    magnitude = mag,
                    observatoriosObservados = observatorios.trim(),
                    linkFonte = linkFonte.trim(),
                    tempoTotalObsH = 0.0,
                )
            )
            emitMessage("Objeto \"$nome\" cadastrado com sucesso.")
        }
        return true
    }

    fun addObservatory(
        nome: String,
        latText: String,
        lonText: String,
        altText: String,
        telescopios: String,
        linkFonte: String,
    ): Boolean {
        if (nome.isBlank()) {
            emitMessage("Informe o nome do observatório.")
            return false
        }
        val lat = latText.trim().replace(",", ".").toDoubleOrNull()
        val lon = lonText.trim().replace(",", ".").toDoubleOrNull()
        if (lat == null || lat !in -90.0..90.0) {
            emitMessage("Latitude inválida (use graus decimais entre -90 e +90).")
            return false
        }
        if (lon == null || lon !in -180.0..180.0) {
            emitMessage("Longitude inválida (use graus decimais entre -180 e +180).")
            return false
        }
        val alt = altText.trim().replace(",", ".").toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.addObservatory(
                Observatory(
                    nome = nome.trim(),
                    latitude = lat,
                    longitude = lon,
                    altitudeM = alt,
                    telescopios = telescopios.trim(),
                    linkFonte = linkFonte.trim(),
                )
            )
            emitMessage("Observatório \"$nome\" cadastrado com sucesso.")
        }
        return true
    }

    fun addObservation(
        objeto: String,
        dataObs: String,
        observatorio: String,
        telescopio: String,
        instrumento: String,
        filtros: String,
        tempoExposicaoText: String,
        tempoHorasText: String,
        observador: String,
        projeto: String,
        notas: String,
    ): Boolean {
        if (objeto.isBlank()) {
            emitMessage("Informe ou selecione o objeto observado.")
            return false
        }
        val date = DateYmd.parse(dataObs)
        val expSec = tempoExposicaoText.trim().replace(",", ".").toDoubleOrNull()
        val hours = tempoHorasText.trim().replace(",", ".").toDoubleOrNull()
            ?: expSec?.let { it / 3600.0 }
        viewModelScope.launch {
            repository.addObservation(
                Observation(
                    objeto = objeto.trim(),
                    dataObs = dataObs.trim().ifBlank { DateYmd.todayUtc().formatIso() },
                    observatorio = observatorio.trim(),
                    telescopio = telescopio.trim(),
                    instrumento = instrumento.trim(),
                    filtros = filtros.trim(),
                    tempoExposicaoS = expSec,
                    observador = observador.trim(),
                    notas = notas.trim(),
                    dia = date?.day,
                    mes = date?.month,
                    ano = date?.year,
                    projeto = projeto.trim(),
                    linkObservatorio = "",
                    linkFonte = "",
                    periodoObservado = date?.let { "${it.year}" }.orEmpty(),
                    tempoObservadoH = hours,
                )
            )
            emitMessage("Observação de \"$objeto\" registrada.")
        }
        return true
    }

    fun deleteObservation(obs: Observation) {
        viewModelScope.launch {
            repository.deleteObservation(obs)
            emitMessage("Observação removida.")
        }
    }

    fun importCsvObservations(csvContent: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.Default) {
                CsvHelper.parseObservations(csvContent)
            }
            if (parsed.isEmpty()) {
                emitMessage("Nenhuma observação válida encontrada no CSV (verifique a coluna 'objeto').")
            } else {
                repository.importObservations(parsed)
                emitMessage("${parsed.size} observações importadas com sucesso!")
            }
        }
    }

    fun importCsvObjects(csvContent: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.Default) {
                CsvHelper.parseObjects(csvContent)
            }
            if (parsed.isEmpty()) {
                emitMessage("Nenhum objeto válido encontrado no CSV (verifique a coluna 'nome').")
            } else {
                repository.importObjects(parsed)
                emitMessage("${parsed.size} objetos importados com sucesso!")
            }
        }
    }

    fun importCsvObservatories(csvContent: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.Default) {
                CsvHelper.parseObservatories(csvContent)
            }
            if (parsed.isEmpty()) {
                emitMessage("Nenhum observatório válido encontrado no CSV.")
            } else {
                repository.importObservatories(parsed)
                emitMessage("${parsed.size} observatórios importados com sucesso!")
            }
        }
    }

    fun buildExportObservationsCsv(): String = CsvHelper.exportObservationsCsv(observations.value)

    private fun emitMessage(msg: String) {
        viewModelScope.launch { _snackbar.emit(msg) }
    }

    private fun computeStats(
        objs: List<AstroObject>,
        sites: List<Observatory>,
        logs: List<Observation>,
    ): DashboardStats {
        val uniqueObjNames = logs.map { it.objeto.trim() }.filter { it.isNotEmpty() }.toSet()
        val totalHoursFromLogs = logs.sumOf { it.tempoObservadoH ?: 0.0 }
        val totalHoursFromCatalog = objs.sumOf { it.tempoTotalObsH }
        val totalExposure = logs.sumOf { it.tempoExposicaoS ?: 0.0 }

        val topObjects = logs
            .groupingBy { it.objeto.trim().ifEmpty { "Não informado" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(6)
            .map { it.key to it.value }

        val bySite = logs
            .groupingBy { it.observatorio.trim().ifEmpty { "Não informado" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val byYear = logs
            .groupingBy { it.ano?.toString() ?: "S/D" }
            .eachCount()
            .entries
            .sortedBy { it.key }
            .map { it.key to it.value }

        return DashboardStats(
            totalObservations = logs.size,
            uniqueObjects = if (uniqueObjNames.isNotEmpty()) uniqueObjNames.size else objs.size,
            totalCatalogObjects = objs.size,
            totalObservatories = sites.size,
            totalHours = if (totalHoursFromLogs > 0.0) totalHoursFromLogs else totalHoursFromCatalog,
            totalExposureSeconds = totalExposure,
            topObjects = topObjects,
            byObservatory = bySite,
            byYear = byYear,
        )
    }
}
