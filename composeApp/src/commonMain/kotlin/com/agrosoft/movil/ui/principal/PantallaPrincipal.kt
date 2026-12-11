package com.agrosoft.movil.ui.principal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agrosoft.movil.data.sync.SyncManager
import com.agrosoft.movil.data.sync.SyncScheduler
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.domain.Sesion
import com.agrosoft.movil.ui.actividades.PantallaActividades
import com.agrosoft.movil.ui.actividades.RegistroActividadDialog
import com.agrosoft.movil.ui.cultivos.PantallaCultivos
import com.agrosoft.movil.ui.historial.PantallaHistorial
import com.agrosoft.movil.ui.inicio.PantallaInicio
import com.agrosoft.movil.ui.perfil.PantallaPerfil
import com.agrosoft.movil.ui.theme.Colores
import kotlinx.coroutines.launch

private data class Pestana(val etiqueta: String, val icono: ImageVector)

private val pestanas = listOf(
    Pestana("Inicio", Icons.Rounded.Home),
    Pestana("Cultivos", Icons.Rounded.Agriculture),
    Pestana("Actividades", Icons.AutoMirrored.Rounded.Assignment),
    Pestana("Historial", Icons.Rounded.History),
    Pestana("Perfil", Icons.Rounded.Person)
)

@Composable
fun PantallaPrincipal(sesion: Sesion) {
    val syncManager = remember { Grafo.koin.get<SyncManager>() }
    val scheduler = remember { Grafo.koin.get<SyncScheduler>() }
    var seleccionada by rememberSaveable { mutableStateOf(0) }
    var mostrarRegistro by remember { mutableStateOf(false) }
    var cultivoInicial by remember { mutableStateOf<String?>(null) }
    var refrescar by remember { mutableStateOf(0) }

    val sincronizando by syncManager.sincronizando.collectAsState()
    val resultado by syncManager.ultimoResultado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()

    fun sincronizarAhora() {
        alcance.launch { syncManager.sincronizar() }
    }

    LaunchedEffect(sesion.usuario.id) {
        scheduler.programar()
        syncManager.sincronizar()
    }

    LaunchedEffect(resultado) {
        val mensaje = resultado?.mensaje
        if (!mensaje.isNullOrBlank()) {
            snackbar.showSnackbar(mensaje)
        }
    }

    fun abrirRegistro(cultivoUuid: String? = null) {
        cultivoInicial = cultivoUuid
        mostrarRegistro = true
    }

    Scaffold(
        containerColor = Colores.Fondo,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            BarraNavegacion(
                seleccionada = seleccionada,
                onSeleccionar = { seleccionada = it }
            )
        }
    ) { relleno ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
        ) {
            when (seleccionada) {
                0 -> PantallaInicio(
                    usuario = sesion.usuario,
                    sincronizando = sincronizando,
                    onRegistrar = { abrirRegistro() },
                    onVerCultivos = { seleccionada = 1 },
                    onVerHistorial = { seleccionada = 3 },
                    onSincronizar = { sincronizarAhora() }
                )
                1 -> PantallaCultivos(
                    sincronizando = sincronizando,
                    onRegistrarActividad = { uuid -> abrirRegistro(uuid) }
                )
                2 -> PantallaActividades(
                    sincronizando = sincronizando,
                    onRegistrar = { abrirRegistro() },
                    onSincronizar = { sincronizarAhora() }
                )
                3 -> PantallaHistorial(
                    sincronizando = sincronizando,
                    onSincronizar = { sincronizarAhora() }
                )
                else -> PantallaPerfil(
                    sesion = sesion,
                    sincronizando = sincronizando,
                    onSincronizar = { sincronizarAhora() },
                    onSesionCerrada = { refrescar++ }
                )
            }
        }
    }

    if (mostrarRegistro) {
        RegistroActividadDialog(
            cultivoInicial = cultivoInicial,
            onCerrar = { mostrarRegistro = false },
            onGuardado = {
                mostrarRegistro = false
                sincronizarAhora()
            }
        )
    }
}

@Composable
private fun BarraNavegacion(seleccionada: Int, onSeleccionar: (Int) -> Unit) {
    Surface(color = Colores.FondoSecundario) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Colores.Borde)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pestanas.forEachIndexed { indice, pestana ->
                    val activa = indice == seleccionada
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSeleccionar(indice) }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (activa) Colores.Verde.copy(alpha = 0.15f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                pestana.icono,
                                contentDescription = pestana.etiqueta,
                                tint = if (activa) Colores.Verde else Colores.TextoTenue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            pestana.etiqueta,
                            fontSize = 11.sp,
                            color = if (activa) Colores.Verde else Colores.TextoTenue,
                            fontWeight = if (activa) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
