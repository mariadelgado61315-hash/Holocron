package co.edu.ucaldas.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import co.edu.ucaldas.holocron.StarWarsViewModel
import co.edu.ucaldas.holocron.ui.components.ErrorView
import co.edu.ucaldas.holocron.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    personajeId: Int,
    viewModel: StarWarsViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(personajeId) {
        viewModel.cargarDetallePersonaje(personajeId)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detalle del personaje") },
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.cargandoDetalle && uiState.detallePersonaje == null -> {
                LoadingView(
                    mensaje = "Cargando detalle...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.errorDetalle != null && uiState.detallePersonaje == null -> {
                ErrorView(
                    mensaje = uiState.errorDetalle ?: "Error al cargar el detalle",
                    onReintentar = { viewModel.cargarDetallePersonaje(personajeId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                val detalle = uiState.detallePersonaje
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = detalle?.nombre ?: "Sin nombre",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text("Género: ${detalle?.genero ?: "Desconocido"}")
                    Text("Altura: ${detalle?.alturaCm?.let { "$it cm" } ?: "Desconocido"}")
                    Text("Peso: ${detalle?.masaKg?.let { "$it kg" } ?: "Desconocido"}")
                    Text("Año de nacimiento: ${detalle?.anioNacimiento ?: "Desconocido"}")
                    Text("Planeta natal: ${detalle?.planetaNatal ?: "Desconocido"}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Películas",
                        style = MaterialTheme.typography.titleMedium
                    )
                    val peliculas = detalle?.peliculas.orEmpty()
                    if (peliculas.isEmpty()) {
                        Text("Sin películas registradas")
                    } else {
                        peliculas.forEach { titulo ->
                            Text("• $titulo")
                        }
                    }
                }
            }
        }
    }
}