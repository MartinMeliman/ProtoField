package cl.duoc.protofield

import cl.duoc.protofield.data.local.entity.PruebaEntity
import cl.duoc.protofield.data.remote.PruebaRemoteRepository
import cl.duoc.protofield.data.remote.toDto
import cl.duoc.protofield.viewmodel.HistorialServidorViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Pruebas del ViewModel de la pantalla "Historial en servidor".
 * El repositorio remoto se simula con MockK.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialServidorViewModelTest {

    private val remoto = mockk<PruebaRemoteRepository>()

    private val dto = PruebaEntity(
        id = 7, equipoId = 3, tipoPrueba = "Resistencia de aislamiento", valorMedido = 1500.0,
        unidad = "MΩ", minimoUsado = 1000.0, maximoUsado = null, temperaturaAmbiente = 18.0, tecnico = "Juan Pérez", aprobada = true
    ).toDto("TR-001")

    // viewModelScope usa Dispatchers.Main, que no existe en una prueba unitaria: se reemplaza por uno de prueba
    @Before
    fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun despues() = Dispatchers.resetMain()

    @Test
    fun alAbrirCargaLasPruebasDelServidor() {
        coEvery { remoto.listar() } returns listOf(dto)

        val viewModel = HistorialServidorViewModel(remoto)
        val estado = viewModel.estado.value

        assertEquals(listOf(dto), estado.pruebas)
        assertFalse(estado.cargando)
        assertNull(estado.error)
    }

    @Test
    fun sinConexionMuestraElMensajeDeError() {
        coEvery { remoto.listar() } throws IOException("sin internet")

        val estado = HistorialServidorViewModel(remoto).estado.value

        assertTrue(estado.error!!.contains("No se pudo conectar"))
        assertTrue(estado.pruebas.isEmpty())
        assertFalse(estado.cargando)
    }

    @Test
    fun errorDelServidorMuestraElCodigo() {
        coEvery { remoto.listar() } throws HttpException(Response.error<Any>(500, "".toResponseBody(null)))

        val estado = HistorialServidorViewModel(remoto).estado.value

        assertTrue(estado.error!!.contains("500"))
    }

    @Test
    fun reintentarVuelveACargar() {
        coEvery { remoto.listar() } throws IOException("sin internet")
        val viewModel = HistorialServidorViewModel(remoto)

        coEvery { remoto.listar() } returns listOf(dto)   // ahora el backend sí responde
        viewModel.cargar()

        assertEquals(1, viewModel.estado.value.pruebas.size)
        assertNull(viewModel.estado.value.error)
        coVerify(exactly = 2) { remoto.listar() }
    }
}
