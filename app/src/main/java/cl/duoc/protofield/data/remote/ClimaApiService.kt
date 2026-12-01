package cl.duoc.protofield.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API EXTERNA Open-Meteo: no es nuestra, es un servicio público de clima.
 * Va separada de PruebaApiService (nuestro backend) para no mezclar los dos.
 */
interface ClimaApiService {

    // 1) Busca la comuna y devuelve su latitud y longitud.
    //    La URL va completa porque este endpoint está en otro dominio (geocoding-api).
    //    @Query agrega ?name=Quilicura&count=1&language=es&countryCode=CL a la URL
    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun buscarLugar(
        @Query("name") nombre: String,
        @Query("count") cantidad: Int = 1,
        @Query("language") idioma: String = "es",
        @Query("countryCode") pais: String = "CL"
    ): GeocodingRespuesta

    // 2) Con la latitud y longitud, trae la temperatura y humedad de ahora.
    //    GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,relative_humidity_2m
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m",
        @Query("timezone") zona: String = "auto"
    ): PronosticoRespuesta
}
