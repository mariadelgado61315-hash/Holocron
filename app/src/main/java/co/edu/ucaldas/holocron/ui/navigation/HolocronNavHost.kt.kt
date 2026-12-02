package co.edu.ucaldas.holocron.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import co.edu.ucaldas.holocron.StarWarsViewModel
import co.edu.ucaldas.holocron.ui.detalle.DetalleScreen
import co.edu.ucaldas.holocron.ui.home.HomeScreen
import co.edu.ucaldas.holocron.ui.peliculas.PeliculasScreen
import co.edu.ucaldas.holocron.ui.personajes.PersonajesScreen

@Composable
fun HolocronNavHost(
    viewModel: StarWarsViewModel,
    modifier: Modifier = Modifier
) {
    var rutaActual by rememberSaveable { mutableStateOf("home") }
    var personajeIdSeleccionado by rememberSaveable { mutableIntStateOf(1) }

    Scaffold(modifier = modifier) { innerPadding ->
        when (rutaActual) {
            "home" -> HomeScreen(
                onIrPersonajes = { rutaActual = "personajes" },
                onIrPeliculas = { rutaActual = "peliculas" },
                modifier = Modifier.padding(innerPadding)
            )

            "personajes" -> PersonajesScreen(
                viewModel = viewModel,
                onVolver = { rutaActual = "home" },
                onAbrirDetalle = { id ->
                    personajeIdSeleccionado = id
                    rutaActual = "detalle"
                },
                modifier = Modifier.padding(innerPadding)
            )

            "peliculas" -> PeliculasScreen(
                viewModel = viewModel,
                onVolver = { rutaActual = "home" },
                modifier = Modifier.padding(innerPadding)
            )

            "detalle" -> DetalleScreen(
                personajeId = personajeIdSeleccionado,
                viewModel = viewModel,
                onVolver = {
                    viewModel.limpiarDetalle()
                    rutaActual = "home"
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}