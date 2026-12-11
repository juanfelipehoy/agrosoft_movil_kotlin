package com.agrosoft.movil.ui.perfil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.domain.Resumen
import com.agrosoft.movil.domain.Usuario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val auth: AuthRepository,
    private val settings: SettingsStore,
    actividades: ActividadRepository
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = auth.usuario
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val resumen: StateFlow<Resumen> = actividades.resumen
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Resumen())

    val baseUrl: StateFlow<String> = auth.baseUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val ultimaSync: StateFlow<String?> = auth.ultimaSync
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var guardando by mutableStateOf(false)
        private set
    var mensajeError by mutableStateOf<String?>(null)
        private set
    var mensajeOk by mutableStateOf<String?>(null)
        private set
    var probandoServidor by mutableStateOf(false)
        private set

    fun limpiarMensajes() {
        mensajeError = null
        mensajeOk = null
    }

    fun guardarPerfil(
        nombre: String,
        apellido: String,
        telefono: String,
        onListo: () -> Unit
    ) {
        if (guardando) return
        guardando = true
        mensajeError = null
        viewModelScope.launch {
            try {
                auth.actualizarPerfil(nombre, apellido, telefono)
                mensajeOk = "Datos actualizados."
                onListo()
            } catch (e: Exception) {
                mensajeError = e.mensajeUsuario()
            } finally {
                guardando = false
            }
        }
    }

    fun guardarServidor(url: String, onListo: () -> Unit) {
        viewModelScope.launch {
            auth.guardarServidor(url)
            mensajeOk = "Dirección del servidor guardada."
            onListo()
        }
    }

    fun probarServidor(url: String) {
        if (probandoServidor) return
        probandoServidor = true
        mensajeError = null
        mensajeOk = null
        viewModelScope.launch {
            try {
                if (auth.probarServidor(url)) {
                    auth.guardarServidor(url)
                    mensajeOk = "Conectado. El servidor respondió bien."
                } else {
                    mensajeError = "No pudimos conectar con esa dirección."
                }
            } finally {
                probandoServidor = false
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            auth.cerrarSesion()
        }
    }
}
