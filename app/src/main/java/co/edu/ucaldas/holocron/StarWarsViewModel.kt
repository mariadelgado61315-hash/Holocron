package co.edu.ucaldas.holocron.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.ucaldas.holocron.data.model.DetallePersonaje
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.data.repository.StarWarsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StarWarsUiState(
    val personajes: List<Personaje> = emptyList(),
    val peliculas: List<Pelicula> = emptyList(),
    val detallePersonaje: DetallePersonaje? = null,
    val consultaBusqueda: String = "",
    val paginaActual: Int = 1,
    val totalPersonajes: Int = 0,
    val hayMasPaginas: Boolean = false,
    val estaCargando: Boolean = false,
    val cargandoPeliculas: Boolean = false,
    val cargandoDetalle: Boolean = false,
    val mensajeError: String? = null,
    val errorPeliculas: String? = null,
    val errorDetalle: String? = null
)

class StarWarsViewModel(
    private val repository: StarWarsRepository = StarWarsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StarWarsUiState())
    val uiState: StateFlow<StarWarsUiState> = _uiState.asStateFlow()

    private var busquedaJob: Job? = null
    private var detalleJob: Job? = null

    init {
        cargarPersonajes(pagina = 1, limpiarLista = true)
        cargarPeliculas()
    }

    fun cargarDetallePersonaje(id: Int) {
        detalleJob?.cancel()
        detalleJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargandoDetalle = true,
                    errorDetalle = null,
                    detallePersonaje = null
                )
            }
            try {
                repository.obtenerDetalle(id)
                    .onSuccess { detalle ->
                        _uiState.update {
                            it.copy(
                                cargandoDetalle = false,
                                detallePersonaje = detalle,
                                errorDetalle = null
                            )
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                cargandoDetalle = false,
                                errorDetalle = throwable.message ?: "Error al cargar el detalle"
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun limpiarDetalle() {
        detalleJob?.cancel()
        _uiState.update {
            it.copy(
                detallePersonaje = null,
                errorDetalle = null,
                cargandoDetalle = false
            )
        }
    }

    fun cargarPeliculas() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoPeliculas = true, errorPeliculas = null) }
            try {
                repository.obtenerPeliculas()
                    .onSuccess { listaPeliculas ->
                        _uiState.update {
                            it.copy(
                                cargandoPeliculas = false,
                                peliculas = listaPeliculas.sortedBy { pelicula -> pelicula.episodio },
                                errorPeliculas = null
                            )
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                cargandoPeliculas = false,
                                errorPeliculas = throwable.message ?: "Error al cargar películas"
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun actualizarBusqueda(nuevoTexto: String) {
        _uiState.update { it.copy(consultaBusqueda = nuevoTexto) }

        busquedaJob?.cancel()
        busquedaJob = viewModelScope.launch {
            delay(250)
            val textoLimpio = nuevoTexto.trim()
            if (textoLimpio.isEmpty()) {
                cargarPersonajes(pagina = 1, limpiarLista = true)
            } else {
                buscarPersonajesRemoto(textoLimpio)
            }
        }
    }

    fun cargarPersonajes(pagina: Int = 1, limpiarLista: Boolean = true) {
        val consultaActual = _uiState.value.consultaBusqueda.trim()
        if (consultaActual.isNotEmpty()) {
            buscarPersonajesRemoto(consultaActual)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, mensajeError = null) }
            try {
                repository.obtenerPersonajes(page = pagina)
                    .onSuccess { respuesta ->
                        _uiState.update { actual ->
                            val listaActualizada = if (limpiarLista || pagina == 1) {
                                respuesta.personajes
                            } else {
                                actual.personajes + respuesta.personajes
                            }
                            actual.copy(
                                estaCargando = false,
                                personajes = listaActualizada,
                                paginaActual = pagina,
                                totalPersonajes = respuesta.total,
                                hayMasPaginas = respuesta.siguienteUrl != null,
                                mensajeError = null
                            )
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                estaCargando = false,
                                mensajeError = throwable.message ?: "Error al cargar personajes"
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun cargarSiguientePagina() {
        val estadoActual = _uiState.value
        if (!estadoActual.estaCargando && estadoActual.hayMasPaginas && estadoActual.consultaBusqueda.isBlank()) {
            cargarPersonajes(pagina = estadoActual.paginaActual + 1, limpiarLista = false)
        }
    }

    private fun buscarPersonajesRemoto(texto: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, mensajeError = null) }
            try {
                repository.buscarPersonajes(texto)
                    .onSuccess { respuesta ->
                        _uiState.update {
                            it.copy(
                                estaCargando = false,
                                personajes = respuesta.personajes,
                                paginaActual = 1,
                                totalPersonajes = respuesta.total,
                                hayMasPaginas = respuesta.siguienteUrl != null,
                                mensajeError = null
                            )
                        }
                    }
                    .onFailure { throwable ->
                        _uiState.update {
                            it.copy(
                                estaCargando = false,
                                mensajeError = throwable.message ?: "Error al buscar personajes"
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }
}