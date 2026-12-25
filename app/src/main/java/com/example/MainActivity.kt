package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.AstroViewModel
import com.example.ui.LocalAppLanguage
import com.example.ui.LocalAppStrings
import com.example.ui.components.AppBrandingHeader
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ModelsAndCurvesScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ReferencesScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.stringsFor
import com.example.ui.theme.AstroPlanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AstroPlanTheme {
                AstroPlanApp()
            }
        }
    }
}

private enum class CsvImportTarget {
    OBJECTS,
    OBSERVATORIES,
    OBSERVATIONS,
}

private enum class ExcelExportTarget {
    VISIBILITY,
    REFERENCES,
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
    val testTag: String,
)

private val destinations = listOf(
    NavDestination(AppTab.DASHBOARD, R.string.tab_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavDestination(AppTab.CATALOG, R.string.tab_catalog, Icons.Rounded.TableChart, Icons.Outlined.TableChart, "nav_catalog"),
    NavDestination(AppTab.PLANNER, R.string.tab_planner, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_planner"),
    NavDestination(AppTab.MODELS, R.string.tab_models, Icons.Rounded.Link, Icons.Outlined.Link, "nav_models"),
    NavDestination(AppTab.REFERENCES, R.string.tab_references, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_references"),
)

@Composable
fun AstroPlanApp(vm: AstroViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingImportTarget by remember { mutableStateOf(CsvImportTarget.OBSERVATIONS) }
    var pendingExcelTarget by remember { mutableStateOf(ExcelExportTarget.VISIBILITY) }

    LaunchedEffect(Unit) {
        vm.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler returns secondary tabs (including Register) to Dashboard
    BackHandler(enabled = state.activeTab != AppTab.DASHBOARD) {
        vm.selectTab(AppTab.DASHBOARD)
    }

    // Zero-permission SAF document pickers for CSV import/export
    val openCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }
                if (content != null) {
                    when (pendingImportTarget) {
                        CsvImportTarget.OBJECTS -> vm.importCsvObjects(content)
                        CsvImportTarget.OBSERVATORIES -> vm.importCsvObservatories(content)
                        CsvImportTarget.OBSERVATIONS -> vm.importCsvObservations(content)
                    }
                }
            }
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val csvText = vm.buildExportObservationsCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(csvText) }
                }
                snackbarHostState.showSnackbar("CSV exportado com sucesso!")
            }
        }
    }

    val createExcelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val xlsxBytes = withContext(Dispatchers.Default) {
                    when (pendingExcelTarget) {
                        ExcelExportTarget.VISIBILITY -> vm.buildVisibilityExcelBytes()
                        ExcelExportTarget.REFERENCES -> vm.buildReferencesExcelBytes()
                    }
                }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(xlsxBytes) }
                }
                snackbarHostState.showSnackbar("Planilha Excel (.xlsx) exportada com sucesso!")
            }
        }
    }

    val triggerImport: (CsvImportTarget) -> Unit = { target ->
        pendingImportTarget = target
        openCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
    }

    val triggerExcelExport: (ExcelExportTarget, String) -> Unit = { target, filename ->
        pendingExcelTarget = target
        createExcelLauncher.launch(filename)
    }

    val strings = remember(state.language) { stringsFor(state.language) }
    val registerTabLabel = stringResource(R.string.tab_register)
    val localizedNavLabel: (AppTab) -> String = { tab ->
        when (tab) {
            AppTab.DASHBOARD -> strings.tabDashboard
            AppTab.CATALOG -> strings.tabCatalog
            AppTab.PLANNER -> strings.tabPlanner
            AppTab.MODELS -> strings.tabLinks
            AppTab.REFERENCES -> strings.tabArticles
            AppTab.REGISTER -> registerTabLabel
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides state.language,
        LocalAppStrings provides strings,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            destinations.forEach { dest ->
                                val selected = state.activeTab == dest.tab
                                val label = localizedNavLabel(dest.tab)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.iconSelected else dest.iconUnselected,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            destinations.forEach { dest ->
                                val selected = state.activeTab == dest.tab
                                val label = localizedNavLabel(dest.tab)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.iconSelected else dest.iconUnselected,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        // Persistent top branding header with both logos, full ORION title, authorship, and PT/EN/ES switcher
                        AppBrandingHeader(onSelectLanguage = vm::setLanguage)

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (state.activeTab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    stats = state.stats,
                                    onGoToPlanner = { vm.selectTab(AppTab.PLANNER) },
                                    onGoToRegister = { vm.selectTab(AppTab.REGISTER) },
                                    onGoToOrion = { vm.openOrionAcknowledgements() },
                                    onImportCsvClick = { triggerImport(CsvImportTarget.OBSERVATIONS) },
                                )
                                AppTab.CATALOG -> CatalogScreen(
                                    objects = state.objects,
                                    observatories = state.observatories,
                                    observations = state.observations,
                                    onPlanObject = { vm.planVisibilityForObject(it) },
                                    onDeleteObservation = { vm.deleteObservation(it) },
                                )
                                AppTab.PLANNER -> PlannerScreen(
                                    state = state.planner,
                                    objects = state.objects,
                                    observatories = state.observatories,
                                    onUpdatePlanner = vm::updatePlanner,
                                    onCalculate = vm::calculateVisibility,
                                    onSelectChartObservatory = vm::selectChartObservatory,
                                    onSearchSbdb = { vm.searchSbdb() },
                                    onFetchHorizons = vm::fetchHorizonsForSbdb,
                                    onSaveSbdbToCatalog = vm::saveSbdbToCatalog,
                                    onExportExcel = { triggerExcelExport(ExcelExportTarget.VISIBILITY, "visibilidade_astroplan.xlsx") },
                                )
                                AppTab.MODELS -> ModelsAndCurvesScreen()
                                AppTab.REFERENCES -> ReferencesScreen(
                                    state = state.research,
                                    objects = state.objects,
                                    selectedSegment = state.articlesInitialSegment,
                                    onSelectSegment = vm::setArticlesSegment,
                                    groupArticles = state.groupArticles,
                                    activeUserEmail = state.activeUserEmail,
                                    onSetActiveEmail = vm::setActiveUserEmail,
                                    onAddGroupArticle = vm::addGroupArticle,
                                    onUpdateGroupArticleLinks = vm::updateGroupArticleLinks,
                                    onAddEmailToArticle = vm::addEmailToArticle,
                                    onRemoveEmailFromArticle = vm::removeEmailFromArticle,
                                    onDeleteGroupArticle = vm::deleteGroupArticle,
                                    onQueryChange = vm::updateResearchQuery,
                                    onStrictToggle = vm::updateStrictRefTitleMatch,
                                    onSearchReferences = vm::searchReferences,
                                    onExportExcel = { triggerExcelExport(ExcelExportTarget.REFERENCES, "referencias_artigos.xlsx") },
                                )
                                AppTab.REGISTER -> RegisterScreen(
                                    objects = state.objects,
                                    observatories = state.observatories,
                                    onAddObject = vm::addObject,
                                    onAddObservatory = vm::addObservatory,
                                    onAddObservation = vm::addObservation,
                                    onImportObjectsCsv = { triggerImport(CsvImportTarget.OBJECTS) },
                                    onImportObservatoriesCsv = { triggerImport(CsvImportTarget.OBSERVATORIES) },
                                    onImportObservationsCsv = { triggerImport(CsvImportTarget.OBSERVATIONS) },
                                    onExportObservationsCsv = { createCsvLauncher.launch("observacoes_astroplan.csv") },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
