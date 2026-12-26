"""
Traduções (Português oficial, English, Español), dados atualizados do Grupo ORION
(Pesquisadores & Estudantes) e publicações de referência para o AstroPlan (Streamlit).
"""

from __future__ import annotations

from typing import Dict, List

GROUP_FULL_TITLE = (
    "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy"
)
ORION_SITE_URL = "https://sites.google.com/view/orionunesp/"
NICOLI_LATTES_URL = "https://lattes.cnpq.br/5684662842650846"

LANG_OPTIONS = {
    "pt": "🇧🇷 Português (Oficial)",
    "en": "🇺🇸 English",
    "es": "🇪🇸 Español",
}

ORION_RESEARCHERS: List[Dict[str, str]] = [
    {"Nome": "André Amarante", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/6921252721240173"},
    {"Nome": "Jadilene Xavier", "Instituição": "IFAL", "Lattes": "https://lattes.cnpq.br/3012257208008482"},
    {"Nome": "Filipe Monteiro", "Instituição": "Observatório Nacional (ON)", "Lattes": "https://lattes.cnpq.br/2712939147694112"},
    {"Nome": "Alessandra Ferreira", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/9383044566813967"},
    {"Nome": "Marçal Evangelista", "Instituição": "UEFS", "Lattes": "https://busca-cv-lattes.cnpq.br/curriculo/9028132638049706"},
    {"Nome": "Allan Kardec Jr.", "Instituição": "UC", "Lattes": "https://lattes.cnpq.br/3206403860767848"},
    {"Nome": "Leonardo Torres", "Instituição": "UPE", "Lattes": "https://busca-cv-lattes.cnpq.br/curriculo/2800034267415426"},
    {"Nome": "Nelson Callegari Jr.", "Instituição": "UNESP-IGCE", "Lattes": "https://busca-cv-lattes.cnpq.br/curriculo/7742543971562811"},
]

ORION_STUDENTS: List[Dict[str, str]] = [
    {"Nome": "Nicoli Rocha", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/5684662842650846"},
    {"Nome": "Maria Martins", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/3229319251736564"},
    {"Nome": "Leonardo Braga", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/9759217571165546"},
    {"Nome": "Jessica Oliveira", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/7749629838815382"},
    {"Nome": "Rayane Gago", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/3078400741352680"},
    {"Nome": "Caio Gomes", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/7848903751045089"},
    {"Nome": "Alesca Barbosa", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/9291708378257356"},
    {"Nome": "Maria Antoniazzi", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/0174790485299917"},
    {"Nome": "Eduardo Zanin", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/3434726803419002"},
    {"Nome": "Samuel Zanini", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/9610506995809856"},
    {"Nome": "Isabelly Sacilotti", "Instituição": "UNESP-FEG", "Lattes": "https://lattes.cnpq.br/8758320860501155"},
]

ORION_MEMBERS = ORION_RESEARCHERS + ORION_STUDENTS

ORION_PUBLICATIONS: List[Dict[str, str]] = [
    {
        "Título": "Dynamical behavior and surface features of Large Super-Fast Rotator Near-Earth Asteroid (436724) 2011 UW158",
        "Autores": "GOMES, CAIO; AMARANTE, ANDRE; MONTEIRO, FILIPE; FERREIRA, ALESSANDRA; BRAGA, LEONARDO; DE ALMEIDA, A.K.; LYSTER, DUNCAN; ROCHA, Nicoli; DAMILANO, GABRIEL; BARBOSA, LEONARDO",
        "Periódico": "Icarus, v. 462, p. 117340",
        "Ano": "2027",
    },
    {
        "Título": "Planar periodic orbit families around asteroid (16) Psyche",
        "Autores": "GUTIÉRREZ, JOSÉ D.; FERREIRA, ALESSANDRA; AMARANTE, ANDRE; TRESACO, EVA; MARTIN, ANDREZA",
        "Periódico": "Icarus, v. 459, p. 117213",
        "Ano": "2026",
    },
    {
        "Título": "Surface Properties, Orbital Dynamics, and Thermophysical Modeling of the Primitive Asteroid (269) Justitia",
        "Autores": "L Braga, A Amarante, A Ferreira, F Monteiro, M Martins",
        "Periódico": "The Planetary Science Journal, 7 (2), 46",
        "Ano": "2026",
    },
    {
        "Título": "A generalized dipole-segment model for the gravitational field of elongated bodies",
        "Autores": "AK de Almeida, AFS Ferreira, LBT Santos, F Monteiro, A Amarante, E Tresaco, DM Sanchez, C Gomes, AFBA Prado",
        "Periódico": "Astronomy & Astrophysics, 706, A355",
        "Ano": "2026",
    },
    {
        "Título": "Equilibrium Points and Stability Analysis in Binary Asteroid Systems Using a Double Mass Dipole Model",
        "Autores": "AK de Almeida, LBT Santos, CES Gomes, EVM Andrade, ALS Barros, KGF Santos, GM Fernandes, F Monteiro, A Amarante, RIS Bastos, NB Lima, HCB Nascimento, NBD Lima, AFBA Prado",
        "Periódico": "Advances in Space Research",
        "Ano": "2026",
    },
    {
        "Título": "Equilibrium points and surface dynamics about comet 67P/Churyumov–Gerasimenko",
        "Autores": "L Braga, A Amarante, A Ferreira, C Gomes, L Ceranto",
        "Periódico": "The European Physical Journal Special Topics, 1–21",
        "Ano": "—",
    },
]

I18N: Dict[str, Dict[str, object]] = {
    "pt": {
        "authorship": "Autoria",
        "source_line_html": "Fonte ativa: <strong>{source}</strong> • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.",
        "main_tabs": [
            "🏠 Home",
            "☄️ Cometas",
            "🪨 Asteroides",
            "🛰️ Grupo ORION",
        ],
        "tabs": [
            "📊 Painel & Resumo",
            "📚 Catálogo & Histórico",
            "🌌 Planejador de Visibilidade",
            "➕ Novos Cadastros",
            "🔗 DAMIT & ALCDEF",
            "🤝 Artigos do Grupo",
            "📄 Referências",
            "💙 Equipe & Agradecimentos",
        ],
        "home_author_title": "Nicoli Rocha",
        "home_author_role": "Mestranda em Física e Astronomia • UNESP Guaratinguetá • Bolsista CAPES (DS)",
        "home_author_bio": (
            "Aluna do Mestrado Acadêmico em Física e Astronomia na Universidade Estadual Paulista (UNESP), "
            "campus de Guaratinguetá, bolsista (DS) CAPES, onde desenvolve pesquisa na área de astronomia "
            "observacional e dinâmica com ênfase em asteroides alvos de missões espaciais, como a Missão Lucy "
            "da NASA, observados no Observatório Pico dos Dias (OPD) em Minas Gerais administrado pelo Laboratório "
            "Nacional de Astrofísica (LNA) e em outros telescópios menores do Brasil. É sócia na Sociedade "
            "Astronômica Brasileira (SAB). Participante do Grupo de Dinâmica Orbital e Planetologia (GDOP), do "
            "Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) e da "
            "Red Latinoamericana de Ciencias Planetarias e Exploração Espacial. Licenciada em Física no IFSP - "
            "Caraguatatuba, com participação como bolsista em diversos projetos de ensino e extensão, como: "
            "''Vídeos de curta duração como ferramentas educacionais contra discursos de ódio e fake news'' "
            "(PIBIFSP/2019-2020), ''Meninas Cientistas Interdisciplinares'' (PRX/2021) e ''Teoria do Big Bang, "
            "Divulgação Científica e Ensino de Ciências'' (PIBIFSP/2022). Também foi bolsista no Programa de "
            "Residência Pedagógica (PRP/2022-2024). Participou do projeto de pesquisa CAPES Inova EaD "
            "''Disseminando o ensino de Física com a plataforma Arduino'' no IFSP câmpus São Paulo entre (2023-2025) "
            "e integrou o intercâmbio virtual Teletandem Brasil em parceria com a Universidade de Illinois (2024). "
            "(Texto informado pelo autor)"
        ),
        "home_orion_title": "Sobre o Grupo ORION",
        "home_orion_bio": (
            "O Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) "
            "dedica-se ao estudo da dinâmica orbital e rotacional de pequenos corpos do Sistema Solar, com foco "
            "em asteroides e cometas, especialmente aqueles que são alvos de missões espaciais. Atua principalmente "
            "em dinâmica de superfície e estabilidade orbital, além de desenvolver estudos observacionais por meio "
            "de técnicas de fotometria para a caracterização das propriedades físicas e rotacionais desses objetos."
        ),
        "home_orion_site_btn": "🌐 Abrir site oficial do Grupo ORION",
        "home_lattes_btn": "📄 Abrir Currículo Lattes",
        "comet_tabs": ["Bright comets", "New comets", "Orbital elements", "Observations"],
        "ast_tabs": [
            "Bright asteroids",
            "NEO approaches",
            "Bright NEO",
            "Transnetuniano",
            "Cinturão principal",
            "Troianos de Júpiter",
        ],
        "ack_title": "💙 Equipe & Agradecimentos — Grupo ORION",
        "ack_subtitle": "Pesquisadores e estudantes que constroem o Grupo ORION.",
        "ack_body": (
            "Agradecemos profundamente a todos os **colaboradores, astrônomos, pesquisadores, professores, "
            "astrônomos amadores, alunos e cientistas** que contribuem com observações, análises, modelagens, "
            "discussões e apoio científico nas pesquisas do **Grupo ORION**."
        ),
        "ack_search": "Filtrar por nome ou instituição:",
        "ack_researchers_heading": "Pesquisadores",
        "ack_students_heading": "Estudantes",
        "ack_pubs_heading": "Publicações de Referência do Grupo ORION",
        "attributions": {
            "home": (
                "Perfil acadêmico e apresentação organizados por Nicoli Rocha (nicoli.rocha@unesp.br).<br/>"
                "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy (UNESP-FEG e parceiros)."
            ),
            "comets_bright": (
                "Orbital elements provided by MPC (Minor Planet Center).<br/>"
                "Observations contributed by observers worldwide, via COBS (Comet Observation Database).<br/>"
                "Calculations inspired by AAPlus / PJ Naughter from &ldquo;Astronomical Algorithms&rdquo; by Jean Meeus. "
                "NGC2000 catalog via VizieR (CDS, Strasbourg) and Tycho2 catalog from the ESO archive."
            ),
            "comets_new": (
                "Orbital elements provided by MPC (Minor Planet Center) and PCCP confirmation list.<br/>"
                "Observations contributed by observers worldwide, via COBS (Comet Observation Database).<br/>"
                "Calculations based on &ldquo;Astronomical Algorithms&rdquo; by Jean Meeus. NGC2000 (VizieR/CDS) and Tycho2 (ESO)."
            ),
            "comets_elements": (
                "The orbital elements were provided by the MPC (Minor Planet Center).<br/>"
                "Magnitude parameters were based on observations contributed worldwide via COBS or the MPC."
            ),
            "comets_obs": (
                "Contagens extraídas diretamente do seu banco local (Observacoes_Astro.xlsx). "
                "Nenhum número pessoal de terceiros é misturado aos seus dados."
            ),
            "asteroids": (
                "Aproximações NEO obtidas ao vivo da API pública NASA/JPL CNEOS CAD.<br/>"
                "Elementos orbitais e classificações fornecidos pelo NASA/JPL SBDB e MPC (Minor Planet Center)."
            ),
            "dashboard": (
                "Registros observacionais e catálogo organizados por Nicoli Rocha (Observacoes_Astro.xlsx).<br/>"
                "Resumos visuais gerados localmente a partir do banco de dados do grupo (OPD, Goytacazes, OASI)."
            ),
            "catalog": (
                "Catálogo de objetos, coordenadas de observatórios e histórico obtidos de Observacoes_Astro.xlsx.<br/>"
                "Metadados orbitais opcionais conferidos via MPC e NASA/JPL SBDB."
            ),
            "planner": (
                "Elementos orbitais e efemérides fornecidos pelo NASA/JPL Small-Body Database (SBDB) e Horizons.<br/>"
                "Tempo sideral e coordenadas horizontais calculados com Astropy &amp; Astroplan (Jean Meeus)."
            ),
            "register": (
                "Registros estruturados para Observacoes_Astro.xlsx e Google Sheets.<br/>"
                "Colunas auxiliares de resumo (U–W / Unnamed) ignoradas com segurança."
            ),
            "links": (
                "Modelos de forma 3D fornecidos pelo DAMIT (Charles University) e curvas de luz pelo ALCDEF.<br/>"
                "Elementos orbitais pelo MPC e catálogos estelares (UCAC4/Gaia) via VizieR (CDS, Estrasburgo)."
            ),
            "group_articles": (
                "Links colaborativos (Overleaf &amp; Google Drive) gerenciados exclusivamente por nicoli.rocha@unesp.br."
            ),
            "references": (
                "Metadados bibliográficos obtidos das APIs OpenAlex e arXiv (busca por título)."
            ),
            "acknowledgments": (
                "Equipe atualizada de pesquisadores e estudantes do Grupo ORION com seus respectivos links do Currículo Lattes."
            ),
        },
    },
    "en": {
        "authorship": "Author",
        "source_line_html": "Active source: <strong>{source}</strong> • Auxiliary U/V/W columns ignored automatically on read.",
        "main_tabs": [
            "🏠 Home",
            "☄️ Comets",
            "🪨 Asteroids",
            "🛰️ ORION Group",
        ],
        "tabs": [
            "📊 Dashboard & Summary",
            "📚 Catalog & History",
            "🌌 Visibility Planner",
            "➕ Add Records",
            "🔗 DAMIT & ALCDEF",
            "🤝 Group Papers",
            "📄 References",
            "💙 Team & Acknowledgments",
        ],
        "home_author_title": "Nicoli Rocha",
        "home_author_role": "MSc Student in Physics and Astronomy • UNESP Guaratinguetá • CAPES (DS) Fellow",
        "home_author_bio": (
            "Master's student in Physics and Astronomy at São Paulo State University (UNESP), Guaratinguetá campus, "
            "CAPES (DS) fellow. Her research focuses on observational astronomy and dynamics of asteroids targeted by "
            "space missions, such as NASA's Lucy Mission, observed at Pico dos Dias Observatory (OPD/LNA, Minas Gerais) "
            "and smaller Brazilian telescopes. Member of SAB, GDOP, Grupo ORION, and the Latin American Network of "
            "Planetary Sciences and Space Exploration. Holds a degree in Physics from IFSP Caraguatatuba, with teaching, "
            "outreach, Pedagogical Residency (PRP/2022–2024), CAPES Inova EaD Arduino research (2023–2025), and the "
            "Teletandem Brasil virtual exchange with the University of Illinois (2024)."
        ),
        "home_orion_title": "About Grupo ORION",
        "home_orion_bio": (
            "Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) studies "
            "the orbital and rotational dynamics of small Solar System bodies — asteroids and comets — especially "
            "targets of space missions. The group works on surface dynamics, orbital stability, and photometric "
            "observations to characterize physical and rotational properties."
        ),
        "home_orion_site_btn": "🌐 Open official Grupo ORION website",
        "home_lattes_btn": "📄 Open Lattes CV",
        "comet_tabs": ["Bright comets", "New comets", "Orbital elements", "Observations"],
        "ast_tabs": [
            "Bright asteroids",
            "NEO approaches",
            "Bright NEO",
            "Trans-Neptunian",
            "Main belt",
            "Jupiter Trojans",
        ],
        "ack_title": "💙 Team & Acknowledgments — ORION Group",
        "ack_subtitle": "Researchers and students who build the ORION Group.",
        "ack_body": (
            "We sincerely thank all **collaborators, astronomers, researchers, professors, amateur astronomers, "
            "students, and scientists** who contribute observations, analyses, modeling, discussions, and scientific "
            "support to the **ORION Group**."
        ),
        "ack_search": "Filter by name or institution:",
        "ack_researchers_heading": "Researchers",
        "ack_students_heading": "Students",
        "ack_pubs_heading": "ORION Group Reference Publications",
        "attributions": {
            "home": (
                "Academic profile and overview curated by Nicoli Rocha (nicoli.rocha@unesp.br).<br/>"
                "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy."
            ),
            "comets_bright": (
                "Orbital elements provided by MPC (Minor Planet Center).<br/>"
                "Observations contributed worldwide via COBS (Comet Observation Database).<br/>"
                "Calculations inspired by AAPlus / Jean Meeus. NGC2000 (VizieR/CDS) and Tycho2 (ESO)."
            ),
            "comets_new": (
                "Orbital elements provided by MPC and PCCP confirmation list. Observations via COBS.<br/>"
                "Calculations based on Jean Meeus. NGC2000 (VizieR/CDS) and Tycho2 (ESO)."
            ),
            "comets_elements": (
                "Orbital elements provided by MPC (Minor Planet Center). Magnitude parameters via COBS / MPC."
            ),
            "comets_obs": (
                "Counts computed locally from Observacoes_Astro.xlsx (no third-party personal observation counts)."
            ),
            "asteroids": (
                "Live NEO close approach data from NASA/JPL CNEOS CAD API.<br/>"
                "Orbital elements and classifications from NASA/JPL SBDB and MPC."
            ),
            "dashboard": (
                "Observation logs curated by Nicoli Rocha (Observacoes_Astro.xlsx). Visual summaries generated locally."
            ),
            "catalog": (
                "Object catalog, observatory coordinates, and session logs from Observacoes_Astro.xlsx."
            ),
            "planner": (
                "Orbital elements and ephemerides from NASA/JPL SBDB &amp; Horizons. Computed with Astropy &amp; Astroplan."
            ),
            "register": (
                "Records structured for Observacoes_Astro.xlsx and Google Sheets. Auxiliary U–W columns ignored."
            ),
            "links": (
                "3D shape models by DAMIT (Charles University) and lightcurves by ALCDEF. Stars via VizieR (CDS)."
            ),
            "group_articles": (
                "Collaborative manuscript links (Overleaf &amp; Drive) managed exclusively by nicoli.rocha@unesp.br."
            ),
            "references": (
                "Literature metadata retrieved from OpenAlex and arXiv APIs (title-matching search)."
            ),
            "acknowledgments": (
                "Updated roster of ORION Group researchers and students with Lattes CV links."
            ),
        },
    },
    "es": {
        "authorship": "Autoría",
        "source_line_html": "Fuente activa: <strong>{source}</strong> • Columnas auxiliares U/V/W ignoradas automáticamente al leer.",
        "main_tabs": [
            "🏠 Inicio",
            "☄️ Cometas",
            "🪨 Asteroides",
            "🛰️ Grupo ORION",
        ],
        "tabs": [
            "📊 Panel y Resumen",
            "📚 Catálogo e Historial",
            "🌌 Planificador de Visibilidad",
            "➕ Nuevos Registros",
            "🔗 DAMIT & ALCDEF",
            "🤝 Artículos del Grupo",
            "📄 Referencias",
            "💙 Equipo y Agradecimientos",
        ],
        "home_author_title": "Nicoli Rocha",
        "home_author_role": "Maestranda en Física y Astronomía • UNESP Guaratinguetá • Becaria CAPES (DS)",
        "home_author_bio": (
            "Estudiante de Maestría en Física y Astronomía en la UNESP (Guaratinguetá), becaria (DS) CAPES. "
            "Investiga astronomía observacional y dinámica de asteroides objetivo de misiones espaciales, como la "
            "Misión Lucy de la NASA, observados en el OPD/LNA y telescopios brasileños. Socia de SAB, integrante de "
            "GDOP, Grupo ORION y la Red Latinoamericana de Ciencias Planetarias. Licenciada en Física por IFSP "
            "Caraguatatuba, con participación en PRP/2022–2024, CAPES Inova EaD Arduino (2023–2025) e intercambio "
            "virtual Teletandem Brasil con la Universidad de Illinois (2024)."
        ),
        "home_orion_title": "Sobre el Grupo ORION",
        "home_orion_bio": (
            "El Grupo ORION (Orbital and Rotational Research in Irregular Objects and Observational astroNomy) "
            "estudia la dinámica orbital y rotacional de pequeños cuerpos del Sistema Solar — asteroides y cometas — "
            "especialmente objetivos de misiones espaciales, combinando dinámica superficial, estabilidad orbital "
            "y fotometría observacional."
        ),
        "home_orion_site_btn": "🌐 Abrir sitio oficial del Grupo ORION",
        "home_lattes_btn": "📄 Abrir Currículo Lattes",
        "comet_tabs": ["Cometas brillantes", "Nuevos cometas", "Elementos orbitales", "Observaciones"],
        "ast_tabs": [
            "Asteroides brillantes",
            "Aproximaciones NEO",
            "NEO brillantes",
            "Transneptuniano",
            "Cinturón principal",
            "Troyanos de Júpiter",
        ],
        "ack_title": "💙 Equipo y Agradecimientos — Grupo ORION",
        "ack_subtitle": "Investigadores y estudiantes que construyen el Grupo ORION.",
        "ack_body": (
            "Agradecemos profundamente a todos los **colaboradores, astrónomos, investigadores, profesores, "
            "astrónomos aficionados, estudiantes y científicos** que contribuyen con observaciones, análisis, modelado, "
            "discusiones y apoyo científico al **Grupo ORION**."
        ),
        "ack_search": "Filtrar por nombre o institución:",
        "ack_researchers_heading": "Investigadores",
        "ack_students_heading": "Estudiantes",
        "ack_pubs_heading": "Publicaciones de Referencia del Grupo ORION",
        "attributions": {
            "home": (
                "Perfil académico organizado por Nicoli Rocha (nicoli.rocha@unesp.br).<br/>"
                "Grupo ORION — Orbital and Rotational Research in Irregular Objects and Observational astroNomy."
            ),
            "comets_bright": (
                "Elementos orbitales por MPC (Minor Planet Center). Observaciones vía COBS.<br/>"
                "Cálculos basados en Jean Meeus. Catálogos NGC2000 (VizieR/CDS) y Tycho2 (ESO)."
            ),
            "comets_new": (
                "Elementos orbitales por MPC y lista PCCP. Observaciones vía COBS.<br/>"
                "Cálculos basados en Jean Meeus. NGC2000 (VizieR/CDS) y Tycho2 (ESO)."
            ),
            "comets_elements": (
                "Elementos orbitales proporcionados por MPC. Parámetros de magnitud vía COBS / MPC."
            ),
            "comets_obs": (
                "Recuentos calculados localmente desde Observacoes_Astro.xlsx (sin datos de terceros)."
            ),
            "asteroids": (
                "Aproximaciones NEO en vivo desde la API pública NASA/JPL CNEOS CAD.<br/>"
                "Elementos orbitales y clasificaciones desde NASA/JPL SBDB y MPC."
            ),
            "dashboard": (
                "Registros observacionales curados por Nicoli Rocha (Observacoes_Astro.xlsx)."
            ),
            "catalog": (
                "Catálogo de objetos, observatorios e historial desde Observacoes_Astro.xlsx."
            ),
            "planner": (
                "Efemérides y elementos desde NASA/JPL SBDB y Horizons. Calculado con Astropy &amp; Astroplan."
            ),
            "register": (
                "Registros para Observacoes_Astro.xlsx y Google Sheets. Columnas auxiliares U–W ignoradas."
            ),
            "links": (
                "Modelos 3D por DAMIT (Charles University) y curvas de luz por ALCDEF. Estrellas vía VizieR."
            ),
            "group_articles": (
                "Enlaces colaborativos (Overleaf &amp; Drive) gestionados exclusivamente por nicoli.rocha@unesp.br."
            ),
            "references": (
                "Metadatos bibliográficos obtenidos de OpenAlex y arXiv (búsqueda por título)."
            ),
            "acknowledgments": (
                "Equipo actualizado de investigadores y estudiantes del Grupo ORION con enlaces de Currículo Lattes."
            ),
        },
    },
}
