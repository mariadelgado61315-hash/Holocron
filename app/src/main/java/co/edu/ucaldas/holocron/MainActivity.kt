package co.edu.ucaldas.holocron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import co.edu.ucaldas.holocron.ui.detalle.DetalleScreen
import co.edu.ucaldas.holocron.ui.home.HomeScreen
import co.edu.ucaldas.holocron.ui.peliculas.PeliculasScreen
import co.edu.ucaldas.holocron.ui.personajes.PersonajesScreen
import co.edu.ucaldas.holocron.ui.theme.HolocronTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HolocronTheme {
                val starWarsViewModel: StarWarsViewModel = viewModel()
                var pantallaActual by rememberSaveable { mutableStateOf("home") }
                var personajeSeleccionadoId by rememberSaveable { mutableIntStateOf(1) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (pantallaActual) {
                        "home" -> HomeScreen(
                            onIrPersonajes = { pantallaActual = "personajes" },
                            onIrPeliculas = { pantallaActual = "peliculas" },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "personajes" -> PersonajesScreen(
                            viewModel = starWarsViewModel,
                            onVolver = { pantallaActual = "home" },
                            onAbrirDetalle = { id ->
                                personajeSeleccionadoId = id
                                pantallaActual = "detalle"
                            },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "peliculas" -> PeliculasScreen(
                            viewModel = starWarsViewModel,
                            onVolver = { pantallaActual = "home" },
                            modifier = Modifier.padding(innerPadding)
                        )

                        "detalle" -> DetalleScreen(
                            personajeId = personajeSeleccionadoId,
                            viewModel = starWarsViewModel,
                            onVolver = {
                                starWarsViewModel.limpiarDetalle()
                                pantallaActual = "home"
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}