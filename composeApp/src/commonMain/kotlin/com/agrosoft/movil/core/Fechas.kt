package com.agrosoft.movil.core

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

private val meses = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)
private val dias = listOf(
    "lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo"
)

/** Fecha de hoy en formato ISO (AAAA-MM-DD). */
fun hoyIso(): String = Clock.System.now()
    .toLocalDateTime(TimeZone.currentSystemDefault())
    .date
    .toString()

/** Fecha larga y natural: "lunes 9 de diciembre de 2026". */
fun fechaLarga(iso: String?): String {
    if (iso.isNullOrBlank()) return "Sin fecha"
    return try {
        val fecha = LocalDate.parse(iso.take(10))
        val diaSemana = dias[fecha.dayOfWeek.ordinal]
        "$diaSemana ${fecha.dayOfMonth} de ${meses[fecha.monthNumber - 1]} de ${fecha.year}"
    } catch (_: Exception) {
        iso.take(10)
    }
}

/** Fecha corta: 09/12/2026. */
fun fechaCorta(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val fecha = LocalDate.parse(iso.take(10))
        "${fecha.dayOfMonth.toString().padStart(2, '0')}/" +
            "${fecha.monthNumber.toString().padStart(2, '0')}/${fecha.year}"
    } catch (_: Exception) {
        iso.take(10)
    }
}

/** Solo el dia y el mes, ideal para separadores de historial. */
fun diaMes(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val fecha = LocalDate.parse(iso.take(10))
        "${fecha.dayOfMonth} de ${meses[fecha.monthNumber - 1]}"
    } catch (_: Exception) {
        iso.take(10)
    }
}

fun horaCorta(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val instant = Instant.parse(iso)
        val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        "${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}"
    } catch (_: Exception) {
        ""
    }
}

/** Texto amigable: "Hace un momento", "Ayer", "Hace 3 dias". */
fun fechaRelativa(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return try {
        val instant = Instant.parse(iso)
        val ahora = Clock.System.now()
        val minutos = (ahora - instant).inWholeMinutes
        when {
            minutos < 1 -> "Hace un momento"
            minutos < 60 -> "Hace $minutos min"
            minutos < 1440 -> "Hace ${minutos / 60} h"
            minutos < 2880 -> "Ayer"
            minutos < 10080 -> "Hace ${minutos / 1440} dias"
            else -> fechaCorta(iso)
        }
    } catch (_: Exception) {
        fechaCorta(iso)
    }
}

/** Convierte millis de un selector de fecha a ISO (AAAA-MM-DD). */
fun millisAIso(millis: Long): String =
    Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.UTC)
        .date
        .toString()

/** Convierte una fecha ISO a millis (mediodia UTC para evitar saltos). */
fun isoAMillis(iso: String?): Long? {
    if (iso.isNullOrBlank()) return null
    return try {
        LocalDate.parse(iso.take(10))
            .atStartOfDayIn(TimeZone.UTC)
            .toEpochMilliseconds()
    } catch (_: Exception) {
        null
    }
}

