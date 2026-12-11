package com.agrosoft.movil.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agrosoft.movil.data.repository.AuthRepository
import com.agrosoft.movil.di.Grafo
import com.agrosoft.movil.recursos.Res
import com.agrosoft.movil.recursos.logo_agrosoft
import com.agrosoft.movil.ui.login.PantallaLogin
import com.agrosoft.movil.ui.principal.PantallaPrincipal
import com.agrosoft.movil.ui.theme.AgroSoftTema
import com.agrosoft.movil.ui.theme.Colores
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.painterResource

@Composable
fun App() {
    AgroSoftTema {
        val auth = remember { Grafo.koin.get<AuthRepository>() }
        val sesion by auth.sesion.collectAsState(initial = null)
        var listo by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            auth.sesion.first()
            listo = true
        }

        if (!listo) {
            PantallaInicioCarga()
        } else if (sesion == null) {
            PantallaLogin(onEntrar = {})
        } else {
            PantallaPrincipal(sesion = sesion!!)
        }
    }
}

@Composable
private fun PantallaInicioCarga() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Colores.VerdeOscuro, Colores.Fondo)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_agrosoft),
                contentDescription = null,
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "AgroSoft",
                color = Colores.Texto,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Cuidamos tu campo",
                color = Colores.Menta,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = Colores.Verde,
                strokeWidth = 3.dp
            )
        }
    }
}
