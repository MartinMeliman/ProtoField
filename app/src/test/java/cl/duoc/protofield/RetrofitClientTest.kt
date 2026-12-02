package cl.duoc.protofield

import cl.duoc.protofield.data.remote.ClimaRepository
import cl.duoc.protofield.data.remote.PruebaRemoteRepository
import cl.duoc.protofield.data.remote.RetrofitClient
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Prueba que RetrofitClient arme las dos APIs (nuestro backend y Open-Meteo)
 * y que sea un singleton: siempre entrega la misma instancia. No hace llamadas a internet.
 */
class RetrofitClientTest {

    @Test
    fun creaLasDosApisUnaSolaVez() {
        val backend = RetrofitClient.pruebaApi
        val clima = RetrofitClient.climaApi

        assertNotNull(backend)
        assertNotNull(clima)
        assertSame(backend, RetrofitClient.pruebaApi)   // by lazy: la segunda vez es la misma
        assertSame(clima, RetrofitClient.climaApi)
        assertNotSame(backend as Any, clima as Any)     // son dos APIs distintas, no se mezclan
    }

    @Test
    fun losRepositoriosSeCreanConLasApisPorDefecto() {
        assertNotNull(PruebaRemoteRepository())
        assertNotNull(ClimaRepository())
    }
}
