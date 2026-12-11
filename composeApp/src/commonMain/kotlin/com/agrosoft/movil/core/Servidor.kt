package com.agrosoft.movil.core

/**
 * Normaliza la direccion raiz del servidor para que la app siempre llame
 * a endpoints como `/api/...` sin duplicar `/api` ni dejar barras finales.
 */
fun normalizarUrlServidor(url: String, porDefecto: String): String {
    var limpia = url.trim().trimEnd('/')
    if (limpia.isBlank()) return porDefecto
    if (!limpia.contains("://")) limpia = "http://$limpia"

    while (limpia.endsWith("/api", ignoreCase = true)) {
        limpia = limpia.dropLast(4).trimEnd('/')
    }

    return limpia.ifBlank { porDefecto }
}
