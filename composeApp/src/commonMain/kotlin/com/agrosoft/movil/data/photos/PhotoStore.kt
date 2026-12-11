package com.agrosoft.movil.data.photos

expect class PhotoStore {
    /** Guarda la foto en el almacenamiento privado de la app y devuelve su ruta. */
    suspend fun guardar(bytes: ByteArray): String

    /** Lee la foto guardada localmente. */
    suspend fun leer(ruta: String): ByteArray?

    /** Elimina una foto temporal. */
    suspend fun eliminar(ruta: String)
}
