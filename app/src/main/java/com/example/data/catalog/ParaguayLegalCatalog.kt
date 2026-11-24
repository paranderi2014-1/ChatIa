package com.example.data.catalog

data class OfficialLegalPortal(
    val id: String,
    val title: String,
    val institution: String,
    val category: String,
    val url: String,
    val description: String
)

data class JudicialVenue(
    val id: String,
    val name: String,
    val circunscripcion: String,
    val region: String,
    val city: String,
    val address: String,
    val phone: String,
    val services: String,
    val latitude: Double,
    val longitude: Double
)

object ParaguayLegalCatalog {

    val fueros = listOf(
        "Todos",
        "Constitucional",
        "Civil y Comercial",
        "Penal",
        "Laboral",
        "Niñez y Adolescencia",
        "Administrativo"
    )

    val officialPortals = listOf(
        OfficialLegalPortal(
            id = "bacn",
            title = "BACN — Leyes Paraguayas",
            institution = "Biblioteca y Archivo del Congreso Nacional",
            category = "Legislación",
            url = "https://www.bacn.gov.py/leyes-paraguayas",
            description = "Repositorio oficial de leyes vigentes, Constitución Nacional y códigos de la República del Paraguay."
        ),
        OfficialLegalPortal(
            id = "pj_home",
            title = "Portal del Poder Judicial",
            institution = "Poder Judicial del Paraguay",
            category = "Institucional",
            url = "https://www.pj.gov.py/",
            description = "Portal central de noticias judiciales, circunscripciones, acordadas y servicios al ciudadano."
        ),
        OfficialLegalPortal(
            id = "csj_portal",
            title = "CSJ — Portal Ciudadano y Profesional",
            institution = "Corte Suprema de Justicia",
            category = "Gestión",
            url = "https://www.csj.gov.py/portal",
            description = "Acceso unificado a trámites en línea, consultas de causas y sistemas de la Corte Suprema."
        ),
        OfficialLegalPortal(
            id = "csj_gestion",
            title = "CSJ — Gestión Jurisdiccional",
            institution = "Corte Suprema de Justicia",
            category = "Gestión",
            url = "https://www.csj.gov.py/gestion/",
            description = "Herramientas de seguimiento de expedientes, estadísticas y gestión administrativa judicial."
        ),
        OfficialLegalPortal(
            id = "csj_jurisprudencia",
            title = "CSJ — Jurisprudencia",
            institution = "Corte Suprema de Justicia",
            category = "Jurisprudencia",
            url = "https://www.csj.gov.py/jurisprudencia/",
            description = "Buscador oficial de Acuerdos y Sentencias de las Salas Constitucional, Civil y Penal."
        ),
        OfficialLegalPortal(
            id = "csj_legislacion",
            title = "CSJ — Legislación y Acordadas",
            institution = "Corte Suprema de Justicia",
            category = "Legislación",
            url = "https://www.csj.gov.py/legislacion/",
            description = "Digesto normativo de acordadas reglamentarias, resoluciones y legislación compilada por la CSJ."
        ),
        OfficialLegalPortal(
            id = "csj_login",
            title = "Expediente Judicial Electrónico",
            institution = "Aplicaciones CSJ",
            category = "Trámites",
            url = "https://apps.csj.gov.py/login",
            description = "Acceso autenticado para abogados y auxiliares de justicia al sistema de trámites electrónicos."
        ),
        OfficialLegalPortal(
            id = "csj_ingresos",
            title = "Ingresos Judiciales CSJ",
            institution = "Aplicaciones CSJ",
            category = "Trámites",
            url = "https://apps.csj.gov.py/ingresos-judiciales",
            description = "Liquidación y pago de tasas judiciales, antecedentes y aranceles del Poder Judicial."
        )
    )

    val judicialVenues = listOf(
        JudicialVenue(
            id = "palacio_asuncion",
            name = "Palacio de Justicia de Asunción (CSJ)",
            circunscripcion = "1ª Circunscripción — Capital",
            region = "Capital y Central",
            city = "Asunción",
            address = "Avda. Carlos Antonio López e/ Testanova y Dr. Mariano Molas",
            phone = "+595 21 439 4000 · Infojusticia 0800-118-100",
            services = "Corte Suprema de Justicia, Salas Constitucional/Civil/Penal, Tribunales y Juzgados de Capital",
            latitude = -25.2903,
            longitude = -57.6512
        ),
        JudicialVenue(
            id = "san_lorenzo",
            name = "Palacio de Justicia de San Lorenzo",
            circunscripcion = "16ª Circunscripción — Central",
            region = "Capital y Central",
            city = "San Lorenzo",
            address = "Ruta Mcal. Estigarribia y Saturio Ríos",
            phone = "+595 21 577 800",
            services = "Sede central del Departamento Central: Juzgados Civiles, Penales, Laborales y Niñez",
            latitude = -25.3426,
            longitude = -57.5089
        ),
        JudicialVenue(
            id = "luque",
            name = "Juzgados de Luque",
            circunscripcion = "16ª Circunscripción — Central",
            region = "Capital y Central",
            city = "Luque",
            address = "Calle Sportivo Luqueño y Balderrama",
            phone = "+595 21 642 350",
            services = "Juzgados de Primera Instancia y Juzgado de Paz",
            latitude = -25.2667,
            longitude = -57.4867
        ),
        JudicialVenue(
            id = "cde",
            name = "Palacio de Justicia de Ciudad del Este",
            circunscripcion = "6ª Circunscripción — Alto Paraná",
            region = "Región Oriental",
            city = "Ciudad del Este",
            address = "Avda. Bernardino Caballero y Rogelio Benítez, Área 1",
            phone = "+595 61 501 235",
            services = "Tribunales de Apelación y Juzgados de Primera Instancia de Alto Paraná",
            latitude = -25.5163,
            longitude = -54.6111
        ),
        JudicialVenue(
            id = "encarnacion",
            name = "Palacio de Justicia de Encarnación",
            circunscripcion = "3ª Circunscripción — Itapúa",
            region = "Región Oriental",
            city = "Encarnación",
            address = "Calle Jorge Memmel y Cerro Corá",
            phone = "+595 71 202 800",
            services = "Tribunales de Apelación, Juzgados Civiles, Penales y Niñez de Itapúa",
            latitude = -27.3306,
            longitude = -55.8667
        ),
        JudicialVenue(
            id = "villarrica",
            name = "Palacio de Justicia de Villarrica",
            circunscripcion = "2ª Circunscripción — Guairá",
            region = "Región Oriental",
            city = "Villarrica",
            address = "Mcal. Estigarribia y R.I. 2 de Mayo",
            phone = "+595 541 42 560",
            services = "Sede Judicial de Guairá, Tribunales y Juzgados de Paz",
            latitude = -25.7495,
            longitude = -56.4352
        ),
        JudicialVenue(
            id = "coronel_oviedo",
            name = "Palacio de Justicia de Coronel Oviedo",
            circunscripcion = "7ª Circunscripción — Caaguazú",
            region = "Región Oriental",
            city = "Coronel Oviedo",
            address = "Avda. Defensores del Chaco y Juan E. O'Leary",
            phone = "+595 521 202 450",
            services = "Sede Judicial de Caaguazú",
            latitude = -25.4444,
            longitude = -56.4403
        ),
        JudicialVenue(
            id = "concepcion",
            name = "Palacio de Justicia de Concepción",
            circunscripcion = "4ª Circunscripción — Concepción",
            region = "Norte y Chaco",
            city = "Concepción",
            address = "Presidente Franco y Mariscal López",
            phone = "+595 331 242 230",
            services = "Tribunales y Juzgados de Primera Instancia de Concepción",
            latitude = -23.4064,
            longitude = -57.4411
        ),
        JudicialVenue(
            id = "pjc",
            name = "Palacio de Justicia de Pedro Juan Caballero",
            circunscripcion = "5ª Circunscripción — Amambay",
            region = "Norte y Chaco",
            city = "Pedro Juan Caballero",
            address = "Avda. Tte. Herrero y Blas Garay",
            phone = "+595 336 272 190",
            services = "Sede Judicial de Amambay",
            latitude = -22.5472,
            longitude = -55.7333
        ),
        JudicialVenue(
            id = "pilar",
            name = "Palacio de Justicia de Pilar",
            circunscripcion = "8ª Circunscripción — Ñeembucú",
            region = "Región Oriental",
            city = "Pilar",
            address = "14 de Mayo y Juan B. Alberdi",
            phone = "+595 786 232 140",
            services = "Sede Judicial de Ñeembucú",
            latitude = -26.8686,
            longitude = -58.2939
        ),
        JudicialVenue(
            id = "caacupe",
            name = "Palacio de Justicia de Caacupé",
            circunscripcion = "13ª Circunscripción — Cordillera",
            region = "Región Oriental",
            city = "Caacupé",
            address = "Ruta PY02 Km 54, Barrio Tupãsy Ykuá",
            phone = "+595 511 242 600",
            services = "Sede Judicial de Cordillera",
            latitude = -25.3858,
            longitude = -57.1408
        ),
        JudicialVenue(
            id = "villa_hayes",
            name = "Palacio de Justicia de Villa Hayes",
            circunscripcion = "14ª Circunscripción — Presidente Hayes",
            region = "Norte y Chaco",
            city = "Villa Hayes",
            address = "Avda. Mcal. López y Tte. Fleitas",
            phone = "+595 226 262 310",
            services = "Sede Judicial del Bajo Chaco",
            latitude = -25.0931,
            longitude = -57.5236
        ),
        JudicialVenue(
            id = "filadelfia",
            name = "Palacio de Justicia de Filadelfia",
            circunscripcion = "17ª Circunscripción — Boquerón",
            region = "Norte y Chaco",
            city = "Filadelfia",
            address = "Avda. Hindenburg e/ Trébol",
            phone = "+595 491 432 210",
            services = "Sede Judicial del Chaco Central",
            latitude = -22.3394,
            longitude = -60.0314
        )
    )
}
