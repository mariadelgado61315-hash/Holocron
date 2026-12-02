package co.edu.ucaldas.holocron.data.repository

import android.util.Log
import co.edu.ucaldas.holocron.data.mapper.idDesdeUrl
import co.edu.ucaldas.holocron.data.mapper.toDetalle
import co.edu.ucaldas.holocron.data.mapper.toPaginaPersonajes
import co.edu.ucaldas.holocron.data.mapper.toPelicula
import co.edu.ucaldas.holocron.data.model.DetallePersonaje
import co.edu.ucaldas.holocron.data.model.PaginaPersonajes
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.remote.RetrofitClient
import co.edu.ucaldas.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val apiService: StarWarsApiService = RetrofitClient.api
) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(page: Int = 1): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$page")
        val respuesta = apiService.getPersonajes(page)
        respuesta.results.toPaginaPersonajes(
            total = respuesta.count,
            siguienteUrl = respuesta.next,
            anteriorUrl = respuesta.previous
        )
    }

    suspend fun buscarPersonajes(texto: String): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        val respuesta = apiService.buscarPersonajes(texto)
        respuesta.results.toPaginaPersonajes(
            total = respuesta.count,
            siguienteUrl = respuesta.next,
            anteriorUrl = respuesta.previous
        )
    }

    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val personajeDto = apiService.getPersonaje(id)

        coroutineScope {
            val planetaDeferred = async {
                val planetaId = personajeDto.homeworld.idDesdeUrl()
                if (planetaId > 0) {
                    runCatching { apiService.getPlaneta(planetaId).name }
                        .getOrDefault("Desconocido")
                        .ifBlank { "Desconocido" }
                } else {
                    "Desconocido"
                }
            }

            val peliculasDeferred = personajeDto.films
                .map { it.idDesdeUrl() }
                .filter { it > 0 }
                .distinct()
                .map { peliculaId ->
                    async {
                        runCatching { apiService.getPelicula(peliculaId) }.getOrNull()
                    }
                }

            val nombrePlaneta = planetaDeferred.await()
            val peliculas = peliculasDeferred.awaitAll()
                .filterNotNull()
                .sortedBy { it.episodeId }
                .map { it.title }
                .filter { it.isNotBlank() }

            val detalle = personajeDto.toDetalle(
                planeta = nombrePlaneta,
                peliculas = peliculas
            )
            Log.d("Holocron", "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d("Holocron", "GET films/")
        apiService.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}