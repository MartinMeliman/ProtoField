package cl.duoc.protofield.model

data class CondicionesUiState(
    val temperatura: String = "",
    val humedad: String = "",
    val instrumentos: Set<String> = emptySet(),   // ids: "MG-5", "AR-2"...
    val errores: CondicionesErrores = CondicionesErrores(),
    // API externa Open-Meteo
    val cargandoClima: Boolean = false,           // true mientras consulta el clima
    val climaInfo: String? = null                 // ej: "Clima actual en Quilicura: 18,3 °C · 55 %"
)

data class CondicionesErrores(
    val temperatura: String? = null,
    val humedad: String? = null,
    val instrumentos: String? = null
)