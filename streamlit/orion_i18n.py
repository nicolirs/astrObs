"""
Traduções (Português oficial, English, Español), dados do Grupo ORION
e publicações de referência para o AstroPlan (Streamlit).
"""

from __future__ import annotations

from typing import Dict, List

GROUP_FULL_TITLE = (
    "Grupo ORION - Orbital and Rotational Research in Irregular Objects and Observational astroNomy"
)

LANG_OPTIONS = {
    "pt": "🇧🇷 Português (Oficial)",
    "en": "🇺🇸 English",
    "es": "🇪🇸 Español",
}

I18N: Dict[str, Dict[str, object]] = {
    "pt": {
        "authorship": "Autoria",
        "source_line": "Fonte ativa: **{source}** • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.",
        "source_line_html": "Fonte ativa: <strong>{source}</strong> • Colunas auxiliares U/V/W ignoradas automaticamente na leitura.",
        "tabs": [
            "📊 Painel & Resumo",
            "📚 Catálogo & Histórico",
            "🌌 Planejador de Visibilidade",
            "➕ Novos Cadastros",
            "🔗 DAMIT & ALCDEF",
            "🤝 Artigos do Grupo",
            "📄 Referências",
            "💙 Agradecimentos & ORION",
        ],
        "ack_title": "💙 Agradecimentos & Grupo ORION",
        "ack_subtitle": "Reconhecimento a todos que tornam cada observação, modelo e publicação possível.",
        "ack_body": (
            "Agradecemos profundamente a todos os **colaboradores, astrônomos, pesquisadores, professores, "
            "astrônomos amadores, alunos e cientistas** que contribuem com observações, análises, modelagens, "
            "discussões e apoio científico nas pesquisas do **Grupo ORION**."
        ),
        "ack_pending_note": (
            "Alguns links de Currículo Lattes e instituições estão marcados como **A confirmar** para evitar "
            "informações incorretas. Edite `streamlit/orion_i18n.py` (ou envie os dados faltantes) para completar a lista."
        ),
        "ack_search": "Filtrar por nome, forma de citação ou instituição:",
        "ack_members_heading": "Membros e Colaboradores do Grupo ORION",
        "ack_pubs_heading": "Publicações de Referência do Grupo ORION",
        "ack_col_name": "Nome Completo",
        "ack_col_cited": "Como é citado",
        "ack_col_lattes": "Currículo Lattes",
        "ack_col_inst": "Instituição vinculada",
        "ack_col_pubs": "Pub.",
        "ack_lattes_pending": "A confirmar",
        "attributions": {
            "dashboard": (
                "Registros observacionais e catálogo organizados por Nicoli Rocha (Observacoes_Astro.xlsx).<br/>"
                "Resumos visuais e agregações gerados localmente a partir do banco de dados do grupo.<br/>"
                "Plataforma desenvolvida para campanhas observacionais de pequenos corpos (OPD, Goytacazes, OASI)."
            ),
            "catalog": (
                "Catálogo de objetos, coordenadas de observatórios e histórico obtidos de Observacoes_Astro.xlsx.<br/>"
                "Metadados orbitais opcionais conferidos via MPC (Minor Planet Center) e NASA/JPL SBDB.<br/>"
                "Colunas auxiliares de resumo (U–W / Unnamed) são ignoradas automaticamente na importação."
            ),
            "planner": (
                "Elementos orbitais e efemérides fornecidos pelo NASA/JPL Small-Body Database (SBDB) e sistema Horizons.<br/>"
                "Tempo sideral e transformações de coordenadas horizontais calculados com Astropy &amp; Astroplan, "
                "com base nos algoritmos do livro &ldquo;Astronomical Algorithms&rdquo;, de Jean Meeus.<br/>"
                "Massa de ar atmosférica estimada em relação à profundidade óptica no zênite."
            ),
            "register": (
                "Registros estruturados para Observacoes_Astro.xlsx e Google Sheets (st-gsheets-connection).<br/>"
                "A validação de coordenadas segue a notação equatorial sexagesimal (RA/Dec, ICRS/J2000) descrita por Jean Meeus.<br/>"
                "Colunas auxiliares de resumo (U–W / Unnamed) são ignoradas com segurança na importação."
            ),
            "links": (
                "Modelos de forma 3D e estados de rotação fornecidos pelo DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).<br/>"
                "Registros fotométricos de curvas de luz mantidos pelo ALCDEF (Asteroid Lightcurve Data Exchange Format).<br/>"
                "Elementos orbitais fornecidos pelo MPC (Minor Planet Center). Catálogo estelar UCAC4 e Gaia via VizieR (CDS, Estrasburgo)."
            ),
            "group_articles": (
                "Links colaborativos de manuscritos (Overleaf &amp; Google Drive) gerenciados exclusivamente por nicoli.rocha@unesp.br.<br/>"
                "Lista de acesso salva em group_articles.json; ative Streamlit OIDC (st.login / st.user.email) "
                "para autenticação Google verificada no servidor em deploys públicos."
            ),
            "references": (
                "Metadados bibliográficos obtidos das APIs OpenAlex e arXiv (busca por título).<br/>"
                "Verifique sempre DOIs, autores, periódicos e versões dos dados antes da citação."
            ),
            "acknowledgments": (
                "Lista de coautores compilada diretamente a partir das 6 publicações enviadas pelo Grupo ORION.<br/>"
                "Currículos Lattes e vínculos institucionais incluídos apenas quando confirmados em fontes acadêmicas oficiais.<br/>"
                "Itens pendentes permanecem marcados como &ldquo;A confirmar&rdquo; até validação pela equipe."
            ),
        },
    },
    "en": {
        "authorship": "Author",
        "source_line": "Active source: **{source}** • Auxiliary U/V/W columns ignored automatically on read.",
        "source_line_html": "Active source: <strong>{source}</strong> • Auxiliary U/V/W columns ignored automatically on read.",
        "tabs": [
            "📊 Dashboard & Summary",
            "📚 Catalog & History",
            "🌌 Visibility Planner",
            "➕ Add Records",
            "🔗 DAMIT & ALCDEF",
            "🤝 Group Papers",
            "📄 References",
            "💙 Acknowledgments & ORION",
        ],
        "ack_title": "💙 Acknowledgments & ORION Group",
        "ack_subtitle": "Recognizing everyone who makes each observation, model, and publication possible.",
        "ack_body": (
            "We sincerely thank all **collaborators, astronomers, researchers, professors, amateur astronomers, "
            "students, and scientists** who contribute observations, analyses, modeling, discussions, and scientific "
            "support to the **ORION Group**."
        ),
        "ack_pending_note": (
            "Some Lattes CV links and affiliations are marked as **To be confirmed** to avoid inaccurate data. "
            "Edit `streamlit/orion_i18n.py` (or share the missing details) to complete the directory."
        ),
        "ack_search": "Filter by name, citation format, or institution:",
        "ack_members_heading": "ORION Group Members & Collaborators",
        "ack_pubs_heading": "ORION Group Reference Publications",
        "ack_col_name": "Full Name",
        "ack_col_cited": "Cited as",
        "ack_col_lattes": "Lattes CV",
        "ack_col_inst": "Institution",
        "ack_col_pubs": "Pub.",
        "ack_lattes_pending": "To be confirmed",
        "attributions": {
            "dashboard": (
                "Observation logs and target catalog curated by Nicoli Rocha (Observacoes_Astro.xlsx).<br/>"
                "Visual summaries and session aggregations generated locally from the group's database.<br/>"
                "Platform developed for observational campaigns of minor bodies (OPD, Goytacazes, OASI)."
            ),
            "catalog": (
                "Object catalog, observatory coordinates, and session logs sourced from Observacoes_Astro.xlsx.<br/>"
                "Optional orbital reference metadata cross-checked via the MPC (Minor Planet Center) and JPL SBDB.<br/>"
                "Auxiliary summary columns (U–W / Unnamed) are filtered out automatically on import."
            ),
            "planner": (
                "Orbital elements and ephemerides provided by the NASA/JPL Small-Body Database (SBDB) and Horizons System.<br/>"
                "Sidereal time and horizontal coordinate transformations computed with Astropy &amp; Astroplan, "
                "based on algorithms presented in &ldquo;Astronomical Algorithms&rdquo; by Jean Meeus.<br/>"
                "Atmospheric airmass estimated relative to zenith optical depth."
            ),
            "register": (
                "Database records structured for Observacoes_Astro.xlsx and Google Sheets (st-gsheets-connection).<br/>"
                "Coordinate validation follows equatorial sexagesimal notation (RA/Dec, ICRS/J2000) as described by Jean Meeus.<br/>"
                "Auxiliary summary columns (U–W / Unnamed) are safely ignored during import."
            ),
            "links": (
                "3D asteroid shape models and spin states provided by DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).<br/>"
                "Lightcurve photometry records archived by ALCDEF (Asteroid Lightcurve Data Exchange Format).<br/>"
                "Orbital elements provided by the MPC (Minor Planet Center). "
                "UCAC4 star catalog via VizieR as provided by the Strasbourg astronomical Data Center."
            ),
            "group_articles": (
                "Collaborative manuscript links (Overleaf &amp; Google Drive) managed exclusively by nicoli.rocha@unesp.br.<br/>"
                "Access control list stored in group_articles.json; enable Streamlit OIDC (st.login / st.user.email) "
                "for server-verified Google authentication in public deployments."
            ),
            "references": (
                "Published literature metadata retrieved from OpenAlex and arXiv APIs (title-matching query).<br/>"
                "Always verify DOIs, authors, journal metadata, and dataset versions prior to citation."
            ),
            "acknowledgments": (
                "Co-author list compiled directly from the 6 publications provided by the ORION Group.<br/>"
                "Lattes CV links and institutional affiliations listed only when verified from official academic sources.<br/>"
                "Pending items remain marked as &ldquo;To be confirmed&rdquo; until validated by the team."
            ),
        },
    },
    "es": {
        "authorship": "Autoría",
        "source_line": "Fuente activa: **{source}** • Columnas auxiliares U/V/W ignoradas automáticamente al leer.",
        "source_line_html": "Fuente activa: <strong>{source}</strong> • Columnas auxiliares U/V/W ignoradas automáticamente al leer.",
        "tabs": [
            "📊 Panel y Resumen",
            "📚 Catálogo e Historial",
            "🌌 Planificador de Visibilidad",
            "➕ Nuevos Registros",
            "🔗 DAMIT & ALCDEF",
            "🤝 Artículos del Grupo",
            "📄 Referencias",
            "💙 Agradecimientos y ORION",
        ],
        "ack_title": "💙 Agradecimientos y Grupo ORION",
        "ack_subtitle": "Reconocimiento a quienes hacen posible cada observación, modelo y publicación.",
        "ack_body": (
            "Agradecemos profundamente a todos los **colaboradores, astrónomos, investigadores, profesores, "
            "astrónomos aficionados, estudiantes y científicos** que contribuyen con observaciones, análisis, modelado, "
            "discusiones y apoyo científico al **Grupo ORION**."
        ),
        "ack_pending_note": (
            "Algunos enlaces de Currículo Lattes e instituciones siguen marcados como **Por confirmar** para evitar "
            "datos incorrectos. Edite `streamlit/orion_i18n.py` (o envíe los datos faltantes) para completar la lista."
        ),
        "ack_search": "Filtrar por nombre, forma de cita o institución:",
        "ack_members_heading": "Miembros y Colaboradores del Grupo ORION",
        "ack_pubs_heading": "Publicaciones de Referencia del Grupo ORION",
        "ack_col_name": "Nombre Completo",
        "ack_col_cited": "Cómo se cita",
        "ack_col_lattes": "Currículo Lattes",
        "ack_col_inst": "Institución vinculada",
        "ack_col_pubs": "Pub.",
        "ack_lattes_pending": "Por confirmar",
        "attributions": {
            "dashboard": (
                "Registros observacionales y catálogo organizados por Nicoli Rocha (Observacoes_Astro.xlsx).<br/>"
                "Resúmenes visuales y agregaciones generados localmente a partir de la base de datos del grupo.<br/>"
                "Plataforma desarrollada para campañas observacionales de cuerpos menores (OPD, Goytacazes, OASI)."
            ),
            "catalog": (
                "Catálogo de objetos, coordenadas de observatorios e historial obtenidos de Observacoes_Astro.xlsx.<br/>"
                "Metadatos orbitales opcionales verificados vía MPC (Minor Planet Center) y NASA/JPL SBDB.<br/>"
                "Las columnas auxiliares de resumen (U–W / Unnamed) se ignoran automáticamente al importar."
            ),
            "planner": (
                "Elementos orbitales y efemérides proporcionados por NASA/JPL Small-Body Database (SBDB) y el sistema Horizons.<br/>"
                "Tiempo sidéreo y transformaciones de coordenadas horizontales calculados con Astropy &amp; Astroplan, "
                "basados en &ldquo;Astronomical Algorithms&rdquo; de Jean Meeus.<br/>"
                "Masa de aire atmosférica estimada respecto a la profundidad óptica en el cenit."
            ),
            "register": (
                "Registros estructurados para Observacoes_Astro.xlsx y Google Sheets (st-gsheets-connection).<br/>"
                "La validación de coordenadas sigue la notación ecuatorial sexagesimal (RA/Dec, ICRS/J2000) descrita por Jean Meeus.<br/>"
                "Las columnas auxiliares de resumen (U–W / Unnamed) se ignoran de forma segura al importar."
            ),
            "links": (
                "Modelos de forma 3D y estados de rotación proporcionados por DAMIT (Database of Asteroid Models from Inversion Techniques, Charles University).<br/>"
                "Registros fotométricos de curvas de luz archivados en ALCDEF (Asteroid Lightcurve Data Exchange Format).<br/>"
                "Elementos orbitales proporcionados por el MPC (Minor Planet Center). Catálogo estelar UCAC4 y Gaia vía VizieR (CDS, Estrasburgo)."
            ),
            "group_articles": (
                "Enlaces colaborativos de manuscritos (Overleaf &amp; Google Drive) gestionados exclusivamente por nicoli.rocha@unesp.br.<br/>"
                "Lista de acceso guardada en group_articles.json; active Streamlit OIDC (st.login / st.user.email) "
                "para autenticación Google verificada en servidor en despliegues públicos."
            ),
            "references": (
                "Metadatos bibliográficos obtenidos de las APIs OpenAlex y arXiv (búsqueda por título).<br/>"
                "Verifique siempre los DOI, autores, revistas y versiones de los datos antes de citar."
            ),
            "acknowledgments": (
                "Lista de coautores compilada directamente a partir de las 6 publicaciones enviadas por el Grupo ORION.<br/>"
                "Currículos Lattes y afiliaciones institucionales incluidos únicamente cuando fueron verificados en fuentes oficiales.<br/>"
                "Los datos pendientes permanecen marcados como &ldquo;Por confirmar&rdquo; hasta validación del equipo."
            ),
        },
    },
}

ORION_MEMBERS: List[Dict[str, object]] = [
    {"nome": "André Amarante Luiz", "citacao": "AMARANTE, A. / A. Amarante", "lattes": "http://lattes.cnpq.br/6921252721240173", "instituicao": "UNESP — Faculdade de Engenharia e Ciências (Guaratinguetá, SP)", "pubs": 6},
    {"nome": "Alessandra Ferraz da Silva Ferreira", "citacao": "FERREIRA, A. / AFS Ferreira", "lattes": "", "instituicao": "UNESP — Faculdade de Engenharia e Ciências (Guaratinguetá, SP)", "pubs": 5},
    {"nome": "Filipe Vieira de Melo Monteiro", "citacao": "MONTEIRO, F. / F. Monteiro", "lattes": "", "instituicao": "Observatório Nacional (ON/MCTI, Rio de Janeiro, RJ)", "pubs": 4},
    {"nome": "Caio E. S. Gomes", "citacao": "GOMES, C. / C. GOMES / CES Gomes", "lattes": "", "instituicao": "UNESP — Faculdade de Engenharia e Ciências (Guaratinguetá, SP)", "pubs": 4},
    {"nome": "Leonardo Braga", "citacao": "BRAGA, L. / L. Braga", "lattes": "", "instituicao": "UNESP — Faculdade de Engenharia e Ciências (Guaratinguetá, SP)", "pubs": 3},
    {"nome": "Allan Kardec de Almeida Junior", "citacao": "DE ALMEIDA, A. K. / AK de Almeida", "lattes": "", "instituicao": "Universidade dos Açores (Portugal) / INPE", "pubs": 3},
    {"nome": "Nicoli Rocha Santos", "citacao": "ROCHA, Nicoli", "lattes": "", "instituicao": "UNESP (Guaratinguetá, SP) / IFSP Caraguatatuba", "pubs": 1},
    {"nome": "Antonio Fernando Bertachini de Almeida Prado", "citacao": "AFBA Prado", "lattes": "http://lattes.cnpq.br/7340081273816424", "instituicao": "INPE — Instituto Nacional de Pesquisas Espaciais", "pubs": 2},
    {"nome": "Leonardo Barbosa Torres dos Santos", "citacao": "LBT Santos", "lattes": "", "instituicao": "INPE / Colaboração", "pubs": 2},
    {"nome": "Eva Tresaco", "citacao": "TRESACO, EVA / E. TRESACO", "lattes": "", "instituicao": "University of Zaragoza (Espanha)", "pubs": 2},
    {"nome": "Diogo Merguizo Sanchez", "citacao": "DM Sanchez", "lattes": "", "instituicao": "University of Oklahoma (EUA) / ex-INPE", "pubs": 1},
    {"nome": "Luis Ceranto", "citacao": "L. Ceranto", "lattes": "", "instituicao": "UNESP — Guaratinguetá, SP", "pubs": 1},
    {"nome": "Maria Martins", "citacao": "M. Martins", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "José D. Gutiérrez", "citacao": "GUTIÉRREZ, JOSÉ D.", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "Andreza Martin", "citacao": "MARTIN, ANDREZA", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "Duncan Lyster", "citacao": "LYSTER, DUNCAN", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "Gabriel Damilano", "citacao": "DAMILANO, GABRIEL", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "Leonardo Barbosa", "citacao": "BARBOSA, LEONARDO", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "E. V. M. Andrade", "citacao": "EVM Andrade", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "A. L. S. Barros", "citacao": "ALS Barros", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "K. G. F. Santos", "citacao": "KGF Santos", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "G. M. Fernandes", "citacao": "GM Fernandes", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "R. I. S. Bastos", "citacao": "RIS Bastos", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "N. B. Lima", "citacao": "NB Lima", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "H. C. B. Nascimento", "citacao": "HCB Nascimento", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
    {"nome": "N. B. D. Lima", "citacao": "NBD Lima", "lattes": "", "instituicao": "A confirmar", "pubs": 1},
]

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
