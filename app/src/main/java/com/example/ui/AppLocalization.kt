package com.example.ui

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val label: String, val shortLabel: String) {
    PT("pt", "Português", "PT"),
    EN("en", "English", "EN"),
    ES("es", "Español", "ES"),
}

data class TabAttributionTexts(
    val home: String,
    val cometsBright: String,
    val cometsNew: String,
    val cometsElements: String,
    val cometsObs: String,
    val asteroids: String,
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
    // Top-level nav tabs
    val navHome: String,
    val navComets: String,
    val navAsteroids: String,
    val navOrion: String,
    // Nested Grupo ORION tabs
    val tabDashboard: String,
    val tabCatalog: String,
    val tabPlanner: String,
    val tabLinks: String,
    val tabArticles: String,
    val tabTeam: String,
    val tabRegister: String,
    // Home screen
    val homeAboutAuthorTitle: String,
    val homeAboutAuthorRole: String,
    val homeAuthorBio: String,
    val homeAboutOrionTitle: String,
    val homeOrionBio: String,
    val homeOrionSiteBtn: String,
    val homeExploreHeading: String,
    // Comets screen
    val cometsTitle: String,
    val cometsSubtitle: String,
    val cometSecBright: String,
    val cometSecNew: String,
    val cometSecElements: String,
    val cometSecObs: String,
    val cometBrightTitle: String,
    val cometBrightDesc: String,
    val cometNewTitle: String,
    val cometNewDesc: String,
    val cometPccpNote: String,
    val cometChartCaption: String,
    val cometElementsTitle: String,
    val cometElementsDesc: String,
    val cometObsTitle: String,
    val cometObsDesc: String,
    val cometLoadLiveBtn: String,
    // Asteroids screen
    val asteroidsTitle: String,
    val asteroidsSubtitle: String,
    val astCatBright: String,
    val astCatNeoApproaches: String,
    val astCatBrightNeo: String,
    val astCatTno: String,
    val astCatMainBelt: String,
    val astCatTrojans: String,
    // Orion existing keys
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
    val ackResearchersHeading: String,
    val ackStudentsHeading: String,
    val ackPubsHeading: String,
    val ackColInstitution: String,
    val ackLattesBtn: String,
    val ackButtonDashboard: String,
    val attributions: TabAttributionTexts,
)

private val PT_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Autoria",
    activeSourceTemplate = "Fonte ativa: Banco local (Observacoes_Astro.xlsx) • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.",
    navHome = "Home",
    navComets = "Cometas",
    navAsteroids = "Asteroides",
    navOrion = "ORION",
    tabDashboard = "Painel",
    tabCatalog = "Catálogo",
    tabPlanner = "Planejar",
    tabLinks = "Links",
    tabArticles = "Artigos",
    tabTeam = "Equipe",
    tabRegister = "Cadastrar",
    homeAboutAuthorTitle = "Nicoli Rocha",
    homeAboutAuthorRole = "Mestranda em Física e Astronomia • UNESP Guaratinguetá • Bolsista CAPES (DS)",
    homeAuthorBio = "Aluna do Mestrado Acadêmico em Física e Astronomia na Universidade Estadual Paulista (UNESP), campus de Guaratinguetá, bolsista (DS) CAPES, onde desenvolve pesquisa na área de astronomia observacional e dinâmica com ênfase em asteroides alvos de missões espaciais, como a Missão Lucy da NASA, observados no Observatório Pico dos Dias (OPD) em Minas Gerais administrado pelo Laboratório Nacional de Astrofísica (LNA) e em outros telescópios menores do Brasil. É sócia na Sociedade Astronômica Brasileira (SAB). Participante do Grupo de Dinâmica Orbital e Planetologia (GDOP), do Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) e da Red Latinoamericana de Ciencias Planetarias e Exploração Espacial. Licenciada em Física no IFSP - Caraguatatuba, com participação como bolsista em diversos projetos de ensino e extensão, como: ''Vídeos de curta duração como ferramentas educacionais contra discursos de ódio e fake news'' (PIBIFSP/2019-2020), ''Meninas Cientistas Interdisciplinares'' (PRX/2021) e ''Teoria do Big Bang, Divulgação Científica e Ensino de Ciências'' (PIBIFSP/2022). Também foi bolsista no Programa de Residência Pedagógica (PRP/2022-2024). Participou do projeto de pesquisa CAPES Inova EaD ''Disseminando o ensino de Física com a plataforma Arduino'' no IFSP câmpus São Paulo entre (2023-2025) e integrou o intercâmbio virtual Teletandem Brasil em parceria com a Universidade de Illinois (2024). (Texto informado pelo autor)",
    homeAboutOrionTitle = "Sobre o Grupo ORION",
    homeOrionBio = "O Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) dedica-se ao estudo da dinâmica orbital e rotacional de pequenos corpos do Sistema Solar, com foco em asteroides e cometas, especialmente aqueles que são alvos de missões espaciais. Atua principalmente em dinâmica de superfície e estabilidade orbital, além de desenvolver estudos observacionais por meio de técnicas de fotometria para a caracterização das propriedades físicas e rotacionais desses objetos.",
    homeOrionSiteBtn = "Abrir site oficial do Grupo ORION",
    homeExploreHeading = "Explorar",
    cometsTitle = "Cometas",
    cometsSubtitle = "Cometas brilhantes, novos cometas, elementos orbitais e observações registradas.",
    cometSecBright = "Brilhantes",
    cometSecNew = "Novos",
    cometSecElements = "Elementos",
    cometSecObs = "Observações",
    cometBrightTitle = "Cometas brilhantes nos próximos 3 meses",
    cometBrightDesc = "Referência para cometas com previsão de magnitude mais brilhante que 15 nos próximos 3 meses. Consulte os registros ativos do MPC/COBS e NASA/JPL abaixo.",
    cometNewTitle = "Novos cometas (descobertos recentemente)",
    cometNewDesc = "Cometas descobertos nos últimos 6 meses. Para objetos aguardando confirmação, consulte a página oficial PCCP do Minor Planet Center.",
    cometPccpNote = "Cometas possíveis aguardando confirmação (MPC PCCP):",
    cometChartCaption = "Carta celeste ilustrativa de todo o céu (projeção de Mollweide com grade equatorial, eclíptica em âmbar e Via Láctea). Para efemérides exatas, use o Planejador JPL Horizons no espaço Grupo ORION.",
    cometElementsTitle = "Elementos orbitais para softwares planetários",
    cometElementsDesc = "Links oficiais de elementos orbitais de cometas compatíveis com diferentes softwares de planetário e planejamento observacional:",
    cometObsTitle = "Observações de cometas (seu banco de dados)",
    cometObsDesc = "Contadores calculados diretamente a partir dos registros salvos no seu banco local / Excel (Observacoes_Astro.xlsx). Nenhum número de terceiros é misturado aos seus dados pessoais.",
    cometLoadLiveBtn = "Consultar NASA/JPL SBDB",
    asteroidsTitle = "Asteroides",
    asteroidsSubtitle = "Populações de pequenos corpos, aproximações próximas à Terra (NEO) e objetos do catálogo.",
    astCatBright = "Brilhantes",
    astCatNeoApproaches = "Aprox. NEO",
    astCatBrightNeo = "NEO Brilhantes",
    astCatTno = "Transnetuniano",
    astCatMainBelt = "Cinturão",
    astCatTrojans = "Troianos",
    heroTitle = "Observações Astronômicas",
    heroSubtitle = "Catálogo, histórico e visibilidade celeste",
    catalogTitle = "Catálogo & Histórico",
    plannerTitle = "Planejador de Visibilidade",
    linksTitle = "DAMIT & ALCDEF — Links",
    articlesTitle = "Artigos & Referências",
    segGroupArticles = "Artigos",
    segPublications = "Publicações",
    segOrionTeam = "ORION",
    ackTitle = "Equipe & Agradecimentos — Grupo ORION",
    ackSubtitle = "Pesquisadores e estudantes que constroem o Grupo ORION.",
    ackMessage = "Agradecemos profundamente a todos os colaboradores, astrônomos, pesquisadores, professores, astrônomos amadores, alunos e cientistas que contribuem com observações, análises, modelagens, discussões e apoio científico nas pesquisas do Grupo ORION.",
    ackSearchHint = "Filtrar pesquisador ou estudante por nome ou instituição...",
    ackResearchersHeading = "Pesquisadores",
    ackStudentsHeading = "Estudantes",
    ackPubsHeading = "Publicações de Referência do Grupo ORION",
    ackColInstitution = "Instituição",
    ackLattesBtn = "Abrir Currículo Lattes",
    ackButtonDashboard = "Equipe ORION",
    attributions = TabAttributionTexts(
        home = "Perfil acadêmico e apresentação organizados por Nicoli Rocha (nicoli.rocha@unesp.br).\n" +
            "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy (UNESP-FEG e instituições parceiras).",
        cometsBright = "Elementos orbitais fornecidos pelo MPC (Minor Planet Center).\n" +
            "Observações contribuídas por observadores do mundo inteiro via COBS (Comet Observation Database).\n" +
            "Cálculos inspirados no projeto AA+ (PJ Naughter) a partir de \"Astronomical Algorithms\" de Jean Meeus. Catálogos NGC2000 via VizieR (CDS, Estrasburgo) e Tycho2 (arquivo ESO).",
        cometsNew = "Elementos orbitais fornecidos pelo MPC (Minor Planet Center) e lista de confirmação PCCP.\n" +
            "Observações contribuídas via COBS (Comet Observation Database).\n" +
            "Cálculos baseados em \"Astronomical Algorithms\" de Jean Meeus. Catálogos NGC2000 (VizieR/CDS) e Tycho2 (ESO).",
        cometsElements = "Os elementos orbitais são fornecidos pelo MPC (Minor Planet Center).\n" +
            "Os parâmetros de magnitude baseiam-se em observações enviadas mundialmente via COBS (Comet Observation Database) ou MPC.",
        cometsObs = "Contagens extraídas localmente do banco Observacoes_Astro.xlsx / Room (sem dados fictícios ou de terceiros).\n" +
            "Referência de terminologia fotométrica cometária: magnitude, diâmetro da coma (arcmin) e grau de condensação (DC, 0–9).",
        asteroids = "Dados de aproximações próximas à Terra (NEO) obtidos ao vivo da API pública NASA/JPL Center for Near-Earth Object Studies (CAD).\n" +
            "Elementos orbitais e classificações fornecidos pelo NASA/JPL SBDB e MPC (Minor Planet Center).",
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
        acknowledgments = "Equipe atualizada de pesquisadores e estudantes do Grupo ORION com seus respectivos vínculos institucionais e links do Currículo Lattes.\n" +
            "Publicações de referência listadas conforme informado pela equipe.",
    ),
)

private val EN_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Author",
    activeSourceTemplate = "Active source: Local database (Observacoes_Astro.xlsx) • Auxiliary U/V/W columns ignored automatically on read.",
    navHome = "Home",
    navComets = "Comets",
    navAsteroids = "Asteroids",
    navOrion = "ORION",
    tabDashboard = "Dashboard",
    tabCatalog = "Catalog",
    tabPlanner = "Planner",
    tabLinks = "Links",
    tabArticles = "Papers",
    tabTeam = "Team",
    tabRegister = "Add",
    homeAboutAuthorTitle = "Nicoli Rocha",
    homeAboutAuthorRole = "MSc Student in Physics and Astronomy • UNESP Guaratinguetá • CAPES (DS) Fellow",
    homeAuthorBio = "Master's student in Physics and Astronomy at São Paulo State University (UNESP), Guaratinguetá campus, supported by a CAPES (DS) fellowship. Her research focuses on observational astronomy and orbital/rotational dynamics of asteroids targeted by space missions, such as NASA's Lucy Mission, observed at Pico dos Dias Observatory (OPD/LNA, Minas Gerais) and other Brazilian telescopes. Member of the Brazilian Astronomical Society (SAB), GDOP, Grupo ORION, and the Latin American Network of Planetary Sciences and Space Exploration. She holds a degree in Physics from IFSP Caraguatatuba, with extensive experience in teaching, outreach, Pedagogical Residency (PRP/2022–2024), CAPES Inova EaD Arduino research (2023–2025), and the Teletandem Brasil virtual exchange with the University of Illinois (2024).",
    homeAboutOrionTitle = "About Grupo ORION",
    homeOrionBio = "Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) focuses on the orbital and rotational dynamics of small Solar System bodies — asteroids and comets — especially targets of space missions. The group works on surface dynamics, orbital stability, and photometric observations to characterize physical and rotational properties.",
    homeOrionSiteBtn = "Open official Grupo ORION website",
    homeExploreHeading = "Explore",
    cometsTitle = "Comets",
    cometsSubtitle = "Bright comets, newly discovered comets, orbital elements, and observation counts.",
    cometSecBright = "Bright",
    cometSecNew = "New",
    cometSecElements = "Elements",
    cometSecObs = "Obs.",
    cometBrightTitle = "Bright comets in the coming 3 months",
    cometBrightDesc = "Reference view for comets expected to become brighter than magnitude 15 in the coming 3 months. Check active MPC/COBS and NASA/JPL listings below.",
    cometNewTitle = "Recently discovered comets",
    cometNewDesc = "Comets discovered in the past 6 months. For possible comets awaiting confirmation, visit the official MPC PCCP page.",
    cometPccpNote = "Possible comets needing confirmation (MPC PCCP):",
    cometChartCaption = "Illustrative all-sky chart (Mollweide globe projection with equatorial grid, amber ecliptic curve, and Milky Way band). For exact ephemerides, use the JPL Horizons Planner inside the ORION tab.",
    cometElementsTitle = "Orbital elements for software packages",
    cometElementsDesc = "Official comet orbital element links compatible with planetarium and observation-planning software:",
    cometObsTitle = "Comet observations (your database)",
    cometObsDesc = "Counts computed directly from your local / Excel database (Observacoes_Astro.xlsx). No third-party personal observation counts are mixed with your data.",
    cometLoadLiveBtn = "Query NASA/JPL SBDB",
    asteroidsTitle = "Asteroids",
    asteroidsSubtitle = "Small-body populations, live NEO close approaches, and catalog targets.",
    astCatBright = "Bright",
    astCatNeoApproaches = "NEO Close",
    astCatBrightNeo = "Bright NEO",
    astCatTno = "TNO",
    astCatMainBelt = "Main Belt",
    astCatTrojans = "Trojans",
    heroTitle = "Astronomical Observations",
    heroSubtitle = "Catalog, history, and sky visibility",
    catalogTitle = "Catalog & History",
    plannerTitle = "Visibility Planner",
    linksTitle = "DAMIT & ALCDEF — Links",
    articlesTitle = "Papers & References",
    segGroupArticles = "Group Papers",
    segPublications = "Publications",
    segOrionTeam = "ORION",
    ackTitle = "Team & Acknowledgments — ORION Group",
    ackSubtitle = "Researchers and students who build the ORION Group.",
    ackMessage = "We sincerely thank all collaborators, astronomers, researchers, professors, amateur astronomers, students, and scientists who contribute observations, analyses, modeling, discussions, and scientific support to the ORION Group.",
    ackSearchHint = "Filter researcher or student by name or institution...",
    ackResearchersHeading = "Researchers",
    ackStudentsHeading = "Students",
    ackPubsHeading = "ORION Group Reference Publications",
    ackColInstitution = "Institution",
    ackLattesBtn = "Open Lattes CV",
    ackButtonDashboard = "ORION Team",
    attributions = TabAttributionTexts(
        home = "Academic profile and overview curated by Nicoli Rocha (nicoli.rocha@unesp.br).\n" +
            "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy (UNESP-FEG & partners).",
        cometsBright = "Orbital elements provided by MPC (Minor Planet Center).\n" +
            "Observations contributed by observers worldwide, via COBS (Comet Observation Database).\n" +
            "Calculations inspired by AA+ (PJ Naughter) from \"Astronomical Algorithms\" by Jean Meeus. NGC2000 catalog via VizieR (CDS, Strasbourg) and Tycho2 catalog from the ESO archive.",
        cometsNew = "Orbital elements provided by MPC (Minor Planet Center) and the PCCP confirmation page.\n" +
            "Observations contributed worldwide via COBS (Comet Observation Database).\n" +
            "Calculations based on \"Astronomical Algorithms\" by Jean Meeus. NGC2000 (VizieR/CDS) and Tycho2 (ESO).",
        cometsElements = "The orbital elements are provided by the MPC (Minor Planet Center).\n" +
            "Magnitude parameters are based on observations contributed worldwide via COBS (Comet Observation Database) or the MPC.",
        cometsObs = "Counts computed locally from Observacoes_Astro.xlsx / Room (no third-party or fabricated stats).\n" +
            "Comet photometry terminology: magnitude, coma diameter (arcminutes), and degree of condensation (0–9).",
        asteroids = "Near-Earth Object (NEO) close approach data fetched live from the public NASA/JPL CNEOS CAD API.\n" +
            "Orbital elements and classifications provided by NASA/JPL SBDB and MPC (Minor Planet Center).",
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
        acknowledgments = "Updated roster of ORION Group researchers and students with verified institutions and Lattes CV links.\n" +
            "Reference publications listed as provided by the group.",
    ),
)

private val ES_STRINGS = AppStrings(
    groupFullTitle = "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy",
    authorshipLabel = "Autoría",
    activeSourceTemplate = "Fuente activa: Base local (Observacoes_Astro.xlsx) • Columnas auxiliares U/V/W ignoradas automáticamente al leer.",
    navHome = "Inicio",
    navComets = "Cometas",
    navAsteroids = "Asteroides",
    navOrion = "ORION",
    tabDashboard = "Panel",
    tabCatalog = "Catálogo",
    tabPlanner = "Planear",
    tabLinks = "Enlaces",
    tabArticles = "Artículos",
    tabTeam = "Equipo",
    tabRegister = "Registrar",
    homeAboutAuthorTitle = "Nicoli Rocha",
    homeAboutAuthorRole = "Maestranda en Física y Astronomía • UNESP Guaratinguetá • Becaria CAPES (DS)",
    homeAuthorBio = "Estudiante de Maestría en Física y Astronomía en la Universidad Estadual Paulista (UNESP), campus de Guaratinguetá, becaria (DS) CAPES, donde investiga astronomía observacional y dinámica orbital de asteroides objetivo de misiones espaciales, como la Misión Lucy de la NASA, observados en el Observatorio Pico dos Dias (OPD/LNA, Minas Gerais) y en otros telescopios menores de Brasil. Socia de la Sociedad Astronómica Brasileña (SAB), integrante del GDOP, del Grupo ORION y de la Red Latinoamericana de Ciencias Planetarias y Exploración Espacial. Licenciada en Física por el IFSP Caraguatatuba, con trayectoria en enseñanza, divulgación científica, Residencia Pedagógica (PRP/2022–2024), proyecto CAPES Inova EaD Arduino (2023–2025) e intercambio virtual Teletandem Brasil con la Universidad de Illinois (2024).",
    homeAboutOrionTitle = "Sobre el Grupo ORION",
    homeOrionBio = "El Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) se dedica al estudio de la dinámica orbital y rotacional de pequeños cuerpos del Sistema Solar, con foco en asteroides y cometas, especialmente aquellos que son objetivos de misiones espaciales. Actúa principalmente en dinámica superficial y estabilidad orbital, además de realizar estudios observacionales mediante fotometría para caracterizar propiedades físicas y rotacionales.",
    homeOrionSiteBtn = "Abrir sitio oficial del Grupo ORION",
    homeExploreHeading = "Explorar",
    cometsTitle = "Cometas",
    cometsSubtitle = "Cometas brillantes, nuevos cometas, elementos orbitales y observaciones registradas.",
    cometSecBright = "Brillantes",
    cometSecNew = "Nuevos",
    cometSecElements = "Elementos",
    cometSecObs = "Obs.",
    cometBrightTitle = "Cometas brillantes en los próximos 3 meses",
    cometBrightDesc = "Referencia para cometas con magnitud prevista más brillante que 15 en los próximos 3 meses. Consulte los registros activos de MPC/COBS y NASA/JPL abajo.",
    cometNewTitle = "Nuevos cometas (descubiertos recientemente)",
    cometNewDesc = "Cometas descubiertos en los últimos 6 meses. Para objetos pendientes de confirmación, consulte la página oficial PCCP del Minor Planet Center.",
    cometPccpNote = "Cometas posibles por confirmar (MPC PCCP):",
    cometChartCaption = "Carta celeste ilustrativa de todo el cielo (proyección de Mollweide con cuadrícula ecuatorial, eclíptica en ámbar y Vía Láctea). Para efemérides exactas, use el Planificador JPL Horizons en la pestaña ORION.",
    cometElementsTitle = "Elementos orbitales para programas planetarios",
    cometElementsDesc = "Enlaces oficiales de elementos orbitales de cometas compatibles con software de planetario y planificación observacional:",
    cometObsTitle = "Observaciones de cometas (tu base de datos)",
    cometObsDesc = "Contadores calculados directamente desde su base local / Excel (Observacoes_Astro.xlsx). No se mezclan registros de terceros con sus datos personales.",
    cometLoadLiveBtn = "Consultar NASA/JPL SBDB",
    asteroidsTitle = "Asteroides",
    asteroidsSubtitle = "Poblaciones de cuerpos menores, aproximaciones NEO en vivo y objetivos del catálogo.",
    astCatBright = "Brillantes",
    astCatNeoApproaches = "Aprox. NEO",
    astCatBrightNeo = "NEO Brill.",
    astCatTno = "Transnept.",
    astCatMainBelt = "Cinturón",
    astCatTrojans = "Troyanos",
    heroTitle = "Observaciones Astronómicas",
    heroSubtitle = "Catálogo, historial y visibilidad celeste",
    catalogTitle = "Catálogo e Historial",
    plannerTitle = "Planificador de Visibilidad",
    linksTitle = "DAMIT & ALCDEF — Enlaces",
    articlesTitle = "Artículos y Referencias",
    segGroupArticles = "Del Grupo",
    segPublications = "Publicaciones",
    segOrionTeam = "ORION",
    ackTitle = "Equipo y Agradecimientos — Grupo ORION",
    ackSubtitle = "Investigadores y estudiantes que construyen el Grupo ORION.",
    ackMessage = "Agradecemos profundamente a todos los colaboradores, astrónomos, investigadores, profesores, astrónomos aficionados, estudiantes y científicos que contribuyen con observaciones, análisis, modelado, discusiones y apoyo científico al Grupo ORION.",
    ackSearchHint = "Filtrar investigador o estudiante por nombre o institución...",
    ackResearchersHeading = "Investigadores",
    ackStudentsHeading = "Estudiantes",
    ackPubsHeading = "Publicaciones de Referencia del Grupo ORION",
    ackColInstitution = "Institución",
    ackLattesBtn = "Abrir Currículo Lattes",
    ackButtonDashboard = "Equipo ORION",
    attributions = TabAttributionTexts(
        home = "Perfil académico y presentación organizados por Nicoli Rocha (nicoli.rocha@unesp.br).\n" +
            "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy (UNESP-FEG y socios).",
        cometsBright = "Elementos orbitales proporcionados por MPC (Minor Planet Center).\n" +
            "Observaciones contribuidas mundialmente vía COBS (Comet Observation Database).\n" +
            "Cálculos inspirados en AA+ (PJ Naughter) de \"Astronomical Algorithms\" de Jean Meeus. Catálogos NGC2000 (VizieR/CDS) y Tycho2 (ESO).",
        cometsNew = "Elementos orbitales proporcionados por MPC (Minor Planet Center) y lista de confirmación PCCP.\n" +
            "Observaciones contribuidas mundialmente vía COBS (Comet Observation Database).\n" +
            "Cálculos basados en \"Astronomical Algorithms\" de Jean Meeus. Catálogos NGC2000 (VizieR/CDS) y Tycho2 (ESO).",
        cometsElements = "Los elementos orbitales son proporcionados por el MPC (Minor Planet Center).\n" +
            "Los parámetros de magnitud se basan en observaciones enviadas mundialmente vía COBS (Comet Observation Database) o MPC.",
        cometsObs = "Recuentos extraídos localmente de Observacoes_Astro.xlsx / Room (sin estadísticas ficticias ni de terceros).\n" +
            "Terminología cometaria: magnitud, tamaño de la coma (arcmin) y grado de condensación (0–9).",
        asteroids = "Datos de aproximaciones cercanas a la Tierra (NEO) obtenidos en vivo de la API pública NASA/JPL CNEOS CAD.\n" +
            "Elementos orbitales y clasificaciones proporcionados por NASA/JPL SBDB y MPC (Minor Planet Center).",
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
        acknowledgments = "Lista actualizada de investigadores y estudiantes del Grupo ORION con instituciones y enlaces de Currículo Lattes verificados.\n" +
            "Publicaciones de referencia listadas según lo informado por el grupo.",
    ),
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.PT -> PT_STRINGS
    AppLanguage.EN -> EN_STRINGS
    AppLanguage.ES -> ES_STRINGS
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.PT }
val LocalAppStrings = compositionLocalOf { PT_STRINGS }
