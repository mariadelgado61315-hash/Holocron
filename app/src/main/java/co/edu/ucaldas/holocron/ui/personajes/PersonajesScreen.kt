package co.edu.ucaldas.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.ucaldas.holocron.StarWarsViewModel
import co.edu.ucaldas.holocron.ui.components.ErrorView
import co.edu.ucaldas.holocron.ui.components.LoadingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    viewModel: StarWarsViewModel,
    onVolver: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Personajes") },
                navigationIcon = {
                    TextButton(onClick = onVolver) { Text("Volver") }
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
            OutlinedTextField(
                value = uiState.consultaBusqueda,
                onValueChange = { viewModel.actualizarBusqueda(it) },
                label = { Text("Buscar personaje") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            val error = uiState.mensajeError

            when {
                uiState.estaCargando && uiState.personajes.isEmpty() -> {
                    LoadingView()
                }

                error != null && uiState.personajes.isEmpty() -> {
                    ErrorView(
                        mensaje = error,
                        onReintentar = { viewModel.cargarPersonajes(pagina = 1, limpiarLista = true) }
                    )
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
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.personajes,
                            key = { personaje -> personaje.id }
                        ) { personaje ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAbrirDetalle(personaje.id) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = personaje.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Género: ${personaje.genero}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (uiState.hayMasPaginas) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { viewModel.cargarSiguientePagina() },
                                    enabled = !uiState.estaCargando,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (uiState.estaCargando) "Cargando..." else "Cargar más")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}