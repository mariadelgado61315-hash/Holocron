package co.edu.ucaldas.holocron.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HolocronUiState(
    val estaCargando: Boolean = false,
    val personajes: List<Personaje> = emptyList(),
    val peliculas: List<Pelicula> = emptyList(),
    val consultaBusqueda: String = "",
    val paginaActual: Int = 1,
    val hayMasPaginas: Boolean = false,
    val mensajeError: String? = null
)

class StarWarsViewModel(
    private val repository: StarWarsRepository = StarWarsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HolocronUiState())
    val uiState: StateFlow<HolocronUiState> = _uiState.asStateFlow()

    init {
        cargarPersonajes(pagina = 1, limpiarLista = true)
        cargarPeliculas()
    }

    fun cargarPersonajes(pagina: Int = 1, limpiarLista: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, mensajeError = null) }
            try {
                val respuesta = repository.obtenerPersonajes(page = pagina)
                _uiState.update { estado ->
                    val listaActualizada = if (limpiarLista || pagina == 1) {
                        respuesta.personajes
                    } else {
                        estado.personajes + respuesta.personajes
                    }
                    estado.copy(
                        estaCargando = false,
                        personajes = listaActualizada,
                        paginaActual = pagina,
                        hayMasPaginas = respuesta.siguienteUrl != null,
                        mensajeError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        estaCargando = false,
                        mensajeError = e.localizedMessage ?: "No se pudieron cargar los personajes"
                    )
                }
            }
        }
    }

    fun cargarSiguientePagina() {
        val estado = _uiState.value
        if (!estado.estaCargando && estado.hayMasPaginas && estado.consultaBusqueda.isBlank()) {
            cargarPersonajes(pagina = estado.paginaActual + 1, limpiarLista = false)
        }
    }

    fun actualizarBusqueda(texto: String) {
        _uiState.update { it.copy(consultaBusqueda = texto) }
        if (texto.isBlank()) {
            cargarPersonajes(pagina = 1, limpiarLista = true)
        } else {
            buscarPersonajes(texto)
        }
    }

    fun buscarPersonajes(texto: String = _uiState.value.consultaBusqueda) {
        val termino = texto.trim()
        if (termino.isEmpty()) {
            cargarPersonajes(pagina = 1, limpiarLista = true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, mensajeError = null) }
            try {
                val respuesta = repository.buscarPersonajes(termino)
                _uiState.update {
                    it.copy(
                        estaCargando = false,
                        personajes = respuesta.personajes,
                        hayMasPaginas = respuesta.siguienteUrl != null,
                        mensajeError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        estaCargando = false,
                        mensajeError = e.localizedMessage ?: "Error al buscar personajes"
                    )
                }
            }
        }
    }

    fun cargarPeliculas() {
        viewModelScope.launch {
            try {
                val listaPeliculas = repository.obtenerPeliculas()
                _uiState.update { it.copy(peliculas = listaPeliculas) }
            } catch (_: Exception) {
                // Evita tapar el estado principal si solo falla la carga secundaria de películas
            }
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(mensajeError = null) }
    }
}