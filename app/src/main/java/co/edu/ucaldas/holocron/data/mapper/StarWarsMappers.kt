package co.edu.ucaldas.holocron.data.mapper

import co.edu.ucaldas.holocron.data.model.PaginaPersonajes
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.data.remote.dto.PeliculaDto
import co.edu.ucaldas.holocron.data.remote.dto.PersonajeDto
import co.edu.ucaldas.holocron.data.remote.dto.RespuestaPaginadaDto

private fun extraerIdDesdeUrl(url: String): Int {
    return url.trimEnd('/')
        .substringAfterLast('/')
        .toIntOrNull() ?: 0
}

fun PersonajeDto.toDomain(): Personaje {
    return Personaje(
        id = extraerIdDesdeUrl(url),
        nombre = name,
        genero = gender,
        alturaCm = height.toIntOrNull(),
        masaKg = mass.replace(",", "").toDoubleOrNull(),
        anioNacimiento = birthYear
    )
}

fun RespuestaPaginadaDto<PersonajeDto>.toDomain(): PaginaPersonajes {
    return PaginaPersonajes(
        total = count,
        siguienteUrl = next,
        anteriorUrl = previous,
        personajes = results.map { it.toDomain() }
    )
}

fun PeliculaDto.toDomain(): Pelicula {
    return Pelicula(
        id = extraerIdDesdeUrl(url),
        titulo = title,
        episodio = episodeId,
        director = director,
        productor = producer,
        fechaEstreno = releaseDate,
        sinopsis = openingCrawl
    )
}
