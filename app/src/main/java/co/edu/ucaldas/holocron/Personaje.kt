package co.edu.ucaldas.holocron

data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String
)