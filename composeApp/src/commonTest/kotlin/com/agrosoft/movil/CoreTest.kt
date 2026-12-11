package com.agrosoft.movil

import com.agrosoft.movil.core.fechaLarga
import com.agrosoft.movil.core.normalizarUrlServidor
import com.agrosoft.movil.core.nuevoUuid
import com.agrosoft.movil.domain.tipoActividadLegible
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoreTest {

    @Test
    fun uuidTieneFormatoV4Valido() {
        val uuid = nuevoUuid()
        assertEquals(36, uuid.length)
        assertEquals(4, uuid.count { it == '-' })
        assertEquals('4', uuid[14])
        assertTrue(uuid[19] in "89ab")
    }

    @Test
    fun uuidNoSeRepite() {
        val generados = List(200) { nuevoUuid() }
        assertEquals(generados.size, generados.toSet().size)
    }

    @Test
    fun fechaLargaEsNatural() {
        assertEquals("miercoles 9 de diciembre de 2026", fechaLarga("2026-12-09"))
        assertEquals("Sin fecha", fechaLarga(null))
    }

    @Test
    fun tiposDeActividadTienenNombreLegible() {
        assertEquals("Riego", tipoActividadLegible("riego"))
        assertEquals("Fertilizacion", tipoActividadLegible("fertilizacion"))
        assertEquals("Otra actividad", tipoActividadLegible("desconocido"))
    }

    @Test
    fun urlServidorQuitaApiDuplicadaYBarraFinal() {
        assertEquals(
            "https://ejemplo.com",
            normalizarUrlServidor("https://ejemplo.com/api/", "https://defecto.com")
        )
        assertEquals(
            "http://192.168.7.10:3000",
            normalizarUrlServidor("192.168.7.10:3000/api", "https://defecto.com")
        )
        assertEquals(
            "https://defecto.com",
            normalizarUrlServidor("   ", "https://defecto.com")
        )
    }
}
