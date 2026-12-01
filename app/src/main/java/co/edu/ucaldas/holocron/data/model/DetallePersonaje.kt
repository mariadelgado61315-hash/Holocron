package co.edu.ucaldas.holocron.data.model

data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val genero: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val planetaNatal: String,
    val peliculas: List<String>
)