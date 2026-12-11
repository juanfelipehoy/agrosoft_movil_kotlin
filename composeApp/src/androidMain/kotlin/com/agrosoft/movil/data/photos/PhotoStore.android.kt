package com.agrosoft.movil.data.photos

import android.content.Context
import com.agrosoft.movil.core.nuevoUuid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual class PhotoStore(private val context: Context) {

    actual suspend fun guardar(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        val carpeta = File(context.filesDir, "evidencias").apply { mkdirs() }
        val archivo = File(carpeta, "${nuevoUuid()}.jpg")
        archivo.writeBytes(bytes)
        "file://${archivo.absolutePath}"
    }

    actual suspend fun leer(ruta: String): ByteArray? = withContext(Dispatchers.IO) {
        val archivo = File(ruta.removePrefix("file://"))
        if (archivo.exists()) archivo.readBytes() else null
    }

    actual suspend fun eliminar(ruta: String) {
        withContext(Dispatchers.IO) {
            File(ruta.removePrefix("file://")).delete()
        }
    }
}
