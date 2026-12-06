# Holocrón Galáctico

Aplicación Android para explorar personajes y películas del universo Star Wars. Consume la API pública de [SWAPI](https://swapi.dev/api/) y está escrita en Kotlin con Jetpack Compose, siguiendo una arquitectura MVVM en capas.

La app permite consultar el listado de personajes con búsqueda y paginación, abrir el detalle de cada personaje con su planeta natal y sus películas, y revisar las seis películas ordenadas por episodio. Todas las pantallas de red incluyen estados de carga, error y reintento; la búsqueda de personajes añade un estado vacío cuando no hay coincidencias.

## Pantallas

| Pantalla | Contenido | Datos |
|----------|-----------|-------|
| **Inicio** | Título de la app y acceso a Personajes y Películas | — |
| **Personajes** | Nombre y género, búsqueda por nombre y paginación | `people/?page={n}`, `people/?search={texto}` |
| **Detalle** | Altura, peso, año de nacimiento, género, planeta natal y películas | `people/{id}/`, `planets/{id}/`, `films/{id}/` |
| **Películas** | Episodio, título, director y fecha de estreno | `films/` |

## Arquitectura

```
com.example.holocron/
├── MainActivity.kt
├── HolocronApp.kt              (Application)
├── di/
│   └── AppContainer.kt         (dependencias compartidas)
├── data/
│   ├── remote/
│   │   ├── RetrofitClient.kt
│   │   ├── StarWarsApiService.kt
│   │   └── dto/                (PageDto, PersonajeDto, PlanetaDto, PeliculaDto)
│   ├── mapper/                 (StarWarsMappers)
│   ├── model/                  (Personaje, DetallePersonaje, Pelicula, PaginaPersonajes)
│   └── repository/             (StarWarsRepository)
└── ui/
    ├── navigation/             (HolocronNavHost)
    ├── home/                   (HomeScreen)
    ├── personajes/             (PersonajesScreen, ViewModel y UiState)
    ├── detalle/                (DetalleScreen, ViewModel y UiState)
    ├── peliculas/              (PeliculasScreen, ViewModel y UiState)
    └── components/             (LoadingView, ErrorView, EmptyView)
```

- **UI:** pantallas Compose que observan un `StateFlow` y envían eventos a su ViewModel. No acceden directamente a Retrofit.
- **Datos:** el repositorio es la única puerta de entrada a la API. Recibe un `StarWarsApiService`, transforma los DTOs en modelos de dominio y devuelve `Result<T>`.
- **Inyección de dependencias:** `AppContainer` crea una sola vez el cliente HTTP y el repositorio, y los comparte con los ViewModels mediante sus factories.

Las dependencias apuntan siempre de la UI hacia los datos. La capa `data/` no conoce ninguna clase de `ui/`.

## Modelo de datos y API

La app usa `https://swapi.dev/api/` sin autenticación. La URL base está centralizada en `RetrofitClient`, de modo que cambiar de entorno es un único cambio.

| Campo de `people` | Tipo en JSON | Tratamiento en la app |
|-------------------|--------------|-----------------------|
| `name` | String | Nombre del personaje |
| `height` | String (`"172"`, `"unknown"`) | `Int?`; los valores no numéricos quedan en `null` |
| `mass` | String (`"77"`, `"1,358"`, `"unknown"`) | `Double?`; se elimina el separador de miles |
| `birth_year` | String | Se muestra `Desconocido` si el valor no está disponible |
| `gender` | String (`"male"`, `"female"`, `"n/a"`) | Etiqueta en español o `Desconocido` |
| `homeworld` | URL | Nombre del planeta, consultado aparte |
| `films` | Lista de URLs | Títulos de las películas, consultados aparte |
| `url` | URL | Id numérico del personaje |

Decisiones que resuelven particularidades de SWAPI:

- **Id:** nunca se usa la posición de la lista. Se extrae de `url` con `url.trimEnd('/').substringAfterLast('/').toInt()`.
- **Paginación:** termina cuando `next` es `null`. La última página disponible es la 9 y no se solicita una página inexistente.
- **Búsqueda:** se resuelve en el servidor con `?search=`. Si no hay resultados, la interfaz muestra el estado vacío con la consulta realizada.
- **Orden de películas:** SWAPI devuelve los episodios en el orden 4, 5, 6, 1, 2, 3. El repositorio los ordena por `episode_id` antes de entregarlos.
- **Detalle concurrente:** el planeta natal y todas las películas se solicitan en paralelo dentro de `coroutineScope`, con `async` y `awaitAll`.
- **Errores:** el repositorio captura las excepciones de red y HTTP y las devuelve como `Result.failure`. La UI las convierte en mensajes claros; `CancellationException` siempre se relanza.

## Estados y manejo de errores

Cada pantalla de red tiene un único estado visible a la vez:

- **Carga:** indicador centrado.
- **Éxito:** contenido de la pantalla.
- **Error:** mensaje comprensible y botón **Reintentar**. Se distinguen la falta de conexión, los errores HTTP 404 y los fallos del servidor.
- **Vacío:** búsqueda sin coincidencias, con la opción **Ver todos** para volver al listado completo.

La lista de personajes conserva los datos ya cargados si falla una página adicional: el error aparece al final de la lista y el botón **Cargar más** sigue disponible. Si se inicia una búsqueda mientras hay otra solicitud en curso, la anterior se cancela para que una respuesta lenta no sobrescriba el resultado más reciente.

El detalle recuerda el id que ya cargó. Al girar el dispositivo o recomponer la pantalla no se repite la petición, y el botón **Reintentar** fuerza una nueva carga cuando corresponde.

## Cómo ejecutar

Requisitos:

- Android Studio
- JDK 17
- SDK de Android 37 (`compileSdk 37`, `targetSdk 37`)
- Emulador o dispositivo con Android 7.0 (API 24) o superior

1. Abre la carpeta del proyecto en Android Studio.
2. Sincroniza Gradle desde `File → Sync Project with Gradle Files`.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

También se puede compilar desde la terminal:

```bash
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`. La aplicación se compiló y se probó en un emulador Android API 37 con datos reales de SWAPI.

## Pruebas

**Pruebas unitarias** (`./gradlew testDebugUnitTest`): cuatro pruebas sobre los mappers que cubren la extracción del id desde la URL, la detección de páginas siguientes, la limpieza de `unknown`/`n/a`, la conversión de masa con separador de miles y la traducción de los valores de género.

**Pruebas de instrumentación** (`./gradlew connectedDebugAndroidTest`): verifican que el detalle de Luke incluye su planeta (Tatooine) y sus cuatro películas, y comparan el tiempo de las peticiones secuenciales con las paralelas.

Mediciones obtenidas en el emulador, con 200 ms de latencia configurada por petición:

| Intento | Secuencial | Paralelo |
|---------|-----------:|---------:|
| 1 | 1819 ms | 251 ms |
| 2 | 473 ms | 261 ms |
| 3 | 492 ms | 234 ms |
| **Promedio** | **928 ms** | **248 ms** |

La primera medición secuencial fue atípicamente alta; los dos intentos siguientes muestran el tiempo estable. En la prueba de rotación, el detalle de Luke se completó una sola vez y la pantalla conservó el resultado después de girar el emulador.

## Capturas

Las capturas se tomaron en el emulador con datos reales de SWAPI.

| Inicio | Personajes |
|--------|------------|
| ![Inicio](screenshots/01_home.png) | ![Lista de personajes](screenshots/02_personajes.png) |

| Detalle de Luke | Películas |
|-----------------|-----------|
| ![Detalle de Luke](screenshots/03_detalle_luke.png) | ![Películas ordenadas](screenshots/04_peliculas.png) |

| Búsqueda sin resultados | Sin conexión | Error al paginar |
|-------------------------|--------------|------------------|
| ![Búsqueda sin resultados](screenshots/05_busqueda_sin_resultados.png) | ![Sin conexión](screenshots/06_sin_conexion.png) | ![Error al paginar](screenshots/07_error_al_paginar.png) |
