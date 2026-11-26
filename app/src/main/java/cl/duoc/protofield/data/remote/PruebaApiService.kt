package cl.duoc.protofield.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Las rutas del PruebaController de Spring Boot.
 * Es como un DAO, pero en vez de ir a Room va por HTTP al backend.
 * Retrofit escribe el código de cada función; aquí solo se declara qué se pide.
 */
interface PruebaApiService {

    // GET http://10.0.2.2:8080/api/pruebas -> todo el historial
    @GET("api/pruebas")
    suspend fun getAll(): List<PruebaDto>

    // GET api/pruebas/5 -> una prueba
    @GET("api/pruebas/{id}")
    suspend fun getById(@Path("id") id: Long): PruebaDto

    // POST api/pruebas -> crea. @Body manda la prueba como JSON en el cuerpo
    @POST("api/pruebas")
    suspend fun create(@Body prueba: PruebaDto): PruebaDto

    // PUT api/pruebas/5 -> guarda la corrección de la prueba 5
    @PUT("api/pruebas/{id}")
    suspend fun update(@Path("id") id: Long, @Body prueba: PruebaDto): PruebaDto

    // DELETE api/pruebas/5 -> no devuelve cuerpo, solo el código (204 si salió bien)
    @DELETE("api/pruebas/{id}")
    suspend fun delete(@Path("id") id: Long): Response<Unit>
}
