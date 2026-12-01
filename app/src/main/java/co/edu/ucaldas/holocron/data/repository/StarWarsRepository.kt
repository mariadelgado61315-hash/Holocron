package co.edu.ucaldas.holocron.data.repository

import co.edu.ucaldas.holocron.data.mapper.toDomain
import co.edu.ucaldas.holocron.data.model.PaginaPersonajes
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.data.remote.RetrofitClient
import co.edu.ucaldas.holocron.data.remote.StarWarsApiService


    class StarWarsRepository(
private val apiService: StarWarsApiService = RetrofitClient.api
) {


    suspend fun obtenerPersonajes(page: Int = 1): PaginaPersonajes {
        return apiService.getPersonajes(page).toDomain()
    }

    suspend fun buscarPersonajes(texto: String): PaginaPersonajes {
        return apiService.buscarPersonajes(texto).toDomain()
    }

    suspend fun obtenerPersonaje(id: Int): Personaje {
        return apiService.getPersonaje(id).toDomain()
    }

    suspend fun obtenerPeliculas(): List<Pelicula> {
        return apiService.getPeliculas().results.map { it.toDomain() }
    }

    suspend fun obtenerPelicula(id: Int): Pelicula {
        return apiService.getPelicula(id).toDomain()
    }
}