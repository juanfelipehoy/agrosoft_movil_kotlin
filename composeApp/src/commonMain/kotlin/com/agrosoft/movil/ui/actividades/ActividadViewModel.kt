package com.agrosoft.movil.ui.actividades

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.CultivoRepository
import com.agrosoft.movil.domain.Actividad
import com.agrosoft.movil.domain.Cultivo
import com.agrosoft.movil.domain.Resumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ActividadViewModel(
    private val repo: ActividadRepository,
    cultivosRepo: CultivoRepository
) : ViewModel() {

    val actividades: StateFlow<List<Actividad>> = repo.actividades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cultivos: StateFlow<List<Cultivo>> = cultivosRepo.cultivos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resumen: StateFlow<Resumen> = repo.resumen
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resumen())

    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun registrar(
        tipo: String,
        titulo: String,
        descripcion: String,
        cultivoClientUuid: String?,
        fecha: String,
        detalles: Map<String, String>,
        foto: ByteArray?,
        fotoDescripcion: String,
        onListo: () -> Unit
    ) {
        if (guardando) return
        guardando = true
        error = null
        viewModelScope.launch {
            try {
                repo.registrar(
                    tipo = tipo,
                    titulo = titulo,
                    descripcion = descripcion,
                    cultivoClientUuid = cultivoClientUuid,
                    fecha = fecha,
                    detalles = detalles,
                    foto = foto,
                    fotoDescripcion = fotoDescripcion
                )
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

    fun limpiarError() {
        error = null
    }
}
