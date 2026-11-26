package cl.duoc.protofield.data.remote

import cl.duoc.protofield.data.local.entity.PruebaEntity
import retrofit2.HttpException
import java.io.IOException

/**
 * Manda las pruebas al backend. Devuelve true si el servidor la recibió.
 * Si no hay conexión (IOException) o el servidor responde con error (HttpException),
 * devuelve false: la prueba igual queda guardada en el teléfono y la app no se cae.
 */
class PruebaRemoteRepository(private val api: PruebaApiService = RetrofitClient.pruebaApi) {

    /**
     * Prueba nueva -> POST.
     * Si el servidor responde 409 (ya tenía ese id, por ejemplo porque se reinstaló la app),
     * se reemplaza con PUT para que quede igual a la del teléfono.
     */
    suspend fun enviarNueva(prueba: PruebaEntity, codigoEquipo: String): Boolean = try {
        api.create(prueba.toDto(codigoEquipo))
        true
    } catch (e: IOException) {
        false
    } catch (e: HttpException) {
        if (e.code() == 409) enviarCorreccion(prueba, codigoEquipo) else false
    }

    /** Corrección -> PUT (si el servidor no la tenía, la crea). */
    suspend fun enviarCorreccion(prueba: PruebaEntity, codigoEquipo: String): Boolean = try {
        api.update(prueba.id, prueba.toDto(codigoEquipo))
        true
    } catch (e: IOException) {
        false
    } catch (e: HttpException) {
        false
    }

    /** Eliminar -> DELETE. Un 404 cuenta como éxito: el servidor ya no la tiene. */
    suspend fun eliminar(id: Long): Boolean = try {
        val respuesta = api.delete(id)
        respuesta.isSuccessful || respuesta.code() == 404
    } catch (e: IOException) {
        false
    }

    /** Historial guardado en el servidor -> GET. Si falla, lanza la excepción para que el ViewModel muestre el error. */
    suspend fun listar(): List<PruebaDto> = api.getAll()
}
