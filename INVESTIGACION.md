# Investigación de Arquitectura Android — Holocrón Galáctico

## Tema 1 — Arquitectura recomendada por Google
1. **Capas y responsabilidades:** Google recomienda dividir la app en **Capa de UI** (muestra datos en pantalla y captura eventos del usuario) y **Capa de Datos** (contiene la lógica de negocio y expone los datos de la app). Opcionalmente se usa una **Capa de Dominio** entre ambas para encapsular lógica compleja reutilizable.
2. **Fuente única de verdad (SSOT):** Significa que cada dato tiene un único dueño autorizado para modificarlo y exponerlo. Esto evita inconsistencias, ya que el resto de la app solo lee estados inmutables desde ese dueño.
3. **Ubicación en Holocrón:**
```text
[Capa de UI]    HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen
                PersonajesViewModel, DetalleViewModel, PeliculasViewModel (UiStates)
                     │ (solo lee StateFlow / envía eventos)
                     ▼
[Capa de Datos] StarWarsRepository (SSOT de red y limpieza)
                StarWarsMappers + Modelos (Personaje, DetallePersonaje, Pelicula)
                StarWarsApiService (Retrofit) + DTOs + RetrofitClientit/

https://developer.android.com/topic/architecture

https://developer.android.com/topic/architecture/data-layer


*** MVVM y Flujo de Datos Unidireccional
Componentes en Compose: El Model lo conforman StarWarsRepository y los modelos limpios (Personaje, Pelicula). La View son las funciones @Composable (PersonajesScreen), que observan estado y emiten clics o búsquedas. El ViewModel (PersonajesViewModel) procesa esos eventos, llama al repositorio mediante coroutines y transforma el resultado en un UiState.

StateFlow vs MutableStateFlow: El ViewModel mantiene _uiState privado (MutableStateFlow) y expone uiState público (StateFlow de solo lectura). Si la View pudiera escribir directamente en el estado, se rompería el Flujo de Datos Unidireccional (UDF): cualquier Composable podría alterar datos sin validaciones, creando errores difíciles de rastrear.

Supervivencia a la rotación: Cuando el teléfono rota, Android destruye y recrea la Activity y el árbol de Composables. Sin embargo, el ViewModel vive en un ViewModelStore ligado al ciclo de vida lógico de la pantalla, reteniendo en memoria el StateFlow con la lista o detalle ya cargados sin repetir peticiones HTTP.


Fuentes:

https://developer.android.com/topic/architecture/ui-layer

https://developer.android.com/topic/libraries/architecture/viewmodel


*** — Patrón Repository, DTO y Mapper
Problema que resuelve el Repository: Centraliza el acceso a datos y abstrae su origen. Si mañana SWAPI cambia por otra API con rutas o JSON distintos, solo modificaremos los DTOs, el ApiService y los mappers dentro de data/; los ViewModel y pantallas de Compose seguirán funcionando intactos.

DTO vs Modelo de Dominio: El DTO (PersonajeDto) es una copia fiel del JSON crudo (val mass: String), necesario para que Gson parsee sin fallar cuando SWAPI envía "unknown" o "1,358". El modelo de dominio (DetallePersonaje) usa tipos seguros para la app (val masaKg: Double?), donde "77" es 77.0, "1,358" es 1358.0 y "unknown" es null.

Capa de limpieza: Debe hacerse en los Mappers de la capa de datos. Hacerlo en el Composable violaría la separación de responsabilidades, llenaría la UI de lógica de texto (replace, toDoubleOrNull) y obligaría a repetir esa limpieza en cada pantalla que muestre un personaje.

Fuentes:

https://developer.android.com/topic/architecture/data-layer

https://square.github.io/retrofit/


— Modelado de estados de UI
sealed interface vs múltiples Boolean: Una sealed interface restringe los estados a un conjunto cerrado y mutuamente excluyente, obligando al when en Compose a cubrir todos los casos en tiempo de compilación. Usar varios booleanos (isLoading, hasError, isEmpty) dispersa la lógica y obliga a validar combinaciones manualmente.

Estados de PersonajesUiState:

Loading: carga inicial o nueva búsqueda en curso.

Success(personajes, hayMas, cargandoMas, errorPaginacion): lista visible, con soporte para indicar paginación activa o error parcial al cargar más sin borrar la lista actual.

Empty(consulta): búsqueda sin coincidencias.

Error(mensaje): fallo crítico de red sin datos previos.

Estados imposibles: Con booleanos sueltos podría ocurrir isLoading = true y hasError = true simultáneamente, dibujando un spinner encima de un mensaje de error. La sealed interface lo hace imposible porque el estado solo puede ser una instancia única a la vez.

Fuentes:

https://developer.android.com/topic/architecture/ui-layer/stateholders

https://kotlinlang.org/docs/sealed-classes.html


*** — Coroutines: concurrencia estructurada y peticiones en paralelo
Concurrencia estructurada: Garantiza que toda coroutine tenga un alcance (CoroutineScope) definido y que las tareas hijas terminen o se cancelen junto con su padre, evitando fugas de memoria. viewModelScope cancela todas las peticiones si el usuario abandona la pantalla; coroutineScope { } agrupa sub-tareas en paralelo y cancela todas si una falla.

launch vs async: launch dispara una tarea "sin retorno" (Job), ideal en el ViewModel para actualizar el _uiState. async inicia una tarea concurrente que devuelve un resultado futuro (Deferred<T>), necesario en obtenerDetalle para pedir planeta y películas simultáneamente y esperar sus respuestas con await() y awaitAll().

Estimación de tiempos (Luke Skywalker):

Secuencial: 1 personaje (300 ms) + 1 planeta (300 ms) + 4 películas (4 × 300 ms) = ~1800 ms.

Paralelo: 1 personaje (300 ms) + max(planeta, 4 películas en paralelo = 300 ms) = ~600 ms (reducción de dos tercios del tiempo).

Relanzar CancellationException: Cuando una coroutine se cancela, lanza CancellationException. Si un catch (e: Exception) la atrapa y devuelve Result.failure(e), rompe el mecanismo de cancelación y muestra un falso error en pantalla.

Fuentes:

https://developer.android.com/kotlin/coroutines

https://developer.android.com/kotlin/coroutines/coroutines-best-practices

https://kotlinlang.org/docs/composing-suspending-functions.html

*** — Manejo de errores en red
IOException vs HttpException: IOException ocurre por fallos de transporte o conectividad antes de recibir respuesta HTTP (ej. modo avión, sin internet o timeout). HttpException ocurre cuando el servidor sí responde, pero con un código de error (4xx o 5xx). Pedir people/17/ lanza HttpException (código 404); estar sin internet lanza IOException.

Ventaja de Result<T>: Encapsula éxito o fallo como un valor de retorno explícito. Evita que excepciones no controladas cierren la app y obliga al ViewModel a manejar ambos caminos de forma limpia mediante .fold(), manteniendo la capa de datos libre de dependencias de UI.

Mensajes para el usuario:

Sin internet: "No hay conexión a internet. Verifica tu red e inténtalo de nuevo."

Recurso no encontrado (404): "No encontramos ese registro en los archivos del Holocrón."

Error del servidor (5xx): "Los servidores de la República están presentando fallos. Intenta más tarde."

Fuentes:

https://developer.android.com/kotlin/coroutines/coroutines-best-practices

https://square.github.io/retrofit/


## Contrato de la API

API consultada: `https://swapi.dev/api/` (con opción de espejo `https://swapi.py4e.com/api/` si hay intermitencia).

### 1. Campos de `people` (JSON vs. Modelo de dominio)

| Campo en JSON (`people`) | Tipo en JSON (SWAPI) | Ejemplos observados | Tipo en dominio (Holocrón) |
|---|---|---|---|
| `name` | `String` | `"Luke Skywalker"` | `String` |
| `height` | `String` | `"172"`, `"unknown"` | `Int?` |
| `mass` | `String` | `"77"`, `"unknown"`, `"1,358"` | `Double?` |
| `birth_year` | `String` | `"19BBY"`, `"unknown"` | `String` |
| `gender` | `String` | `"male"`, `"female"`, `"n/a"`, `"none"` | `String` |
| `homeworld` | `String` (URL) | `"https://swapi.dev/api/planets/1/"` | `String` (resuelto a nombre de planeta) |
| `films` | `List<String>` (URLs) | `["https://swapi.dev/api/films/1/", ...]` | `List<String>` (títulos ordenados por episodio) |
| `url` | `String` (URL) | `"https://swapi.dev/api/people/1/"` | `Int` (ID extraído con `idDesdeUrl()`) |

### 2. Paginación en `people/?page=9`
* **Qué devuelve `next`:** Devuelve la URL de la siguiente página de resultados (no `null` cuando hay página siguiente) al consultar `https://swapi.dev/api/people/?page=9`.
* **Implicación para la paginación:** cuando `next` es `null`, no hay más páginas por cargar (`hayMas = false`), por lo que la app debe ocultar o deshabilitar la acción de cargar más personajes y no intentar pedir una página inexistente.

### 3. Consulta a `people/17/` y conclusión sobre los IDs
* **Código HTTP observado:** `404` (`Not Found` / recurso inexistente) al consultar `https://swapi.dev/api/people/17/` (respaldado con la captura en `screenshots/`).
* **Conclusión sobre los IDs:** los identificadores de SWAPI no siempre son continuos ni consecutivos sin huecos, por lo que **nunca** se debe usar el índice de la lista como ID ni asumir que todos los números existen; el ID debe extraerse siempre desde el campo `url` del recurso.

### 4. Orden de las películas en `films/`
* **Orden en que llegan:** En `results` de `https://swapi.dev/api/films/` (`HTTP 200 OK`) el primer elemento que llega es `"title": "Una Nueva Esperanza"` con `"episode_id": 4` (no vienen ordenadas del episodio 1 al 6).
* **Orden en que se muestran:** se ordenan por número de episodio (`episode_id` / `episodio`, de menor a mayor, Episodio 1 → 6) para presentarlas cronológicamente por episodio en la app.

### Evidencias de exploración
* Captura del navegador de `https://swapi.dev/api/people/17/` (en `screenshots/`).
* Captura del navegador de `https://swapi.dev/api/films/` (en `screenshots/`).