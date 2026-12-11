package com.agrosoft.movil.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.agrosoft.movil.core.hoyIso
import com.agrosoft.movil.core.nuevoUuid
import com.agrosoft.movil.data.api.AgroApi
import com.agrosoft.movil.data.local.aDominio
import com.agrosoft.movil.data.photos.PhotoStore
import com.agrosoft.movil.db.AgroSoftDB
import com.agrosoft.movil.domain.Cultivo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CultivoRepository(
    private val db: AgroSoftDB,
    private val api: AgroApi,
    private val fotos: PhotoStore
) {
    val cultivos: Flow<List<Cultivo>> = db.agroSoftQueries.selectCultivos()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { filas -> filas.map { it.aDominio() } }

    val todos: Flow<List<Cultivo>> = db.agroSoftQueries.selectCultivosTodos()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { filas -> filas.map { it.aDominio() } }

    fun cultivo(clientUuid: String): Flow<Cultivo?> =
        db.agroSoftQueries.selectCultivoPorUuid(clientUuid)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { filas -> filas.firstOrNull()?.aDominio() }

    suspend fun crear(
        nombre: String,
        variedad: String,
        area: Double,
        unidad: String,
        fechaSiembra: String?,
        notas: String,
        foto: ByteArray?
    ): Cultivo {
        val uuid = nuevoUuid()
        val rutaFoto = foto?.let { fotos.guardar(it) }
        val ahora = hoyIso()
        db.agroSoftQueries.insertCultivo(
            clientUuid = uuid,
            serverId = null,
            nombre = nombre.trim(),
            variedad = variedad.trim().ifBlank { null },
            area = area,
            unidad = unidad,
            fotoUrl = null,
            fotoLocal = rutaFoto,
            fechaSiembra = fechaSiembra,
            estado = "creciendo",
            notas = notas.trim().ifBlank { null },
            totalActividades = 0,
            creadoEn = ahora,
            syncEstado = "pendiente"
        )
        return Cultivo(
            clientUuid = uuid,
            nombre = nombre.trim(),
            variedad = variedad.trim().ifBlank { null },
            area = area,
            unidad = unidad,
            fotoLocal = rutaFoto,
            fechaSiembra = fechaSiembra,
            notas = notas.trim().ifBlank { null },
            creadoEn = ahora,
            syncEstado = "pendiente"
        )
    }

    suspend fun actualizar(
        clientUuid: String,
        nombre: String,
        variedad: String,
        area: Double,
        unidad: String,
        fechaSiembra: String?,
        estado: String,
        notas: String,
        foto: ByteArray?
    ): Cultivo? {
        val actual = buscar(clientUuid) ?: return null
        val rutaFoto = foto?.let { fotos.guardar(it) } ?: actual.fotoLocal
        db.agroSoftQueries.actualizarCultivoLocal(
            nombre = nombre.trim(),
            variedad = variedad.trim().ifBlank { null },
            area = area,
            unidad = unidad,
            fotoLocal = rutaFoto,
            fechaSiembra = fechaSiembra,
            estado = estado,
            notas = notas.trim().ifBlank { null },
            clientUuid = clientUuid
        )
        return buscar(clientUuid)
    }

    /**
     * Elimina un cultivo junto con todas sus actividades. Si ya existen en el
     * servidor quedan marcados como 'eliminado' y SyncManager los borra allá
     * en la próxima sincronización; lo que nunca se subió se borra del teléfono.
     */
    suspend fun eliminar(clientUuid: String) {
        val fila = db.agroSoftQueries.selectCultivoPorUuid(clientUuid)
            .executeAsOneOrNull() ?: return
        fila.foto_local?.let { fotos.eliminar(it) }
        if (fila.server_id != null) {
            db.agroSoftQueries.marcarCultivoEliminado(clientUuid)
        } else {
            db.agroSoftQueries.eliminarCultivoPorUuid(clientUuid)
        }

        db.agroSoftQueries.selectActividadesPorCultivo(clientUuid)
            .executeAsList()
            .forEach { actividad ->
                actividad.foto_local?.let { fotos.eliminar(it) }
                if (actividad.server_id != null) {
                    db.agroSoftQueries.marcarActividadEliminada(actividad.client_uuid)
                } else {
                    db.agroSoftQueries.eliminarActividadPorUuid(actividad.client_uuid)
                }
            }
    }

    suspend fun buscar(clientUuid: String): Cultivo? =
        db.agroSoftQueries.selectCultivoPorUuid(clientUuid)
            .executeAsOneOrNull()
            ?.aDominio()

    suspend fun subirFotoPendiente(cultivo: Cultivo) {
        val local = cultivo.fotoLocal ?: return
        val serverId = cultivo.serverId ?: return
        val bytes = fotos.leer(local) ?: return
        val actualizado = api.subirFotoCultivo(serverId, bytes)
        db.agroSoftQueries.actualizarFotoCultivo(actualizado.fotoUrl, cultivo.clientUuid)
    }
}
