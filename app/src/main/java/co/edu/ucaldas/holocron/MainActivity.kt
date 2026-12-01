package co.edu.ucaldas.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.ucaldas.holocron.data.model.Pelicula
import co.edu.ucaldas.holocron.data.model.Personaje
import co.edu.ucaldas.holocron.ui.theme.HolocronTheme
import co.edu.ucaldas.holocron.viewmodel.StarWarsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HolocronTheme {
                val starWarsViewModel: StarWarsViewModel = viewModel()
                var pantallaActual by rememberSaveable { mutableStateOf("home") }
                var personajeSeleccionadoId by rememberSaveable { mutableStateOf<Int?>(null) }

                when (pantallaActual) {
                    "home" -> HomeScreen(
                        onIrPersonajes = { pantallaActual = "personajes" },
                        onIrPeliculas = { pantallaActual = "peliculas" }
                    )

                    "personajes" -> HolocronScreen(
                        onVolver = { pantallaActual = "home" },
                        onAbrirDetalle = { id ->
                            personajeSeleccionadoId = id
                            pantallaActual = "detalle"
                        },
                        viewModel = starWarsViewModel
                    )

                    "detalle" -> DetallePersonajeScreen(
                        personajeId = personajeSeleccionadoId ?: 1,
                        onVolver = {
                            starWarsViewModel.limpiarDetalle()
                            pantallaActual = "personajes"
                        },
                        viewModel = starWarsViewModel
                    )

                    "peliculas" -> PeliculasPlaceholderScreen(
                        onVolver = { pantallaActual = "home" },
                        viewModel = starWarsViewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onIrPersonajes: () -> Unit,
    onIrPeliculas: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Holocrón Galáctico") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Holocrón Galáctico",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onIrPersonajes,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Personajes")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onIrPeliculas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Películas")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolocronScreen(
    onVolver: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    viewModel: StarWarsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Holocron - Star Wars") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.consultaBusqueda,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Buscar personaje (ej. Luke, Leia...)") },
                    trailingIcon = {
                        if (uiState.consultaBusqueda.isNotEmpty()) {
                            TextButton(onClick = { viewModel.actualizarBusqueda("") }) {
                                Text("Limpiar")
                            }
                        }
                    }
                )
                Button(onClick = { viewModel.actualizarBusqueda(uiState.consultaBusqueda) }) {
                    Text("Buscar")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.estaCargando && uiState.personajes.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.mensajeError != null && uiState.personajes.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.mensajeError ?: "Ocurrió un error",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.cargarPersonajes(pagina = 1, limpiarLista = true) }) {
                            Text("Reintentar")
                        }
                    }
                }

                uiState.personajes.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No se encontraron personajes.")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.personajes,
                            key = { index, personaje -> "${personaje.id}_${personaje.nombre}_$index" }
                        ) { _, personaje ->
                            PersonajeCard(
                                personaje = personaje,
                                onClick = { onAbrirDetalle(personaje.id) }
                            )
                        }

                        if (uiState.estaCargando) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                }
                            }
                        } else if (uiState.hayMasPaginas) {
                            item {
                                Button(
                                    onClick = { viewModel.cargarSiguientePagina() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cargar más")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonajeCard(
    personaje: Personaje,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = personaje.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Género: ${personaje.genero}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Nac: ${personaje.anioNacimiento}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "Altura: ${personaje.alturaCm?.let { "$it cm" } ?: "N/A"}  •  Peso: ${personaje.masaKg?.let { "$it kg" } ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePersonajeScreen(
    personajeId: Int,
    onVolver: () -> Unit,
    viewModel: StarWarsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(personajeId) {
        viewModel.cargarDetallePersonaje(personajeId)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.limpiarDetalle() }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalle del personaje") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.cargandoDetalle -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorDetalle != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.errorDetalle ?: "Error al cargar el detalle",
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.cargarDetallePersonaje(personajeId) }) {
                        Text("Reintentar")
                    }
                }
            }

            uiState.detallePersonaje != null -> {
                val detalle = uiState.detallePersonaje!!
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = detalle.nombre,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Planeta natal: ${detalle.planetaNatal}")
                                Text("Género: ${detalle.genero}")
                                Text("Año de nacimiento: ${detalle.anioNacimiento}")
                                Text("Altura: ${detalle.alturaCm?.let { "$it cm" } ?: "Desconocido"}")
                                Text("Peso: ${detalle.masaKg?.let { "$it kg" } ?: "Desconocido"}")
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Películas (${detalle.peliculas.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (detalle.peliculas.isEmpty()) {
                        item {
                            Text("Sin películas registradas.")
                        }
                    } else {
                        items(items = detalle.peliculas) { tituloPelicula ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = tituloPelicula,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeliculasPlaceholderScreen(
    onVolver: () -> Unit,
    viewModel: StarWarsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.peliculas.isEmpty() && !uiState.cargandoPeliculas) {
            viewModel.cargarPeliculas()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Películas") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.cargandoPeliculas && uiState.peliculas.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorPeliculas != null && uiState.peliculas.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.errorPeliculas ?: "Error al cargar películas",
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.cargarPeliculas() }) {
                        Text("Reintentar")
                    }
                }
            }

            uiState.peliculas.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay películas disponibles.")
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.peliculas,
                        key = { "${it.id}_${it.episodio}_${it.titulo}" }
                    ) { pelicula ->
                        PeliculaCard(pelicula = pelicula)
                    }
                }
            }
        }
    }
}

@Composable
private fun PeliculaCard(pelicula: Pelicula) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = pelicula.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Episodio ${pelicula.episodio} • Director: ${pelicula.director}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Estreno: ${pelicula.fechaEstreno}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}