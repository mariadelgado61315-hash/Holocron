package co.edu.ucaldas.holocron.data.model

data class Pelicula(
    val id: Int,
    val titulo: String,
    val episodio: Int,
    val director: String,
    val productor: String,
    val fechaEstreno: String,
    val sinopsis: String
)