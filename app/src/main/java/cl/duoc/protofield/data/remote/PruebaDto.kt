package cl.duoc.protofield.data.remote

import cl.duoc.protofield.data.local.entity.PruebaEntity

/**
 * El JSON que entiende el backend Spring Boot en /api/pruebas.
 * Los nombres tienen que ser IGUALES a los del JSON: Gson llena cada campo por su nombre.
 * Es una clase aparte de PruebaEntity para no mezclar la tabla de Room con lo que viaja por internet.
 */
data class PruebaDto(
    val id: Long,                     // el mismo id que tiene la prueba en Room
    val equipoId: Long,
    val codigoEquipo: String?,        // ej: TR-001, para mostrar el historial del servidor
    val visitaId: Long?,
    val tipoPrueba: String,
    val valorMedido: Double,
    val unidad: String?,
    val minimoUsado: Double?,
    val maximoUsado: Double?,
    val temperaturaAmbiente: Double,
    val tecnico: String,
    val observaciones: String?,
    val aprobada: Boolean,
    val fecha: Long
)

/** Convierte la prueba de Room en el DTO que se manda al backend. */
fun PruebaEntity.toDto(codigoEquipo: String) = PruebaDto(
    id = id,
    equipoId = equipoId,
    codigoEquipo = codigoEquipo,
    visitaId = visitaId,
    tipoPrueba = tipoPrueba,
    valorMedido = valorMedido,
    unidad = unidad,
    minimoUsado = minimoUsado,
    maximoUsado = maximoUsado,
    temperaturaAmbiente = temperaturaAmbiente,
    tecnico = tecnico,
    observaciones = observaciones,
    aprobada = aprobada,
    fecha = fecha
)
