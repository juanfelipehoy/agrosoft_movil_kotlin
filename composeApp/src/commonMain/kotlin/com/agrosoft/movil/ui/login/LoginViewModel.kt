package com.agrosoft.movil.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agrosoft.movil.data.api.mensajeUsuario
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.data.sync.SyncScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LoginViewModel(
    private val auth: AuthRepository,
    private val settings: SettingsStore,
    private val scheduler: SyncScheduler
) : ViewModel() {

    var correo by mutableStateOf("")
    var password by mutableStateOf("")
    var nombre by mutableStateOf("")
    var apellido by mutableStateOf("")
    var telefono by mutableStateOf("")
    var esRegistro by mutableStateOf(false)
    var cargando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var verPassword by mutableStateOf(false)

    var mostrarServidor by mutableStateOf(false)
    var urlServidor by mutableStateOf("")
    var probandoServidor by mutableStateOf(false)
    var mensajeServidor by mutableStateOf<String?>(null)
    var servidorConectado by mutableStateOf(false)

    var mostrarRecuperar by mutableStateOf(false)
    var pasoRecuperar by mutableStateOf(1)
    var correoRecuperar by mutableStateOf("")
    var telefonoRecuperar by mutableStateOf("")
    var telefonoEnmascarado by mutableStateOf("")
    var passwordNueva by mutableStateOf("")
    var passwordConfirmar by mutableStateOf("")
    var verificandoCorreo by mutableStateOf(false)
    var verificandoTelefono by mutableStateOf(false)
    var cambiandoPassword by mutableStateOf(false)
    var mensajeRecuperacion by mutableStateOf<String?>(null)
    var errorRecuperacion by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            urlServidor = settings.baseUrl.first()
        }
    }

    fun cambiarModo(registro: Boolean) {
        esRegistro = registro
        error = null
    }

    fun entrar(onExito: () -> Unit) {
        if (cargando) return
        error = null

        if (correo.isBlank() || password.isBlank()) {
            error = "Escribe tu correo y tu contrasena."
            return
        }
        if (esRegistro) {
            if (nombre.isBlank() || apellido.isBlank()) {
                error = "Escribe tu nombre y tu apellido."
                return
            }
            if (password.length < 6) {
                error = "La contrasena necesita al menos 6 caracteres."
                return
            }
        }

        cargando = true
        viewModelScope.launch {
            try {
                if (esRegistro) {
                    auth.registrar(nombre, apellido, correo, password, telefono)
                } else {
                    auth.iniciarSesion(correo, password)
                }
                scheduler.programar()
                scheduler.sincronizarAhora()
                onExito()
            } catch (e: Exception) {
                error = e.mensajeUsuario()
            } finally {
                cargando = false
            }
        }
    }

    fun abrirServidor() {
        mostrarServidor = true
        mensajeServidor = null
        servidorConectado = false
        viewModelScope.launch { urlServidor = settings.baseUrlActual() }
    }

    fun cerrarServidor() {
        mostrarServidor = false
        mensajeServidor = null
    }

    fun probarServidor() {
        if (probandoServidor) return
        probandoServidor = true
        mensajeServidor = null
        viewModelScope.launch {
            try {
                servidorConectado = auth.probarServidor(urlServidor)
                if (servidorConectado) {
                    auth.guardarServidor(urlServidor)
                }
                mensajeServidor = if (servidorConectado) {
                    "Conectado. El servidor respondio bien."
                } else {
                    "No pudimos conectar. Revisa la direccion y la conexion del telefono."
                }
            } finally {
                probandoServidor = false
            }
        }
    }

    fun abrirRecuperar() {
        mostrarRecuperar = true
        pasoRecuperar = 1
        correoRecuperar = correo
        telefonoRecuperar = ""
        telefonoEnmascarado = ""
        passwordNueva = ""
        passwordConfirmar = ""
        mensajeRecuperacion = null
        errorRecuperacion = null
    }

    fun cerrarRecuperar() {
        mostrarRecuperar = false
        mensajeRecuperacion = null
        errorRecuperacion = null
    }

    fun continuarRecuperacion() {
        if (verificandoCorreo) return
        val correoLimpio = correoRecuperar.trim()
        if (correoLimpio.isBlank() || !correoLimpio.contains("@")) {
            errorRecuperacion = "Escribe un correo valido."
            return
        }
        verificandoCorreo = true
        errorRecuperacion = null
        viewModelScope.launch {
            try {
                val respuesta = auth.correoExiste(correoLimpio)
                if (respuesta.existe) {
                    telefonoEnmascarado = respuesta.telefono
                    if (telefonoEnmascarado.isBlank()) {
                        errorRecuperacion = "Tu cuenta no tiene telefono registrado. Pide a tu administrador que lo agregue."
                    } else {
                        pasoRecuperar = 2
                        mensajeRecuperacion = "Este correo esta registrado. Verifica con tu telefono $telefonoEnmascarado."
                    }
                } else {
                    errorRecuperacion = "No encontramos una cuenta con ese correo."
                }
            } catch (e: Exception) {
                errorRecuperacion = e.mensajeUsuario()
            } finally {
                verificandoCorreo = false
            }
        }
    }

    fun verificarTelefono() {
        if (verificandoTelefono) return
        val telefonoLimpio = telefonoRecuperar.trim()
        if (telefonoLimpio.length < 7) {
            errorRecuperacion = "Escribe el telefono completo registrado en tu cuenta."
            return
        }
        verificandoTelefono = true
        errorRecuperacion = null
        mensajeRecuperacion = null
        viewModelScope.launch {
            try {
                val respuesta = auth.correoExiste(correoRecuperar, telefonoLimpio)
                if (respuesta.telefonoValido == true) {
                    pasoRecuperar = 3
                } else {
                    errorRecuperacion = "El telefono no coincide con el registrado."
                }
            } catch (e: Exception) {
                errorRecuperacion = e.mensajeUsuario()
            } finally {
                verificandoTelefono = false
            }
        }
    }

    fun volverRecuperacion() {
        pasoRecuperar = if (pasoRecuperar == 3) 2 else 1
        passwordNueva = ""
        passwordConfirmar = ""
        mensajeRecuperacion = null
        errorRecuperacion = null
    }

    fun confirmarCambio(onExito: () -> Unit) {
        if (cambiandoPassword) return
        if (passwordNueva.length < 6) {
            errorRecuperacion = "La contrasena necesita al menos 6 caracteres."
            return
        }
        if (passwordNueva != passwordConfirmar) {
            errorRecuperacion = "Las contrasenas no coinciden."
            return
        }
        cambiandoPassword = true
        errorRecuperacion = null
        viewModelScope.launch {
            try {
                auth.restablecerDirecto(correoRecuperar, telefonoRecuperar, passwordNueva)
                scheduler.programar()
                scheduler.sincronizarAhora()
                mostrarRecuperar = false
                password = passwordNueva
                onExito()
            } catch (e: Exception) {
                errorRecuperacion = e.mensajeUsuario()
            } finally {
                cambiandoPassword = false
            }
        }
    }

    fun guardarServidor() {
        viewModelScope.launch {
            auth.guardarServidor(urlServidor)
            mostrarServidor = false
            mensajeServidor = null
        }
    }
}
