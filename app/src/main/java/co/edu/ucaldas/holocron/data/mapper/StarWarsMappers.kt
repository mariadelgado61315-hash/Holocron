package co.edu.ucaldas.holocron.data.mapper

import co.edu.ucaldas.holocron.data.model.DetallePersonaje
import co.edu.ucaldas.holocron.data.model.PaginaPersonajes
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.data.remote.dto.PeliculaDto
import co.edu.ucaldas.holocron.data.remote.dto.PersonajeDto

fun String?.idDesdeUrl(): Int {
    if (this.isNullOrBlank()) return 0
    return trimEnd('/')
        .substringAfterLast('/')
        .toIntOrNull() ?: 0
}

private fun String?.limpiarTexto(): String {
    val limpio = this?.trim().orEmpty()
    return if (limpio.isEmpty() || limpio.equals("unknown", ignoreCase = true) || limpio.equals("n/a", ignoreCase = true)) {
        "Desconocido"
    } else {
        limpio
    }
}

private fun String?.aIntONull(): Int? {
    val limpio = this?.replace(",", "")?.trim() ?: return null
    return limpio.toIntOrNull()
}

private fun String?.aDoubleONull(): Double? {
    val limpio = this?.replace(",", "")?.trim() ?: return null
    return limpio.toDoubleOrNull()
}

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name.limpiarTexto(),
    genero = gender.limpiarTexto(),
    alturaCm = height.aIntONull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear.limpiarTexto()
)

fun List<PersonajeDto>.toPaginaPersonajes(
    total: Int = size,
    siguienteUrl: String? = null,
    anteriorUrl: String? = null
): PaginaPersonajes = PaginaPersonajes(
    total = total,
    siguienteUrl = siguienteUrl,
    anteriorUrl = anteriorUrl,
    personajes = map { it.toPersonaje() }
)

fun PersonajeDto.toDetalle(
    planeta: String,
    peliculas: List<String>
): DetallePersonaje = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name.limpiarTexto(),
    alturaCm = height.aIntONull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear.limpiarTexto(),
    genero = gender.limpiarTexto(),
    planetaNatal = planeta.limpiarTexto(),
    peliculas = peliculas
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title.limpiarTexto(),
    director = director.limpiarTexto(),
    productor = producer.limpiarTexto(),
    fechaEstreno = releaseDate.limpiarTexto(),
    sinopsis = openingCrawl.trim().replace("\r\n", "\n")
)