package cl.duoc.protofield.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea Retrofit UNA sola vez para toda la app (object = singleton, como AppDatabase).
 */
object RetrofitClient {

    // 10.0.2.2 es "el computador" visto desde el emulador (localhost sería el mismo emulador).
    // En un celular real se pone la IPv4 del computador (ipconfig), ej: http://192.168.1.10:8080/
    private const val BASE_URL = "http://10.0.2.2:8080/"

    // Cliente HTTP: si el backend no responde, se rinde en pocos segundos y la app sigue
    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)                                   // dirección del backend
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())  // JSON <-> data class
            .build()
    }

    // Retrofit implementa la interfaz PruebaApiService
    val pruebaApi: PruebaApiService by lazy { retrofit.create(PruebaApiService::class.java) }

    // ---------- API EXTERNA (Open-Meteo) ----------
    // Un Retrofit aparte, con su propia dirección, para que no se mezcle con nuestro backend.
    private const val CLIMA_URL = "https://api.open-meteo.com/"

    private val retrofitClima: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(CLIMA_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val climaApi: ClimaApiService by lazy { retrofitClima.create(ClimaApiService::class.java) }
}
