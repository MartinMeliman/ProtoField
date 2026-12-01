package cl.duoc.protofield

import cl.duoc.protofield.data.local.entity.PruebaEntity
import cl.duoc.protofield.data.remote.PruebaApiService
import cl.duoc.protofield.data.remote.PruebaRemoteRepository
import cl.duoc.protofield.data.remote.toDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Pruebas del repositorio que habla con NUESTRO backend (Spring Boot) por Retrofit.
 * El backend se simula con MockK: no hace falta tener el servidor corriendo.
 */
class PruebaRemoteRepositoryTest {

    private val api = mockk<PruebaApiService>()          // backend simulado
    private val repositorio = PruebaRemoteRepository(api)

    private val prueba = PruebaEntity(
        id = 7, equipoId = 3, visitaId = 1, tipoPrueba = "Resistencia de aislamiento",
        valorMedido = 1500.0, unidad = "MΩ", minimoUsado = 1000.0, maximoUsado = null,
        temperaturaAmbiente = 18.0, tecnico = "Juan Pérez", aprobada = true, fecha = 1_700_000_000_000
    )
    private val dto = prueba.toDto("TR-001")

    /** Crea un error HTTP con el código que se pida (409, 404, 500...). */
    private fun errorHttp(codigo: Int) = HttpException(Response.error<Any>(codigo, "".toResponseBody(null)))

    @Test
    fun enviarNuevaDevuelveTrueSiElServidorLaGuarda() = runTest {
        coEvery { api.create(any()) } returns dto

        assertTrue(repositorio.enviarNueva(prueba, "TR-001"))
        coVerify { api.create(dto) }                      // se mandó por POST con los datos correctos
    }

    @Test
    fun enviarNuevaDevuelveFalseSinConexion() = runTest {
        coEvery { api.create(any()) } throws IOException("sin internet")

        assertFalse(repositorio.enviarNueva(prueba, "TR-001"))
    }

    @Test
    fun enviarNuevaConIdRepetidoReemplazaConPut() = runTest {
        coEvery { api.create(any()) } throws errorHttp(409)
        coEvery { api.update(7, any()) } returns dto

        assertTrue(repositorio.enviarNueva(prueba, "TR-001"))
        coVerify { api.update(7, dto) }                   // como ya existía, la reemplazó con PUT
    }

    @Test
    fun enviarNuevaConErrorDelServidorDevuelveFalse() = runTest {
        coEvery { api.create(any()) } throws errorHttp(500)

        assertFalse(repositorio.enviarNueva(prueba, "TR-001"))
    }

    @Test
    fun enviarCorreccionUsaPutConElMismoId() = runTest {
        coEvery { api.update(7, any()) } returns dto

        assertTrue(repositorio.enviarCorreccion(prueba, "TR-001"))
        coVerify { api.update(7, dto) }
    }

    @Test
    fun enviarCorreccionDevuelveFalseSiFalla() = runTest {
        coEvery { api.update(any(), any()) } throws IOException("sin internet")
        assertFalse(repositorio.enviarCorreccion(prueba, "TR-001"))

        coEvery { api.update(any(), any()) } throws errorHttp(400)
        assertFalse(repositorio.enviarCorreccion(prueba, "TR-001"))
    }

    @Test
    fun eliminarDevuelveTrueSiSeBorraOSiYaNoExistia() = runTest {
        coEvery { api.delete(7) } returns Response.success(204, Unit)
        assertTrue(repositorio.eliminar(7))

        coEvery { api.delete(8) } returns Response.error(404, "".toResponseBody(null))
        assertTrue(repositorio.eliminar(8))               // 404: el servidor ya no la tiene
    }

    @Test
    fun eliminarDevuelveFalseConErrorOSinConexion() = runTest {
        coEvery { api.delete(7) } returns Response.error(500, "".toResponseBody(null))
        assertFalse(repositorio.eliminar(7))

        coEvery { api.delete(9) } throws IOException("sin internet")
        assertFalse(repositorio.eliminar(9))
    }

    @Test
    fun listarDevuelveLoQueRespondeElServidor() = runTest {
        coEvery { api.getAll() } returns listOf(dto)

        assertEquals(listOf(dto), repositorio.listar())
    }
}
