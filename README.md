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
