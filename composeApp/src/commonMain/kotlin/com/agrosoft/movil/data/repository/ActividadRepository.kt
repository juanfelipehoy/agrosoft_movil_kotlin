package com.agrosoft.movil.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.agrosoft.movil.core.nuevoUuid
import com.agrosoft.movil.data.local.aDominio
import com.agrosoft.movil.data.local.jsonApp
import com.agrosoft.movil.data.photos.PhotoStore
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.data.sync.SyncManager
import com.agrosoft.movil.db.AgroSoftDB
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.domain.ConteoTipo
import com.agrosoft.movil.domain.Resumen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString

class ActividadRepository(
    private val db: AgroSoftDB,
    private val fotos: PhotoStore,
    private val settings: SettingsStore,
    private val sync: SyncManager
) {
    val actividades: Flow<List<Actividad>> = db.agroSoftQueries.selectActividades()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { filas -> filas.map { it.aDominio() } }

    val recientes: Flow<List<Actividad>> = db.agroSoftQueries.selectActividadesRecientes()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { filas -> filas.map { it.aDominio() } }

    val conteos: Flow<List<ConteoTipo>> = db.agroSoftQueries.selectConteoPorTipo()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { filas -> filas.map { ConteoTipo(it.tipo, it.total.toInt()) } }

    val resumen: Flow<Resumen> = db.agroSoftQueries.selectResumen()
        .asFlow()
        .mapToOne(Dispatchers.Default)
        .map { fila ->
            Resumen(
                cultivosActivos = fila.cultivosActivos.toInt(),
                actividadesTotales = fila.actividadesTotales.toInt(),
                pendientes = fila.pendientes.toInt(),
                pendientesSync = fila.pendientesSync.toInt()
            )
        }

    fun actividadesDeCultivo(clientUuid: String): Flow<List<Actividad>> =
        db.agroSoftQueries.selectActividadesPorCultivo(clientUuid)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { filas -> filas.map { it.aDominio() } }

    val sincronizando = sync.sincronizando
    val ultimoResultado = sync.ultimoResultado
    val ultimaSync = settings.ultimaSync

    suspend fun sincronizar() = sync.sincronizar()

    suspend fun registrar(
        tipo: String,
        titulo: String,
        descripcion: String,
        cultivoClientUuid: String?,
        fecha: String,
        detalles: Map<String, String>,
        foto: ByteArray?,
        fotoDescripcion: String
    ): Actividad {
        val uuid = nuevoUuid()
        val rutaFoto = foto?.let { fotos.guardar(it) }
        val cultivo = cultivoClientUuid?.let {
            db.agroSoftQueries.selectCultivoPorUuid(it).executeAsOneOrNull()
        }
        val responsable = settings.usuario.first()?.nombreCompleto ?: ""
        val ahora = Clock.System.now().toString()

        db.agroSoftQueries.insertActividad(
            clientUuid = uuid,
            serverId = null,
            cultivoClientUuid = cultivoClientUuid,
            cultivoNombre = cultivo?.nombre,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            tipo = tipo,
            estado = "realizada",
            prioridad = "media",
            fechaProgramada = fecha,
            fechaCreacion = ahora,
            responsable = responsable,
            detallesJson = jsonApp.encodeToString(detalles),
            evidenciasJson = "[]",
            syncEstado = "pendiente",
            intentos = 0,
            ultimoError = null,
            fotoLocal = rutaFoto,
            fotoDescripcion = fotoDescripcion.trim().ifBlank { null },
            fotoClientUuid = if (rutaFoto != null) nuevoUuid() else null,
            fotoSubida = 0
        )

        return Actividad(
            clientUuid = uuid,
            cultivoClientUuid = cultivoClientUuid,
            cultivoNombre = cultivo?.nombre,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            tipo = tipo,
            fechaProgramada = fecha,
            fechaCreacion = ahora,
            responsable = responsable,
            detalles = detalles,
            fotoLocal = rutaFoto,
            syncEstado = "pendiente"
        )
    }

    /**
     * Elimina una actividad. Si ya existe en el servidor queda marcada como
     * 'eliminado' y SyncManager la borra allá en la próxima sincronización;
     * si nunca se subió se borra directamente del teléfono.
     */
    suspend fun eliminar(clientUuid: String) {
        val fila = db.agroSoftQueries.selectActividadPorUuid(clientUuid)
            .executeAsOneOrNull() ?: return
        fila.foto_local?.let { fotos.eliminar(it) }
        if (fila.server_id != null) {
            db.agroSoftQueries.marcarActividadEliminada(clientUuid)
        } else {
            db.agroSoftQueries.eliminarActividadPorUuid(clientUuid)
        }
    }

    suspend fun reintentar() {
        sync.sincronizar()
    }
}
