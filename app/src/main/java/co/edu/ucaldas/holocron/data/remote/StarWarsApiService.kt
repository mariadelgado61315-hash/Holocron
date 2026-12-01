package co.edu.ucaldas.holocron.data.remote

import co.edu.ucaldas.holocron.data.remote.dto.PeliculaDto
import co.edu.ucaldas.holocron.data.remote.dto.PersonajeDto
import co.edu.ucaldas.holocron.data.remote.dto.RespuestaPaginadaDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class PlanetaDto(
    @SerialName("name") val name: String = ""
)

interface StarWarsApiService {

    @GET("people/")
    suspend fun getPersonajes(
        @Query("page") page: Int = 1
    ): RespuestaPaginadaDto<PersonajeDto>

    @GET("people/")
    suspend fun buscarPersonajes(
        @Query("search") query: String
    ): RespuestaPaginadaDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonaje(
        @Path("id") id: Int
    ): PersonajeDto

    @GET("films/")
    suspend fun getPeliculas(): RespuestaPaginadaDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getPelicula(
        @Path("id") id: Int
    ): PeliculaDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(
        @Path("id") id: Int
    ): PlanetaDto
}