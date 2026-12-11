package com.agrosoft.movil.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.data.settings.SettingsStore
import com.agrosoft.movil.data.sync.SyncScheduler
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.recursos.Res
import com.agrosoft.movil.recursos.logo_agrosoft
import com.agrosoft.movil.ui.components.Aviso
import com.agrosoft.movil.ui.components.BotonPrincipal
import com.agrosoft.movil.ui.components.CampoTexto
import com.agrosoft.movil.ui.theme.Colores
import org.jetbrains.compose.resources.painterResource

@Composable
fun PantallaLogin(onEntrar: () -> Unit) {
    val auth = remember { Grafo.koin.get<AuthRepository>() }
    val settings = remember { Grafo.koin.get<SettingsStore>() }
    val scheduler = remember { Grafo.koin.get<SyncScheduler>() }
    val vm: LoginViewModel = viewModel { LoginViewModel(auth, settings, scheduler) }

    Surface(color = Colores.Fondo, modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Fondo: degradado profundo + orbes de luz suaves
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0E2B1C), Colores.Fondo, Color(0xFF050D09))
                        )
                    )
            )
            Orbe(
                color = Colores.Verde,
                alpha = 0.20f,
                size = 340.dp,
                alignment = Alignment.TopEnd,
                offsetX = 90.dp,
                offsetY = (-60).dp
            )
            Orbe(
                color = Colores.Menta,
                alpha = 0.12f,
                size = 280.dp,
                alignment = Alignment.CenterStart,
                offsetX = (-110).dp,
                offsetY = 140.dp
            )
            Orbe(
                color = Colores.VerdeFuerte,
                alpha = 0.10f,
                size = 220.dp,
                alignment = Alignment.BottomEnd,
                offsetX = 40.dp,
                offsetY = (-40).dp
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

                // Insignia superior
                Text(
                    "AGROSOFT",
                    color = Colores.Menta,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 4.sp
                )
                Spacer(Modifier.height(18.dp))

                // Logo con halo
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Colores.Verde.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Surface(
                        modifier = Modifier.size(104.dp),
                        shape = RoundedCornerShape(30.dp),
                        color = Colores.Superficie.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Colores.Borde.copy(alpha = 0.8f)),
                        shadowElevation = 12.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.logo_agrosoft),
                                contentDescription = "Logo de AgroSoft",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    "AgroSoft",
                    style = MaterialTheme.typography.displaySmall,
                    color = Colores.Texto
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tu campo, siempre a mano",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Colores.Menta,
                    letterSpacing = 0.4.sp
                )

                Spacer(Modifier.height(30.dp))

                // Tarjeta del formulario
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Colores.Superficie.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, Colores.Borde.copy(alpha = 0.7f)),
                    shadowElevation = 16.dp
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Text(
                            if (vm.esRegistro) "Crea tu cuenta" else "Bienvenido de nuevo",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Colores.Texto
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (vm.esRegistro) {
                                "Solo necesitas unos datos para empezar."
                            } else {
                                "Entra y sigue el trabajo de tu finca."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Colores.TextoSecundario
                        )

                        Spacer(Modifier.height(20.dp))

                        if (vm.esRegistro) {
                            CampoTexto(
                                valor = vm.nombre,
                                onCambio = { vm.nombre = it },
                                etiqueta = "Nombre",
                                marcador = "Ej. Maria"
                            )
                            Spacer(Modifier.height(12.dp))
                            CampoTexto(
                                valor = vm.apellido,
                                onCambio = { vm.apellido = it },
                                etiqueta = "Apellido",
                                marcador = "Ej. Rodriguez"
                            )
                            Spacer(Modifier.height(12.dp))
                            CampoTexto(
                                valor = vm.telefono,
                                onCambio = { vm.telefono = it },
                                etiqueta = "Telefono (opcional)",
                                marcador = "300 123 4567",
                                teclado = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        CampoTexto(
                            valor = vm.correo,
                            onCambio = { vm.correo = it },
                            etiqueta = "Correo",
                            marcador = "ejemplo@correo.com",
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        Spacer(Modifier.height(12.dp))
                        CampoTexto(
                            valor = vm.password,
                            onCambio = { vm.password = it },
                            etiqueta = "Contrasena",
                            marcador = "Tu contrasena",
                            transformacion = if (vm.verPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Password),
                            iconoFinal = {
                                TextButton(onClick = { vm.verPassword = !vm.verPassword }) {
                                    Text(
                                        if (vm.verPassword) "Ocultar" else "Ver",
                                        color = Colores.Menta,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        )

                        if (!vm.esRegistro) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { vm.abrirRecuperar() }) {
                                    Text(
                                        "Olvidaste tu contrasena?",
                                        color = Colores.Menta,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        if (vm.error != null) {
                            Spacer(Modifier.height(12.dp))
                            Aviso(texto = vm.error!!, color = Colores.Error)
                        }

                        Spacer(Modifier.height(20.dp))

                        BotonPrincipal(
                            texto = if (vm.esRegistro) "Crear cuenta" else "Entrar",
                            onClick = { vm.entrar(onEntrar) },
                            cargando = vm.cargando
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (vm.esRegistro) "Ya tienes cuenta?" else "No tienes cuenta?",
                                color = Colores.TextoSecundario,
                                fontSize = 15.sp
                            )
                            TextButton(onClick = { vm.cambiarModo(!vm.esRegistro) }) {
                                Text(
                                    if (vm.esRegistro) "Entra aqui" else "Crea una",
                                    color = Colores.Verde,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                TextButton(onClick = { vm.abrirServidor() }) {
                    Text(
                        "Configurar servidor",
                        color = Colores.TextoTenue,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    "Hecho para el campo colombiano",
                    color = Colores.TextoTenue,
                    fontSize = 12.sp,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }

    if (vm.mostrarServidor) {
        DialogoServidor(vm)
    }

    if (vm.mostrarRecuperar) {
        DialogoRecuperar(vm, onEntrar)
    }
}

@Composable
private fun Orbe(
    color: Color,
    alpha: Float,
    size: androidx.compose.ui.unit.Dp,
    alignment: Alignment,
    offsetX: androidx.compose.ui.unit.Dp,
    offsetY: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .align(alignment)
                .offset(x = offsetX, y = offsetY)
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(color.copy(alpha = alpha), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun DialogoRecuperar(vm: LoginViewModel, onExito: () -> Unit) {
    AlertDialog(
        onDismissRequest = { vm.cerrarRecuperar() },
        containerColor = Colores.SuperficieAlta,
        title = {
            Text(
                when (vm.pasoRecuperar) {
                    1 -> "Recuperar contrasena"
                    2 -> "Verificar telefono"
                    else -> "Cambiar contrasena"
                },
                color = Colores.Texto
            )
        },
        text = {
            Column {
                when (vm.pasoRecuperar) {
                    1 -> {
                        Text(
                            "Escribe el correo de tu cuenta y verificaremos si esta registrada.",
                            color = Colores.TextoSecundario,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        CampoTexto(
                            valor = vm.correoRecuperar,
                            onCambio = { vm.correoRecuperar = it },
                            etiqueta = "Correo",
                            marcador = "ejemplo@correo.com",
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                    }
                    2 -> {
                        if (vm.mensajeRecuperacion != null) {
                            Spacer(Modifier.height(10.dp))
                            Aviso(texto = vm.mensajeRecuperacion!!, color = Colores.Verde)
                            Spacer(Modifier.height(12.dp))
                        }
                        Text(
                            "Escribe el telefono que registraste en tu cuenta.",
                            color = Colores.TextoSecundario,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        CampoTexto(
                            valor = vm.telefonoRecuperar,
                            onCambio = { vm.telefonoRecuperar = it },
                            etiqueta = "Telefono",
                            marcador = "300 123 4567",
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                    }
                    else -> {
                        CampoTexto(
                            valor = vm.passwordNueva,
                            onCambio = { vm.passwordNueva = it },
                            etiqueta = "Nueva contrasena",
                            marcador = "Minimo 6 caracteres",
                            transformacion = PasswordVisualTransformation(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Spacer(Modifier.height(10.dp))
                        CampoTexto(
                            valor = vm.passwordConfirmar,
                            onCambio = { vm.passwordConfirmar = it },
                            etiqueta = "Confirmar contrasena",
                            marcador = "Repite la contrasena",
                            transformacion = PasswordVisualTransformation(),
                            teclado = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Al cambiarla entraras automaticamente a la app.",
                            color = Colores.TextoTenue,
                            fontSize = 12.sp
                        )
                    }
                }
                if (vm.errorRecuperacion != null) {
                    Spacer(Modifier.height(10.dp))
                    Aviso(texto = vm.errorRecuperacion!!, color = Colores.Error)
                }
            }
        },
        confirmButton = {
            when (vm.pasoRecuperar) {
                1 -> TextButton(
                    onClick = { vm.continuarRecuperacion() },
                    enabled = !vm.verificandoCorreo
                ) {
                    if (vm.verificandoCorreo) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Colores.Verde
                        )
                    } else {
                        Text("Continuar", color = Colores.Verde, fontWeight = FontWeight.Bold)
                    }
                }
                2 -> TextButton(
                    onClick = { vm.verificarTelefono() },
                    enabled = !vm.verificandoTelefono
                ) {
                    if (vm.verificandoTelefono) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Colores.Verde
                        )
                    } else {
                        Text("Verificar", color = Colores.Verde, fontWeight = FontWeight.Bold)
                    }
                }
                else -> TextButton(
                    onClick = { vm.confirmarCambio(onExito) },
                    enabled = !vm.cambiandoPassword
                ) {
                    if (vm.cambiandoPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Colores.Verde
                        )
                    } else {
                        Text("Cambiar contrasena", color = Colores.Verde, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (vm.pasoRecuperar == 1) vm.cerrarRecuperar() else vm.volverRecuperacion()
                }
            ) {
                Text(
                    if (vm.pasoRecuperar == 1) "Cancelar" else "Atras",
                    color = Colores.Menta
                )
            }
        }
    )
}

@Composable
private fun DialogoServidor(vm: LoginViewModel) {
    AlertDialog(
        onDismissRequest = { vm.cerrarServidor() },
        containerColor = Colores.SuperficieAlta,
        title = {
            Text("Direccion del servidor", color = Colores.Texto)
        },
        text = {
            Column {
                Text(
                    "Escribe la direccion raiz del servidor de AgroSoft, sin /api al final. El celular debe tener internet o estar en la misma red.",
                    color = Colores.TextoSecundario,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(14.dp))
                CampoTexto(
                    valor = vm.urlServidor,
                    onCambio = { vm.urlServidor = it },
                    etiqueta = "Servidor",
                    marcador = "https://bullhorn-blah-line.ngrok-free.dev",
                    teclado = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                if (vm.mensajeServidor != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        vm.mensajeServidor!!,
                        color = if (vm.servidorConectado) Colores.Verde else Colores.Advertencia,
                        fontSize = 13.sp
                    )
                }
                if (vm.probandoServidor) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Colores.Verde
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Probando conexion...", color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.guardarServidor() }) {
                Text("Guardar", color = Colores.Verde, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { vm.probarServidor() }) {
                Text("Probar", color = Colores.Menta)
            }
        }
    )
}
