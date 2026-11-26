package cl.duoc.protofield.model

import cl.duoc.protofield.data.remote.PruebaDto

/** Lo que muestra la pantalla "Historial en servidor". */
data class HistorialServidorUiState(
    val pruebas: List<PruebaDto> = emptyList(),  // lo que respondió GET api/pruebas
    val cargando: Boolean = false,               // true mientras espera la respuesta
    val error: String? = null                    // mensaje si el backend no respondió
)
