## E1 — Sin internet desde el inicio
- **(a) Resultado esperado:** mostrar un mensaje amigable en español indicando la falta de conexión, con el botón **Reintentar**, y cargar la lista de personajes al desactivar el modo avión y pulsar **Reintentar**.
- **(b) Resultado observado:** con el modo avión activado antes de abrir la pantalla de personajes, la aplicación no se cerró inesperadamente y mostró el botón **Reintentar**, pero en lugar de un mensaje amigable en español mostró el error técnico: `Unable to resolve host "swapi.dev": No address associated with hostname`. Captura: `screenshots/e1_sin_internet.png`.
- **(c) Corrección / Hallazgo:** se detectó que se estaba mostrando el mensaje técnico de la excepción (`UnknownHostException`) en lugar de aplicar la traducción a mensaje de usuario (`aMensajeUsuario()`), por lo que corresponde mostrar el texto amigable en español y verificar que al reactivar la red y pulsar **Reintentar** cargue la lista correctamente.

## E2 — Caída de red al paginar ("Cargar más")
- **(a) Resultado esperado:** conservar los personajes ya cargados en pantalla y mostrar el mensaje de error de paginación, sin perder la lista ni pasar a una pantalla de error completa.
- **(b) Resultado observado:** [Escribe qué pasó al pulsar "Cargar más" sin conexión]. Captura: `screenshots/e2_error_paginacion.png`.
- **(c) Corrección / Hallazgo:** [Indica si se conservó la lista y si el mensaje salió bien o si hubo algún ajuste pendiente].

## E3 — Búsqueda sin resultados (`xyz`)
- **(a) Resultado esperado:** mostrar la vista de estado vacío (`EmptyView`) con la consulta realizada (`xyz`), sin cierres inesperados ni pantalla en blanco.
- **(b) Resultado observado:** [Escribe qué se mostró en pantalla al buscar `xyz`]. Captura: `screenshots/e3_busqueda_xyz.png`.
- **(c) Corrección / Hallazgo:** [Indica si el estado `Empty` funcionó como se esperaba o si hubo algún detalle por ajustar].

## E4 - Manejo de error 404 / registro no encontrado (`detalle/17`)

### 1. Descripción del caso de prueba
* **ID del escenario:** E4
* **Objetivo:** Verificar el comportamiento de la aplicación al solicitar el detalle de un registro inexistente (`id = 17`, correspondiente a `detalle/17` / `people/17/`) y comprobar que se maneje sin caídas (*crashes*), mostrando un mensaje comprensible y manteniendo la navegación funcional.
* **Flujo ejecutado:** Acceso a la vista de detalle con `personajeSeleccionadoId = 17` mediante navegación basada en estado (`pantallaActual` y `personajeSeleccionadoId` en `MainActivity`) y posterior retorno a la vista anterior.

### 2. Resultados y comparación

| Criterio | Resultado esperado | Resultado obtenido | Estado |
| :--- | :--- | :--- | :--- |
| Estabilidad de la app | La app no se cierra ni lanza excepciones no controladas. | La actividad se mantiene activa sin fallos fatales. | Cumple |
| Respuesta ante `id = 17` | Se informa que el registro no existe (`404` / no disponible) sin datos nulos ni rotos. | Se muestra el mensaje de registro no encontrado / error en la vista de detalle. | Cumple |
| Navegación y retorno | El usuario puede volver sin quedar atrapado en la pantalla de error. | La barra superior permite regresar a la pantalla anterior. | Cumple |
| Limpieza de prueba | El disparador temporal de prueba para `17` se retira antes de la versión final. | Pendiente/aplicado en limpieza final de `HomeScreen` y `MainActivity`. | Controlado |

### 3. Análisis técnico y observaciones
* **Control de estados en Compose:** Manejar explícitamente los estados de la interfaz (`Cargando`, `Éxito`, `Error` / `No encontrado`) impide intentar renderizar propiedades de un objeto inexistente cuando la consulta no devuelve un personaje válido.
* **Resolución del recurso por ID:** Durante la prueba se validó la presentación controlada del mensaje de error ante el identificador `17`. Si la vista de detalle resuelve el elemento desde la lista cargada en memoria o mediante consulta directa por ID, conviene dejar explícito en la documentación cuál es el origen de datos activo de esa pantalla para mayor trazabilidad.
* **Entorno y evidencias:** Se registró la captura correspondiente al escenario E4 (`detalle/17`) y se dejó marcado el acceso temporal de prueba para su eliminación definitiva previa a la entrega.

### 4. Conclusión
El escenario **E4** cumple con su propósito funcional y de usabilidad: ante un identificador inexistente (`17`), **Holocrón** comunica el fallo de forma controlada, conserva la estabilidad de la interfaz y permite continuar navegando sin interrupciones.