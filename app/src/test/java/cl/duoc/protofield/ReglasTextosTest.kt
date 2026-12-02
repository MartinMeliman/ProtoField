package cl.duoc.protofield

import cl.duoc.protofield.model.Reglas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pruebas de los textos que arman las reglas de negocio:
 * cómo se muestran los números, el criterio de aceptación y la variación con la medición anterior.
 */
class ReglasTextosTest {

    @Test
    fun formatearNumeroUsaComaYSacaDecimalesInutiles() {
        assertEquals("1380", Reglas.formatearNumero(1380.0))   // sin ",0"
        assertEquals("0,35", Reglas.formatearNumero(0.35))     // coma, como en Chile
        assertEquals("18,3", Reglas.formatearNumero(18.3))
    }

    @Test
    fun textoCriterioSegunElTipoDeLimite() {
        assertEquals("entre 20 y 60 ms", Reglas.textoCriterio(20.0, 60.0, "ms"))
        assertEquals("mín. 1000 MΩ", Reglas.textoCriterio(1000.0, null, "MΩ"))
        assertEquals("máx. 100 ms", Reglas.textoCriterio(null, 100.0, "ms"))
        assertEquals("lo decide el técnico", Reglas.textoCriterio(null, null, ""))
        assertEquals("mín. 1000", Reglas.textoCriterio(1000.0, null, " "))     // sin unidad
    }

    @Test
    fun textoVariacionConSignoYUnDecimal() {
        assertEquals("+12,3%", Reglas.textoVariacion(12.34))
        assertEquals("−30,0%", Reglas.textoVariacion(-30.0))              // signo menos tipográfico
        assertEquals("+0,0%", Reglas.textoVariacion(0.0))
    }

    @Test
    fun sinMedicionAnteriorNoHayVariacionNiAlerta() {
        assertNull(Reglas.variacionPorcentual(110.0, null))
        assertNull(Reglas.variacionPorcentual(110.0, 0.0))                     // no se divide por cero
        assertFalse(Reglas.esAlerta(null))
    }

    @Test
    fun limpiarRutDejaSoloNumerosYK() {
        assertEquals("12345678K", Reglas.limpiarRut("12.345.678-k"))
    }
}
