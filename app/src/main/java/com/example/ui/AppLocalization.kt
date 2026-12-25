package com.example.ui

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val label: String, val shortLabel: String) {
    PT("pt", "Português", "PT"),
    EN("en", "English", "EN"),
    ES("es", "Español", "ES"),
}

data class TabAttributionTexts(
    val dashboard: String,
    val catalog: String,
    val planner: String,
    val links: String,
    val articles: String,
    val register: String,
    val acknowledgments: String,
)

data class AppStrings(
    val groupFullTitle: String,
    val authorshipLabel: String,
    val activeSourceTemplate: String,
    val tabDashboard: String,
    val tabCatalog: String,
    val tabPlanner: String,
    val tabLinks: String,
    val tabArticles: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val catalogTitle: String,
    val plannerTitle: String,
    val linksTitle: String,
    val articlesTitle: String,
    val segGroupArticles: String,
    val segPublications: String,
    val segOrionTeam: String,
    val ackTitle: String,
    val ackSubtitle: String,
    val ackMessage: String,
    val ackSearchHint: String,
    val ackMembersHeading: String,
    val ackPubsHeading: String,
    val ackPendingNotice: String,
    val ackColCited: String,
    val ackColInstitution: String,
    val ackLattesBtn: String,
    val ackLattesPending: String,
    val ackButtonDashboard: String,
    val attributions: TabAttributionTexts,
)

private val PT_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Autoria",
    activeSourceTemplate = "Fonte ativa: Banco local (Observacoes_Astro.xlsx) • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.",
    tabDashboard = "Painel",
    tabCatalog = "Catálogo",
    tabPlanner = "Planejar",
    tabLinks = "Links",
    tabArticles = "Artigos",
    heroTitle = "Observações Astronômicas",
    heroSubtitle = "Catálogo, histórico e visibilidade celeste",
    catalogTitle = "Catálogo & Histórico",
    plannerTitle = "Planejador de Visibilidade",
    linksTitle = "DAMIT & ALCDEF — Links",
    articlesTitle = "Artigos & Grupo ORION",
    segGroupArticles = "Artigos",
    segPublications = "Publicações",
    segOrionTeam = "ORION",
    ackTitle = "Agradecimentos & Grupo ORION",
    ackSubtitle = "Reconhecimento a quem torna cada observação, modelo e publicação possível.",
    ackMessage = "Agradecemos profundamente a todos os colaboradores, astrônomos, pesquisadores, professores, astrônomos amadores, alunos e cientistas que contribuem com observações, análises, modelagens, discussões e apoio científico nas pesquisas do Grupo ORION.",
    ackSearchHint = "Filtrar por nome, citação ou instituição...",
    ackMembersHeading = "Membros e Colaboradores do Grupo ORION",
    ackPubsHeading = "Publicações de Referência do Grupo ORION",
    ackPendingNotice = "Alguns links de Currículo Lattes e instituições ainda estão marcados como \"A confirmar\" para evitar dados incorretos. Envie as informações faltantes para completarmos a lista.",
    ackColCited = "Como é citado",
    ackColInstitution = "Instituição",
    ackLattesBtn = "Abrir Currículo Lattes",
    ackLattesPending = "Lattes a confirmar",
    ackButtonDashboard = "Grupo ORION",
    attributions = TabAttributionTexts(
        dashboard = "Registros observacionais e catálogo organizados por Nicoli Rocha (Observacoes_Astro.xlsx).\n" +
            "Resumos visuais e agregações gerados localmente a partir do banco de dados do grupo.\n" +
            "Plataforma desenvolvida para campanhas observacionais de pequenos corpos (OPD, Goytacazes, OASI).",
        catalog = "Catálogo de objetos, coordenadas de observatórios e histórico obtidos de Observacoes_Astro.xlsx.\n" +
            "Metadados orbitais opcionais conferidos via MPC (Minor Planet Center) e NASA/JPL SBDB.\n" +
            "Colunas auxiliares de resumo (U–W / Unnamed) são ignoradas automaticamente na importação.",
        planner = "Elementos orbitais e efemérides fornecidos pelo NASA/JPL Small-Body Database (SBDB) e sistema Horizons.\n" +
            "Tempo sideral e transformações de coordenadas horizontais baseados nos algoritmos do livro \"Astronomical Algorithms\", de Jean Meeus.\n" +
            "Massa de ar atmosférica estimada pela relação empírica de Kasten & Young (1989).",
        links = "Modelos de forma 3D e estados de rotação fornecidos pelo DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).\n" +
            "Registros fotométricos de curvas de luz mantidos pelo ALCDEF (Asteroid Lightcurve Data Exchange Format).\n" +
            "Elementos orbitais fornecidos pelo MPC (Minor Planet Center) e catálogos estelares (ex: UCAC4) via VizieR (CDS, Estrasburgo).",
        articles = "Referências bibliográficas consultadas nas APIs OpenAlex e arXiv (busca por título).\n" +
            "Links colaborativos (Overleaf e Google Drive) gerenciados exclusivamente por nicoli.rocha@unesp.br.\n" +
            "Sempre verifique DOIs, metadados de publicação e versões dos dados antes de citar.",
        register = "Registros locais salvos no dispositivo via Room (SQLite), compatíveis com exportações CSV de Observacoes_Astro.xlsx.\n" +
            "A validação de coordenadas segue a notação equatorial sexagesimal (RA/Dec, J2000) descrita por Jean Meeus.\n" +
            "Colunas auxiliares de resumo (U–W / Unnamed) são ignoradas com segurança na importação.",
        acknowledgments = "Lista de coautores compilada diretamente a partir das 6 publicações enviadas pelo Grupo ORION.\n" +
            "Currículos Lattes e vínculos institucionais confirmados apenas quando verificados em fontes acadêmicas oficiais.\n" +
            "Itens pendentes permanecem marcados como \"A confirmar\" até confirmação pela equipe.",
    ),
)

private val EN_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Author",
    activeSourceTemplate = "Active source: Local database (Observacoes_Astro.xlsx) • Auxiliary U/V/W columns ignored automatically on read.",
    tabDashboard = "Dashboard",
    tabCatalog = "Catalog",
    tabPlanner = "Planner",
    tabLinks = "Links",
    tabArticles = "Papers",
    heroTitle = "Astronomical Observations",
    heroSubtitle = "Catalog, history, and sky visibility",
    catalogTitle = "Catalog & History",
    plannerTitle = "Visibility Planner",
    linksTitle = "DAMIT & ALCDEF — Links",
    articlesTitle = "Papers & ORION Group",
    segGroupArticles = "Group Papers",
    segPublications = "Publications",
    segOrionTeam = "ORION",
    ackTitle = "Acknowledgments & ORION Group",
    ackSubtitle = "Recognizing everyone who makes each observation, model, and publication possible.",
    ackMessage = "We sincerely thank all collaborators, astronomers, researchers, professors, amateur astronomers, students, and scientists who contribute observations, analyses, modeling, discussions, and scientific support to the ORION Group.",
    ackSearchHint = "Filter by name, citation, or institution...",
    ackMembersHeading = "ORION Group Members & Collaborators",
    ackPubsHeading = "ORION Group Reference Publications",
    ackPendingNotice = "Some Lattes CV links and institutions are still marked as \"To be confirmed\" to avoid inaccurate data. Please share missing details to complete the directory.",
    ackColCited = "Cited as",
    ackColInstitution = "Institution",
    ackLattesBtn = "Open Lattes CV",
    ackLattesPending = "Lattes pending",
    ackButtonDashboard = "ORION Group",
    attributions = TabAttributionTexts(
        dashboard = "Observation logs and target catalog curated by Nicoli Rocha (Observacoes_Astro.xlsx).\n" +
            "Visual summaries and session aggregations generated locally from the group's database.\n" +
            "Platform developed for observational campaigns of minor bodies (OPD, Goytacazes, OASI).",
        catalog = "Object catalog, observatory coordinates, and session logs sourced from Observacoes_Astro.xlsx.\n" +
            "Optional orbital reference metadata cross-checked via the MPC (Minor Planet Center) and JPL SBDB.\n" +
            "Auxiliary summary columns (U–W / Unnamed) are filtered out automatically on import.",
        planner = "Orbital elements and ephemerides provided by the NASA/JPL Small-Body Database (SBDB) and Horizons System.\n" +
            "Sidereal time and horizontal coordinate transformations based on algorithms presented in \"Astronomical Algorithms\" by Jean Meeus.\n" +
            "Atmospheric airmass estimated using the Kasten & Young (1989) empirical relation.",
        links = "3D asteroid shape models and spin states provided by DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).\n" +
            "Lightcurve photometry records archived by ALCDEF (Asteroid Lightcurve Data Exchange Format).\n" +
            "Orbital elements provided by the MPC (Minor Planet Center). UCAC4 star catalog via VizieR as provided by the Strasbourg astronomical Data Center.",
        articles = "Published literature metadata retrieved from OpenAlex and arXiv APIs (title-matching query).\n" +
            "Collaborative manuscript links (Overleaf & Google Drive) managed exclusively by nicoli.rocha@unesp.br.\n" +
            "Always verify DOIs, publication metadata, and dataset versions prior to citation.",
        register = "Local database entries stored on-device with Room (SQLite) and compatible with Observacoes_Astro.xlsx CSV exports.\n" +
            "Coordinate validation follows standard equatorial sexagesimal notation (RA/Dec, J2000) as described by Jean Meeus.\n" +
            "Auxiliary summary columns (U–W / Unnamed) are safely ignored during spreadsheet import.",
        acknowledgments = "Co-author list compiled directly from the 6 publications provided by the ORION Group.\n" +
            "Lattes CV links and institutional affiliations listed only when verified from official academic sources.\n" +
            "Pending fields remain marked as \"To be confirmed\" until verified by the team.",
    ),
)

private val ES_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Autoría",
    activeSourceTemplate = "Fuente activa: Base local (Observacoes_Astro.xlsx) • Columnas auxiliares U/V/W ignoradas automáticamente al leer.",
    tabDashboard = "Panel",
    tabCatalog = "Catálogo",
    tabPlanner = "Planear",
    tabLinks = "Enlaces",
    tabArticles = "Artículos",
    heroTitle = "Observaciones Astronómicas",
    heroSubtitle = "Catálogo, historial y visibilidad celeste",
    catalogTitle = "Catálogo e Historial",
    plannerTitle = "Planificador de Visibilidad",
    linksTitle = "DAMIT & ALCDEF — Enlaces",
    articlesTitle = "Artículos y Grupo ORION",
    segGroupArticles = "Del Grupo",
    segPublications = "Publicaciones",
    segOrionTeam = "ORION",
    ackTitle = "Agradecimientos y Grupo ORION",
    ackSubtitle = "Reconocimiento a quienes hacen posible cada observación, modelo y publicación.",
    ackMessage = "Agradecemos profundamente a todos los colaboradores, astrónomos, investigadores, profesores, astrónomos aficionados, estudiantes y científicos que contribuyen con observaciones, análisis, modelado, discusiones y apoyo científico al Grupo ORION.",
    ackSearchHint = "Filtrar por nombre, cita o institución...",
    ackMembersHeading = "Miembros y Colaboradores del Grupo ORION",
    ackPubsHeading = "Publicaciones de Referencia del Grupo ORION",
    ackPendingNotice = "Algunos enlaces de Currículo Lattes e instituciones siguen marcados como \"Por confirmar\" para evitar datos incorrectos. Envíe los datos faltantes para completar la lista.",
    ackColCited = "Cómo se cita",
    ackColInstitution = "Institución",
    ackLattesBtn = "Abrir Currículo Lattes",
    ackLattesPending = "Lattes por confirmar",
    ackButtonDashboard = "Grupo ORION",
    attributions = TabAttributionTexts(
        dashboard = "Registros observacionales y catálogo organizados por Nicoli Rocha (Observacoes_Astro.xlsx).\n" +
            "Resúmenes visuales y agregaciones generados localmente a partir de la base de datos del grupo.\n" +
            "Plataforma desarrollada para campañas observacionales de cuerpos menores (OPD, Goytacazes, OASI).",
        catalog = "Catálogo de objetos, coordenadas de observatorios e historial obtenidos de Observacoes_Astro.xlsx.\n" +
            "Metadatos orbitales opcionales verificados vía MPC (Minor Planet Center) y NASA/JPL SBDB.\n" +
            "Las columnas auxiliares de resumen (U–W / Unnamed) se ignoran automáticamente al importar.",
        planner = "Elementos orbitales y efemérides proporcionados por NASA/JPL Small-Body Database (SBDB) y el sistema Horizons.\n" +
            "Tiempo sidéreo y transformaciones de coordenadas horizontales basados en \"Astronomical Algorithms\" de Jean Meeus.\n" +
            "Masa de aire atmosférica estimada mediante la relación empírica de Kasten & Young (1989).",
        links = "Modelos de forma 3D y estados de rotación proporcionados por DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).\n" +
            "Registros fotométricos de curvas de luz archivados en ALCDEF (Asteroid Lightcurve Data Exchange Format).\n" +
            "Elementos orbitales proporcionados por el MPC (Minor Planet Center) y catálogo estelar UCAC4 vía VizieR (CDS, Estrasburgo).",
        articles = "Referencias bibliográficas obtenidas de las APIs OpenAlex y arXiv (búsqueda por título).\n" +
            "Enlaces colaborativos (Overleaf y Google Drive) gestionados exclusivamente por nicoli.rocha@unesp.br.\n" +
            "Verifique siempre los DOI, metadatos de publicación y versiones de datos antes de citar.",
        register = "Registros locales almacenados en el dispositivo mediante Room (SQLite), compatibles con exportaciones CSV de Observacoes_Astro.xlsx.\n" +
            "La validación de coordenadas sigue la notación ecuatorial sexagesimal (RA/Dec, J2000) descrita por Jean Meeus.\n" +
            "Las columnas auxiliares de resumen (U–W / Unnamed) se ignoran de forma segura al importar.",
        acknowledgments = "Lista de coautores compilada directamente a partir de las 6 publicaciones enviadas por el Grupo ORION.\n" +
            "Currículos Lattes y afiliaciones institucionales incluidos únicamente cuando fueron verificados en fuentes oficiales.\n" +
            "Los datos pendientes permanecen marcados como \"Por confirmar\" hasta verificación del equipo.",
    ),
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.PT -> PT_STRINGS
    AppLanguage.EN -> EN_STRINGS
    AppLanguage.ES -> ES_STRINGS
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.PT }
val LocalAppStrings = compositionLocalOf { PT_STRINGS }
