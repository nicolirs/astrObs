package com.example.data

enum class OrionRole {
    RESEARCHER,
    STUDENT,
}

data class OrionMember(
    val fullName: String,
    val institution: String,
    val lattesUrl: String,
    val role: OrionRole,
)

data class OrionPublication(
    val title: String,
    val authors: String,
    val venue: String,
    val year: String,
)

object OrionTeamData {
    const val GROUP_SITE_URL = "https://sites.google.com/view/orionunesp/"

    val researchers: List<OrionMember> = listOf(
        OrionMember(
            fullName = "André Amarante",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/6921252721240173",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Jadilene Xavier",
            institution = "IFAL",
            lattesUrl = "https://lattes.cnpq.br/3012257208008482",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Filipe Monteiro",
            institution = "Observatório Nacional (ON)",
            lattesUrl = "https://lattes.cnpq.br/2712939147694112",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Alessandra Ferreira",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/9383044566813967",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Marçal Evangelista",
            institution = "UEFS",
            lattesUrl = "https://busca-cv-lattes.cnpq.br/curriculo/9028132638049706",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Allan Kardec Jr.",
            institution = "UC",
            lattesUrl = "https://lattes.cnpq.br/3206403860767848",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Leonardo Torres",
            institution = "UPE",
            lattesUrl = "https://busca-cv-lattes.cnpq.br/curriculo/2800034267415426",
            role = OrionRole.RESEARCHER,
        ),
        OrionMember(
            fullName = "Nelson Callegari Jr.",
            institution = "UNESP-IGCE",
            lattesUrl = "https://busca-cv-lattes.cnpq.br/curriculo/7742543971562811",
            role = OrionRole.RESEARCHER,
        ),
    )

    val students: List<OrionMember> = listOf(
        OrionMember(
            fullName = "Nicoli Rocha",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/5684662842650846",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Maria Martins",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/3229319251736564",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Leonardo Braga",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/9759217571165546",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Jessica Oliveira",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/7749629838815382",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Rayane Gago",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/3078400741352680",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Caio Gomes",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/7848903751045089",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Alesca Barbosa",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/9291708378257356",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Maria Antoniazzi",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/0174790485299917",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Eduardo Zanin",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/3434726803419002",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Samuel Zanini",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/9610506995809856",
            role = OrionRole.STUDENT,
        ),
        OrionMember(
            fullName = "Isabelly Sacilotti",
            institution = "UNESP-FEG",
            lattesUrl = "https://lattes.cnpq.br/8758320860501155",
            role = OrionRole.STUDENT,
        ),
    )

    val allMembers: List<OrionMember> = researchers + students

    val publications: List<OrionPublication> = listOf(
        OrionPublication(
            title = "Dynamical behavior and surface features of Large Super-Fast Rotator Near-Earth Asteroid (436724) 2011 UW158",
            authors = "GOMES, CAIO; AMARANTE, ANDRE; MONTEIRO, FILIPE; FERREIRA, ALESSANDRA; BRAGA, LEONARDO; DE ALMEIDA, A.K.; LYSTER, DUNCAN; ROCHA, Nicoli; DAMILANO, GABRIEL; BARBOSA, LEONARDO",
            venue = "Icarus, v. 462, p. 117340",
            year = "2027",
        ),
        OrionPublication(
            title = "Planar periodic orbit families around asteroid (16) Psyche",
            authors = "GUTIÉRREZ, JOSÉ D.; FERREIRA, ALESSANDRA; AMARANTE, ANDRE; TRESACO, EVA; MARTIN, ANDREZA",
            venue = "Icarus, v. 459, p. 117213",
            year = "2026",
        ),
        OrionPublication(
            title = "Surface Properties, Orbital Dynamics, and Thermophysical Modeling of the Primitive Asteroid (269) Justitia",
            authors = "L Braga, A Amarante, A Ferreira, F Monteiro, M Martins",
            venue = "The Planetary Science Journal, 7 (2), 46",
            year = "2026",
        ),
        OrionPublication(
            title = "A generalized dipole-segment model for the gravitational field of elongated bodies",
            authors = "AK de Almeida, AFS Ferreira, LBT Santos, F Monteiro, A Amarante, E Tresaco, DM Sanchez, C Gomes, AFBA Prado",
            venue = "Astronomy & Astrophysics, 706, A355",
            year = "2026",
        ),
        OrionPublication(
            title = "Equilibrium Points and Stability Analysis in Binary Asteroid Systems Using a Double Mass Dipole Model",
            authors = "AK de Almeida, LBT Santos, CES Gomes, EVM Andrade, ALS Barros, KGF Santos, GM Fernandes, F Monteiro, A Amarante, RIS Bastos, NB Lima, HCB Nascimento, NBD Lima, AFBA Prado",
            venue = "Advances in Space Research",
            year = "2026",
        ),
        OrionPublication(
            title = "Equilibrium points and surface dynamics about comet 67P/Churyumov–Gerasimenko",
            authors = "L Braga, A Amarante, A Ferreira, C Gomes, L Ceranto",
            venue = "The European Physical Journal Special Topics, 1–21",
            year = "—",
        ),
    )
}
