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
import com.example.data.CsvHelper
import com.example.data.Observation
import com.example.data.Observatory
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
    DASHBOARD(0),
    CATALOG(1),
    PLANNER(2),
    REGISTER(3),
}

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
    val activeTab: AppTab = AppTab.DASHBOARD,
    val objects: List<AstroObject> = emptyList(),
    val observatories: List<Observatory> = emptyList(),
    val observations: List<Observation> = emptyList(),
    val stats: DashboardStats = DashboardStats(),
    val planner: PlannerState = PlannerState(),
)

class AstroViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AstroDatabase.getInstance(application)
    private val repository = AstroRepository(db.objectDao(), db.observatoryDao(), db.observationDao())

    private val _activeTab = MutableStateFlow(AppTab.DASHBOARD)
    private val _planner = MutableStateFlow(PlannerState())
    private val _snackbar = MutableSharedFlow<String>()
    val snackbar = _snackbar.asSharedFlow()

    val objects: StateFlow<List<AstroObject>> = repository.objects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val observatories: StateFlow<List<Observatory>> = repository.observatories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val observations: StateFlow<List<Observation>> = repository.observations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<MainUiState> = combine(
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
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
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
        _activeTab.value = AppTab.PLANNER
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
