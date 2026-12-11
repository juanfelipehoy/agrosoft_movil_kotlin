package com.agrosoft.movil.domain

data class Usuario(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val telefono: String = "",
    val rol: String = "USER",
    val avatarUrl: String? = null
) {
    val nombreCompleto: String get() = "$nombre $apellido".trim()
    val iniciales: String
        get() = nombreCompleto.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "A" }
}

data class Cultivo(
    val clientUuid: String,
    val serverId: Int? = null,
    val nombre: String,
    val variedad: String? = null,
    val area: Double = 0.0,
    val unidad: String = "hectareas",
    val fotoUrl: String? = null,
    val fotoLocal: String? = null,
    val fechaSiembra: String? = null,
    val estado: String = "creciendo",
    val notas: String? = null,
    val totalActividades: Int = 0,
    val creadoEn: String? = null,
    val syncEstado: String = "synced"
) {
    val fotoMostrar: String? get() = fotoLocal ?: fotoUrl
    val pendienteSync: Boolean get() = syncEstado != "synced"
    val estadoLegible: String
        get() = when (estado.lowercase()) {
            "creciendo" -> "Creciendo"
            "floracion" -> "En floracion"
            "cosechado" -> "Cosechado"
            "enfermo" -> "Requiere atencion"
            else -> estado.replaceFirstChar { it.uppercase() }
        }
}

data class Evidencia(
    val id: Int = 0,
    val clientUuid: String? = null,
    val url: String? = null,
    val descripcion: String = "",
    val local: Boolean = false
)

data class Actividad(
    val clientUuid: String,
    val serverId: Int? = null,
    val cultivoClientUuid: String? = null,
    val cultivoNombre: String? = null,
    val titulo: String,
    val descripcion: String = "",
    val tipo: String,
    val estado: String = "realizada",
    val prioridad: String = "media",
    val fechaProgramada: String? = null,
    val fechaCreacion: String,
    val responsable: String = "",
    val detalles: Map<String, String> = emptyMap(),
    val evidencias: List<Evidencia> = emptyList(),
    val fotoLocal: String? = null,
    val syncEstado: String = "synced",
    val ultimoError: String? = null
) {
    val tipoLegible: String get() = tipoActividadLegible(tipo)
    val pendienteSync: Boolean get() = syncEstado != "synced"
    val fotoMostrar: String? get() = fotoLocal ?: evidencias.firstOrNull()?.url
}

fun tipoActividadLegible(tipo: String): String = when (tipo.lowercase()) {
    "siembra" -> "Siembra"
    "riego" -> "Riego"
    "fertilizacion" -> "Fertilizacion"
    "aplicacion" -> "Aplicacion"
    "poda" -> "Poda"
    "monitoreo" -> "Monitoreo"
    "cosecha" -> "Cosecha"
    else -> "Otra actividad"
}

data class Resumen(
    val cultivosActivos: Int = 0,
    val actividadesTotales: Int = 0,
    val pendientes: Int = 0,
    val pendientesSync: Int = 0
)

data class ConteoTipo(val tipo: String, val total: Int)

data class Sesion(val token: String, val usuario: Usuario)
