package cl.duoc.protofield.data.remote

import retrofit2.HttpException
import java.io.IOException

/**
 * Trae el clima actual de la comuna de la instalación desde la API externa Open-Meteo.
 * Devuelve null si no hay conexión, si la API falla o si no encuentra la comuna:
 * en ese caso el técnico escribe la temperatura y la humedad a mano, como siempre.
 */
class ClimaRepository(private val api: ClimaApiService = RetrofitClient.climaApi) {

    suspend fun climaEn(comuna: String): Clima? {
        if (comuna.isBlank()) return null
        return try {
            // Paso 1: comuna -> latitud y longitud
            val lugar = api.buscarLugar(comuna.trim()).results?.firstOrNull() ?: return null
            // Paso 2: latitud y longitud -> temperatura y humedad de ahora
            val actual = api.climaActual(lugar.latitude, lugar.longitude).current ?: return null
            Clima(lugar = lugar.name, temperatura = actual.temperatura, humedad = actual.humedad)
        } catch (e: IOException) {
            null      // sin internet
        } catch (e: HttpException) {
            null      // la API respondió con error
        }
    }
}
