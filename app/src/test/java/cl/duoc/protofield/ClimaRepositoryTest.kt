package cl.duoc.protofield

import cl.duoc.protofield.data.remote.Clima
import cl.duoc.protofield.data.remote.ClimaActualDto
import cl.duoc.protofield.data.remote.ClimaApiService
import cl.duoc.protofield.data.remote.ClimaRepository
import cl.duoc.protofield.data.remote.GeocodingRespuesta
import cl.duoc.protofield.data.remote.LugarDto
import cl.duoc.protofield.data.remote.PronosticoRespuesta
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Pruebas del repositorio de la API EXTERNA Open-Meteo.
 * La API se simula con MockK, así la prueba no depende de internet.
 */
class ClimaRepositoryTest {

    private val api = mockk<ClimaApiService>()          // Open-Meteo simulada
    private val repositorio = ClimaRepository(api)

    private val quilicura = LugarDto(name = "Quilicura", latitude = -33.36, longitude = -70.73)

    @Test
    fun devuelveElClimaDeLaComuna() = runTest {
        coEvery { api.buscarLugar("Quilicura", any(), any(), any()) } returns GeocodingRespuesta(listOf(quilicura))
        coEvery { api.climaActual(-33.36, -70.73, any(), any()) } returns PronosticoRespuesta(ClimaActualDto(18.3, 55.0))

        val clima = repositorio.climaEn("Quilicura")

        assertEquals(Clima(lugar = "Quilicura", temperatura = 18.3, humedad = 55.0), clima)
    }

    @Test
    fun siNoEncuentraLaComunaDevuelveNull() = runTest {
        coEvery { api.buscarLugar(any(), any(), any(), any()) } returns GeocodingRespuesta(results = null)

        assertNull(repositorio.climaEn("Comuna que no existe"))
    }

    @Test
    fun siLaApiNoTraeElClimaDevuelveNull() = runTest {
        coEvery { api.buscarLugar(any(), any(), any(), any()) } returns GeocodingRespuesta(listOf(quilicura))
        coEvery { api.climaActual(any(), any(), any(), any()) } returns PronosticoRespuesta(current = null)

        assertNull(repositorio.climaEn("Quilicura"))
    }

    @Test
    fun sinInternetDevuelveNullYLaAppNoSeCae() = runTest {
        coEvery { api.buscarLugar(any(), any(), any(), any()) } throws IOException("sin internet")

        assertNull(repositorio.climaEn("Quilicura"))
    }

    @Test
    fun siLaApiRespondeErrorDevuelveNull() = runTest {
        coEvery { api.buscarLugar(any(), any(), any(), any()) } throws
                HttpException(Response.error<Any>(500, "".toResponseBody(null)))

        assertNull(repositorio.climaEn("Quilicura"))
    }

    @Test
    fun comunaVaciaNoLlamaALaApi() = runTest {
        assertNull(repositorio.climaEn("  "))
        coVerify(exactly = 0) { api.buscarLugar(any(), any(), any(), any()) }
    }
}
