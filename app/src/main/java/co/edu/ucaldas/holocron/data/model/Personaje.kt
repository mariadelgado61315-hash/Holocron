package co.edu.ucaldas.holocron.data.model

data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String
)
data class PaginaPersonajes(
    val total: Int,
    val siguienteUrl: String?,
    val anteriorUrl: String?,
    val personajes: List<Personaje>
)