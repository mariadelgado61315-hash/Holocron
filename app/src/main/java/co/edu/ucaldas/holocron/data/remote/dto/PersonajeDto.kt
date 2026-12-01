package co.edu.ucaldas.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    val gender: String,
    val homeworld: String,
    val films: List<String>,
    val url: String
)