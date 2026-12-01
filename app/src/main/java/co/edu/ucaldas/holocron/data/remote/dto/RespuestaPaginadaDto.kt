package co.edu.ucaldas.holocron.data.remote.dto

data class RespuestaPaginadaDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)