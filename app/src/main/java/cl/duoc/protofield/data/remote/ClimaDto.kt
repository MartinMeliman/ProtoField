package cl.duoc.protofield.data.remote

import com.google.gson.annotations.SerializedName

/*
 * JSON de la API EXTERNA Open-Meteo (gratuita, sin registro).
 * @SerializedName dice cómo se llama el campo en el JSON cuando el nombre en Kotlin es distinto
 * (Open-Meteo usa nombres con guion bajo, como temperature_2m).
 */

/** Respuesta de https://geocoding-api.open-meteo.com/v1/search?name=Quilicura */
data class GeocodingRespuesta(
    val results: List<LugarDto>?          // null si no encontró la comuna
)

data class LugarDto(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

/** Respuesta de https://api.open-meteo.com/v1/forecast?...&current=temperature_2m,relative_humidity_2m */
data class PronosticoRespuesta(
    val current: ClimaActualDto?
)

data class ClimaActualDto(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Double
)

/** Lo que usa la app: el clima de ahora en el lugar de la instalación. */
data class Clima(
    val lugar: String,
    val temperatura: Double,   // °C
    val humedad: Double        // %
)
