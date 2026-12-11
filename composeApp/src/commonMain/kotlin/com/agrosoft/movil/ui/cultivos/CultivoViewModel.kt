package com.agrosoft.movil.ui.cultivos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.domain.Cultivo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CultivoViewModel(
    private val repo: CultivoRepository
) : ViewModel() {

    val cultivos: StateFlow<List<Cultivo>> = repo.todos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun limpiarError() {
        error = null
    }

    fun crear(
        nombre: String,
        variedad: String,
        area: Double,
        unidad: String,
        fechaSiembra: String?,
        notas: String,
        foto: ByteArray?,
        onListo: () -> Unit
    ) {
        if (guardando) return
        guardando = true
        error = null
        viewModelScope.launch {
            try {
                repo.crear(nombre, variedad, area, unidad, fechaSiembra, notas, foto)
                onListo()
            } catch (e: Exception) {
                error = e.mensajeUsuario()
            } finally {
                guardando = false
            }
        }
    }

    fun eliminar(clientUuid: String, onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                repo.eliminar(clientUuid)
                onListo()
            } catch (e: Exception) {
                error = e.mensajeUsuario()
            }
        }
    }

    fun actualizar(
        cultivo: Cultivo,
        nombre: String,
        variedad: String,
        area: Double,
        unidad: String,
        fechaSiembra: String?,
        estado: String,
        notas: String,
        foto: ByteArray?,
        onListo: () -> Unit
    ) {
        if (guardando) return
        guardando = true
        error = null
        viewModelScope.launch {
            try {
                repo.actualizar(
                    clientUuid = cultivo.clientUuid,
                    nombre = nombre,
                    variedad = variedad,
                    area = area,
                    unidad = unidad,
                    fechaSiembra = fechaSiembra,
                    estado = estado,
                    notas = notas,
                    foto = foto
                )
                onListo()
            } catch (e: Exception) {
                error = e.mensajeUsuario()
            } finally {
                guardando = false
            }
        }
    }
}
