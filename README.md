# Holocrón

Aplicación móvil desarrollada en Android para gestionar y consultar información del proyecto.

## Contrato de la API

### 1. Obtener un registro por ID (`people/17/`)
* **Método y ruta:** `GET /people/17/` *(ajusta la ruta base si tu API usa un prefijo como `/api/people/17/`)*
* **Parámetro:** `id` (`17` en este ejemplo)
* **Respuesta esperada:**
  * `200 OK`: Devuelve los datos correspondientes al registro `17`.
  * `404 Not Found`: Indica que no existe un registro con ese identificador.

### 2. Buscar registros por término (`people/?search=xyz`)
* **Método y ruta:** `GET /people/?search=xyz` *(ajusta la ruta base si tu API usa `/api/people/?search=xyz`)*
* **Parámetro de consulta:** `search=xyz`
* **Respuesta esperada:**
  * `200 OK`: Devuelve la lista de registros que coinciden con el criterio; al buscar `xyz` (sin coincidencias), devuelve una lista vacía o sin resultados.

## Capturas del navegador

* Consulta por ID (`people/17/`): `captura_people_17.png`
* Búsqueda sin coincidencias (`people/?search=xyz`): `captura_people_search_xyz.png`

## Licencia

Distribuido bajo licencia MIT para fines académicos y de investigación.

## Arquitectura, concurrencia y manejo de errores (Punto 4)

### 4. MVVM, Flujo Unidireccional de Datos (UDF) y Única Fuente de Verdad (SSOT)
En **Holocrón**, la aplicación sigue **MVVM** con **Jetpack Compose** y **StateFlow**:
- **Única fuente de verdad (`SSOT`):** el estado de la pantalla (carga, datos, paginación, búsqueda, películas y detalle del personaje) vive en `StarWarsViewModel` y se expone como `StateFlow`.
- **Flujo unidireccional (`UDF`):** las pantallas observan el estado reactivo y envían eventos/acciones al `ViewModel`; la UI no llama directamente a Retrofit ni manipula DTO.

### 2. Repositorio, resolución en paralelo y mappers
`StarWarsRepository` centraliza el acceso a `StarWarsApiService`, convierte los DTO (`PersonajeDto`, `PeliculaDto`, `PlanetaDto`, `RespuestaPaginadaDto`) a modelos de dominio mediante mappers (`toDetalle`, `toPaginaPersonajes`, `toPelicula`, `idDesdeUrl`) y resuelve los datos del detalle de forma concurrente:

```kotlin
suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
    val inicio = System.currentTimeMillis()
    val personajeDto = apiService.getPersonaje(id)

    coroutineScope {
        val planetaDeferred = async {
            val planetaId = personajeDto.homeworld.idDesdeUrl()
            if (planetaId > 0) {
                runCatching { apiService.getPlaneta(planetaId).name }
                    .getOrDefault("Desconocido")
                    .ifBlank { "Desconocido" }
            } else {
                "Desconocido"
            }
        }

        val peliculasDeferred = personajeDto.films.map { urlPelicula ->
            async { apiService.getPelicula(urlPelicula.idDesdeUrl()) }
        }

        val nombrePlaneta = planetaDeferred.await()
        val peliculas = peliculasDeferred.awaitAll()
            .sortedBy { it.episodeId }
            .map { it.title }

        val detalle = personajeDto.toDetalle(
            planeta = nombrePlaneta,
            peliculas = peliculas
        )
        Log.d("Holocron", "Detalle $id en${System.currentTimeMillis() - inicio} ms")
        detalle
    }
}


Cancelación estructurada y manejo de errores
private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
        Result.failure(e)
    }
