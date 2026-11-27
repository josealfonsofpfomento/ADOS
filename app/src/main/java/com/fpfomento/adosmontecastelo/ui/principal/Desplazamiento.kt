package com.fpfomento.adosmontecastelo.ui.principal

/** Tramo horario de un desplazamiento (modelo de datos de la T1). */
data class Horario(val desde: String, val hasta: String)

/** Desplazamiento de la unidad móvil de donación (modelo de datos de la T1). */
data class Desplazamiento(
    val id: String,
    val fecha: String,
    val area: String,
    val concello: String,
    val lugar: String,
    val ubicacion: String,
    val horarios: List<Horario>,
    val provisional: Boolean = false,
)

/** Datos de prueba basados en la API ados-desplazamientos. Se sustituirán por datos reales en la T5. */
val desplazamientosDePrueba = listOf(
    Desplazamiento(
        id = "2026-11-12-zas",
        fecha = "12/11/2026",
        area = "A Coruña e CEE",
        concello = "Zas",
        lugar = "Zas",
        ubicacion = "Diante do Centro Social",
        horarios = listOf(Horario("10:00", "14:00")),
    ),
    Desplazamiento(
        id = "2026-11-12-zas-2",
        fecha = "12/11/2026",
        area = "A Coruña e CEE",
        concello = "Zas",
        lugar = "Baio (Zas)",
        ubicacion = "No Cruzamento da Estrada a Laxe",
        horarios = listOf(Horario("16:15", "21:00")),
    ),
    Desplazamiento(
        id = "2026-11-13-lugo",
        fecha = "13/11/2026",
        area = "Lugo",
        concello = "Lugo",
        lugar = "Lugo",
        ubicacion = "Praza de Santo Domingo",
        horarios = listOf(Horario("10:00", "14:00"), Horario("17:00", "21:00")),
    ),
    Desplazamiento(
        id = "2026-11-16-vigo",
        fecha = "16/11/2026",
        area = "Vigo",
        concello = "Vigo",
        lugar = "Vigo",
        ubicacion = "Diante do Hospital Álvaro Cunqueiro",
        horarios = listOf(Horario("09:30", "14:30")),
        provisional = true,
    ),
    Desplazamiento(
        id = "2026-11-17-ourense",
        fecha = "17/11/2026",
        area = "Ourense",
        concello = "Ourense",
        lugar = "Ourense",
        ubicacion = "Parque de San Lázaro",
        horarios = listOf(Horario("10:00", "13:30"), Horario("16:30", "20:30")),
    ),
    Desplazamiento(
        id = "2026-11-18-pontevedra",
        fecha = "18/11/2026",
        area = "Pontevedra e O Salnés",
        concello = "Pontevedra",
        lugar = "Pontevedra",
        ubicacion = "Praza da Peregrina",
        horarios = listOf(Horario("10:00", "14:00")),
    ),
)
