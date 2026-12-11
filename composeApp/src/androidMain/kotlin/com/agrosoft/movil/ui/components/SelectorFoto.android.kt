package com.agrosoft.movil.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.agrosoft.movil.core.nuevoUuid
import java.io.File
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun recordarSelectorFotos(onFoto: (ByteArray) -> Unit): SelectorFotos {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val actual = rememberUpdatedState(onFoto)
    var uriCamara by remember { mutableStateOf<Uri?>(null) }

    fun procesar(uri: Uri?) {
        if (uri == null) return
        alcance.launch {
            val bytes = withContext(Dispatchers.IO) { leerBytes(contexto, uri) }
            if (bytes != null) actual.value(bytes)
        }
    }

    val lanzadorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> procesar(uri) }

    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { correcta -> if (correcta) procesar(uriCamara) }

    return remember(lanzadorGaleria, lanzadorCamara) {
        SelectorFotos(
            desdeGaleria = {
                lanzadorGaleria.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            desdeCamara = {
                val archivo = File(contexto.cacheDir, "camara/${nuevoUuid()}.jpg")
                archivo.parentFile?.mkdirs()
                val uri = FileProvider.getUriForFile(
                    contexto,
                    "${contexto.packageName}.fileprovider",
                    archivo
                )
                uriCamara = uri
                lanzadorCamara.launch(uri)
            }
        )
    }
}

private const val LADO_MAXIMO = 1600
private const val CALIDAD_JPEG = 85

private fun leerBytes(contexto: Context, uri: Uri): ByteArray? {
    return try {
        val original = contexto.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }

        val ladoMayor = maxOf(original.width, original.height)
        val escalado = if (ladoMayor > LADO_MAXIMO) {
            val factor = LADO_MAXIMO.toFloat() / ladoMayor
            Bitmap.createScaledBitmap(
                original,
                (original.width * factor).toInt().coerceAtLeast(1),
                (original.height * factor).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        ByteArrayOutputStream().use { salida ->
            escalado.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)
            if (escalado !== original) escalado.recycle()
            original.recycle()
            salida.toByteArray()
        }
    } catch (_: Exception) {
        try {
            contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        }
    }
}
