package com.agrosoft.movil.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.movil.core.fechaRelativa
import com.agrosoft.movil.data.repository.ActividadRepository
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.domain.Sesion
import com.agrosoft.movil.domain.Usuario
import com.agrosoft.movil.recursos.Res
import com.agrosoft.movil.recursos.logo_agrosoft
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.BotonSecundario
import com.agrosoft.movil.ui.components.CampoTexto
import com.agrosoft.movil.ui.components.DialogoApp
import com.agrosoft.movil.ui.components.EtiquetaEstado
import com.agrosoft.movil.ui.components.FilaDato
import com.agrosoft.movil.ui.components.InicialAvatar
import com.agrosoft.movil.ui.components.SeparadorSuave
import com.agrosoft.movil.ui.components.Tarjeta
import com.agrosoft.movil.ui.theme.Colores
import org.jetbrains.compose.resources.painterResource

@Composable
fun PantallaPerfil(
    sesion: Sesion,
    sincronizando: Boolean,
    onSincronizar: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    val auth = remember { Grafo.koin.get<AuthRepository>() }
    val settings = remember { Grafo.koin.get<SettingsStore>() }
    val actividades = remember { Grafo.koin.get<ActividadRepository>() }
    val vm: PerfilViewModel = viewModel { PerfilViewModel(auth, settings, actividades) }

    val usuarioActual by vm.usuario.collectAsState()
    val resumen by vm.resumen.collectAsState()
    val baseUrl by vm.baseUrl.collectAsState()
    val ultimaSync by vm.ultimaSync.collectAsState()

    val usuario = usuarioActual ?: sesion.usuario
    var editarPerfil by remember { mutableStateOf(false) }
    var editarServidor by remember { mutableStateOf(false) }
    var confirmarSalida by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(18.dp))
        Text(
            "Perfil",
            style = MaterialTheme.typography.headlineMedium,
            color = Colores.Texto
        )
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(listOf(Colores.VerdeOscuro, Color(0xFF163427)))
                )
                .border(1.dp, Colores.Verde.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InicialAvatar(usuario.nombreCompleto, tamano = 58)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            usuario.nombreCompleto.ifBlank { "Usuario AgroSoft" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Colores.Texto
                        )
                        Text(
                            rolLegible(usuario.rol),
                            color = Colores.Menta,
                            fontSize = 13.sp
                        )
                        Text(
                            usuario.correo,
                            color = Colores.TextoSecundario,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = { editarPerfil = true }) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Editar perfil",
                            tint = Colores.Menta
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                SeparadorSuave()
                Spacer(Modifier.height(10.dp))
                FilaDato("Teléfono", usuario.telefono.ifBlank { "Sin teléfono" })
                FilaDato("Cultivos activos", resumen.cultivosActivos.toString())
                FilaDato("Actividades", resumen.actividadesTotales.toString())
            }
        }

        Spacer(Modifier.height(16.dp))

        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Colores.SuperficieAlta),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (resumen.pendientesSync > 0) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = if (resumen.pendientesSync > 0) Colores.Advertencia else Colores.Verde
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Sincronización",
                        color = Colores.Texto,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        when {
                            sincronizando -> "Enviando y descargando datos..."
                            resumen.pendientesSync > 0 ->
                                "${resumen.pendientesSync} registro(s) por enviar"
                            else -> "Todo está actualizado"
                        },
                        color = Colores.TextoSecundario,
                        fontSize = 13.sp
                    )
                }
                TextButton(onClick = { if (!sincronizando) onSincronizar() }) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Colores.Menta,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Ahora", color = Colores.Menta, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            SeparadorSuave()
            Spacer(Modifier.height(8.dp))
            FilaDato(
                "Última sincronización",
                if (ultimaSync.isNullOrBlank()) "Todavía no" else fechaRelativa(ultimaSync)
            )
        }

        Spacer(Modifier.height(16.dp))

        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Colores.SuperficieAlta),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = Colores.Menta
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Servidor",
                        color = Colores.Texto,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        baseUrl.ifBlank { "Sin configurar" },
                        color = Colores.TextoSecundario,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = { editarServidor = true }) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Cambiar servidor",
                        tint = Colores.TextoSecundario
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Colores.SuperficieAlta),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        tint = Colores.Menta
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "AgroSoft Móvil",
                        color = Colores.Texto,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Versión 1.0 · Funciona sin internet",
                        color = Colores.TextoSecundario,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            SeparadorSuave()
            Spacer(Modifier.height(10.dp))
            Text(
                "Tus actividades se guardan primero en el teléfono. Cuando hay internet se envían solas y se comparten con la app web y de escritorio.",
                color = Colores.TextoSecundario,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        BotonSecundario(
            texto = "Cerrar sesión",
            onClick = { confirmarSalida = true },
            icono = Icons.AutoMirrored.Rounded.Logout,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(28.dp))
    }

    if (editarPerfil) {
        DialogoEditarPerfil(
            usuario = usuario,
            guardando = vm.guardando,
            error = vm.mensajeError,
            onCerrar = {
                editarPerfil = false
                vm.limpiarMensajes()
            },
            onGuardar = { nombre, apellido, telefono ->
                vm.guardarPerfil(nombre, apellido, telefono) { editarPerfil = false }
            }
        )
    }

    if (editarServidor) {
        DialogoEditarServidor(
            valorInicial = baseUrl,
            probando = vm.probandoServidor,
            mensajeOk = vm.mensajeOk,
            mensajeError = vm.mensajeError,
            onCerrar = {
                editarServidor = false
                vm.limpiarMensajes()
            },
            onProbar = { vm.probarServidor(it) },
            onGuardar = { vm.guardarServidor(it) { editarServidor = false } }
        )
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            containerColor = Colores.SuperficieAlta,
            title = { Text("Cerrar sesión", color = Colores.Texto) },
            text = {
                Text(
                    "¿Quieres salir de tu cuenta? Los registros guardados en el teléfono permanecen seguros.",
                    color = Colores.TextoSecundario
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    vm.cerrarSesion()
                    onSesionCerrada()
                }) {
                    Text("Salir", color = Colores.Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) {
                    Text("Cancelar", color = Colores.TextoSecundario)
                }
            }
        )
    }
}

@Composable
private fun DialogoEditarPerfil(
    usuario: Usuario,
    guardando: Boolean,
    error: String?,
    onCerrar: () -> Unit,
    onGuardar: (String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(usuario.nombre) }
    var apellido by remember { mutableStateOf(usuario.apellido) }
    var telefono by remember { mutableStateOf(usuario.telefono) }

    DialogoApp(titulo = "Editar perfil", onCerrar = onCerrar) {
        CampoTexto(
            valor = nombre,
            onCambio = { nombre = it },
            etiqueta = "Nombre"
        )
        CampoTexto(
            valor = apellido,
            onCambio = { apellido = it },
            etiqueta = "Apellido"
        )
        CampoTexto(
            valor = telefono,
            onCambio = { telefono = it },
            etiqueta = "Teléfono",
            teclado = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        CampoTexto(
            valor = usuario.correo,
            onCambio = {},
            etiqueta = "Correo",
            soloLectura = true
        )
        if (error != null) {
            Aviso(texto = error, color = Colores.Error)
        }
        BotonPrincipal(
            texto = "Guardar cambios",
            onClick = { onGuardar(nombre, apellido, telefono) },
            cargando = guardando
        )
    }
}

@Composable
private fun DialogoEditarServidor(
    valorInicial: String,
    probando: Boolean,
    mensajeOk: String?,
    mensajeError: String?,
    onCerrar: () -> Unit,
    onProbar: (String) -> Unit,
    onGuardar: (String) -> Unit
) {
    var valor by remember { mutableStateOf(valorInicial) }

    DialogoApp(titulo = "Dirección del servidor", onCerrar = onCerrar) {
        Text(
            "Escribe la dirección raíz del servidor, sin /api al final. Ejemplo: https://bullhorn-blah-line.ngrok-free.dev",
            color = Colores.TextoSecundario,
            fontSize = 14.sp
        )
        CampoTexto(
            valor = valor,
            onCambio = { valor = it },
            etiqueta = "Servidor",
            marcador = "https://bullhorn-blah-line.ngrok-free.dev",
            teclado = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        if (probando) {
            Text("Probando conexión...", color = Colores.TextoSecundario, fontSize = 13.sp)
        }
        if (mensajeOk != null) {
            Aviso(texto = mensajeOk, color = Colores.Verde, icono = Icons.Rounded.CloudDone)
        }
        if (mensajeError != null) {
            Aviso(texto = mensajeError, color = Colores.Error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonSecundario(
                texto = "Probar",
                onClick = { onProbar(valor) },
                modifier = Modifier.weight(1f)
            )
            BotonPrincipal(
                texto = "Guardar",
                onClick = { onGuardar(valor) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun rolLegible(rol: String): String = when (rol.uppercase()) {
    "ADMIN" -> "Administrador"
    "OPERATOR" -> "Operador"
    else -> "Usuario"
}
