package cl.duoc.protofield

import cl.duoc.protofield.data.local.entity.PruebaEntity
import cl.duoc.protofield.data.remote.toDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Prueba unitaria de la conversión que usa Retrofit:
 * la prueba de Room tiene que llegar al DTO (el JSON que viaja al backend) con los mismos datos.
 */
class PruebaDtoTest {

    @Test
    fun toDtoCopiaLosDatosDeLaPrueba() {
        val prueba = PruebaEntity(
            id = 7,
            equipoId = 3,
            visitaId = null,
            tipoPrueba = "Resistencia de aislamiento",
            valorMedido = 1500.0,
            unidad = "MΩ",
            minimoUsado = 1000.0,
            maximoUsado = null,
            temperaturaAmbiente = 18.0,
            tecnico = "Juan Pérez",
            aprobada = true,
            fecha = 1_700_000_000_000
        )

        val dto = prueba.toDto(codigoEquipo = "TR-001")

        assertEquals(7L, dto.id)                  // el mismo id en el teléfono y en el servidor
        assertEquals("TR-001", dto.codigoEquipo)  // el código que se le pasó
        assertEquals(1500.0, dto.valorMedido, 0.0)
        assertEquals(true, dto.aprobada)
        assertNull(dto.visitaId)                  // sin visita, viaja como null
    }
}
