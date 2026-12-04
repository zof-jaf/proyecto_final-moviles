# Holocrón Galáctico

App Android final del curso **Programación para Dispositivos Móviles — Universidad de Caldas** (Taller Práctico Final — Unidades 2 y 3).

Consume la **API pública SWAPI** (`https://swapi.dev/api/`) sin autenticación. Arquitectura **Kotlin + Jetpack Compose + MVVM**, capas bien separadas (UI → Datos), estados de UI completos, navegación con parámetros y peticiones concurrentes con coroutines.

## Pantallas (4)

| # | Pantalla | Endpoint(s) |
|---|----------|-------------|
| 1 | **Home** | Título y 2 botones: "Personajes" y "Películas" | — |
| 2 | **Lista de personajes** | Nombre y género, barra de búsqueda, "Cargar más" (paginación) | `people/?page={n}`, `people/?search={texto}` |
| 3 | **Detalle de personaje** | Altura, peso, año de nacimiento, género, planeta natal y películas (en paralelo) | `people/{id}/`, `planets/{id}/`, `films/{id}/` |
| 4 | **Lista de películas** | Episodio, título, director y fecha, ordenadas por episodio | `films/` |

Todas las pantallas de red muestran **Loading / Success / Error** (con "Reintentar"); la lista de personajes añade **Empty** cuando una búsqueda no da resultados.

## Arquitectura implementada (sección 4.5 del taller)

```
com.example.holocron/
├── MainActivity.kt
├── HolocronApp.kt             (Application + AppContainer)
├── di/
│   └── AppContainer.kt        (DI manual: RetrofitClient → ApiService → Repository)
├── data/
│   ├── remote/
│   │   ├── RetrofitClient.kt
│   │   ├── StarWarsApiService.kt
│   │   └── dto/               (PageDto, PersonajeDto, PlanetaDto, PeliculaDto)
│   ├── mapper/                (StarWarsMappers: limpia "unknown"/"1,358", extrae id de URL)
│   ├── model/                 (Personaje, DetallePersonaje, Pelicula, PaginaPersonajes)
│   └── repository/            (StarWarsRepository: Result, async/awaitAll en paralelo)
└── ui/
    ├── navigation/            (HolocronNavHost: home, personajes, detalle/{id}, peliculas)
    ├── home/                  (HomeScreen)
    ├── personajes/            (PersonajesScreen, PersonajesViewModel, PersonajesUiState)
    ├── detalle/               (DetalleScreen, DetalleViewModel, DetalleUiState)
    ├── peliculas/             (PeliculasScreen, PeliculasViewModel, PeliculasUiState)
    └── components/            (EstadosComunes: LoadingView, ErrorView, EmptyView, aMensajeUsuario)
```

Regla de oro cumplida: las dependencias van solo hacia abajo (UI → Datos); ningún archivo de `data/` importa de `ui/`.

## Contrato de la API (Parte 2)

Observado contra `swapi.dev` (noviembre de 2026):

| Campo de `people` | Tipo en JSON | Tipo en modelo de dominio |
|-------------------|--------------|---------------------------|
| name | String | String (nombre) |
| height | String ("172", "unknown") | Int? (alturaCm) |
| mass | String ("77", "unknown", "1,358") | Double? (masaKg) |
| birth_year | String | String (anioNacimiento) |
| gender | String | String (genero) |
| homeworld | String (URL) | String (planetaNatal, tras petición) |
| films | List<String> (URLs) | List<String> (títulos, tras peticiones paralelas) |
| url | String | Int (id, extraído de la URL) |

- `people/?page=9` devuelve `next = null` (última página): la paginación se detiene cuando `next == null`; nunca se usa la posición de lista como id.
- `people/17/` devuelve HTTP **404**: los ids de SWAPI no son consecutivos; el id se extrae siempre de `url` (`url.trimEnd('/').substringAfterLast('/').toInt()`).
- `films/` devuelve episodio 4, 5, 6, 1, 2, 3: se ordenan por `episode_id` en el `Repository`, no en el Composable.

API usada: **swapi.dev** (no se usó el espejo; si cayera, cambiaría una sola línea: `BASE_URL` en `RetrofitClient.kt`).

## Cómo compilar y ejecutar

Requisitos: Android Studio, SDK de Android (compileSdk 37, build-tools 36.0.0, platform android-37), Java 17.

1. Abre la carpeta del repositorio en Android Studio.
2. Sincroniza Gradle (`File → Sync Project with Gradle Files`).
3. Ejecuta en emulador o dispositivo con API 24+ (`app → run`).

La app se compiló correctamente con Gradle (`assembleDebug`) y se instaló en un emulador Android API 37. `testDebugUnitTest` pasó con 3 pruebas unitarias; `connectedDebugAndroidTest` pasó con la comparación de E6.

## Capturas

Las cuatro pantallas principales se capturaron en el emulador con datos reales de SWAPI:

| Inicio | Personajes |
|---|---|
| ![Inicio](screenshots/01_home.png) | ![Lista de personajes](screenshots/02_personajes.png) |

| Detalle de Luke | Películas |
|---|---|
| ![Detalle de Luke](screenshots/03_detalle_luke.png) | ![Películas ordenadas](screenshots/04_peliculas.png) |

## Pruebas de robustez E5–E6

**E5 — Rotación durante la carga:** con la red ralentizada, giré el emulador mientras se cargaba el detalle de Luke. Logcat registró una sola finalización (`Detalle 1 en 1137 ms`), sin repetir la petición.

![Detalle de Luke después de rotar](screenshots/E5_rotacion.png)

**E6 — Peticiones secuenciales y paralelas:** tres mediciones reales de SWAPI en el emulador, con 200 ms de latencia configurada por petición. La primera medición secuencial fue atípicamente alta; las dos siguientes muestran el tiempo estable.

| Intento | Secuencial | Paralelo |
|---|---:|---:|
| 1 | 1819 ms | 251 ms |
| 2 | 473 ms | 261 ms |
| 3 | 492 ms | 234 ms |
| **Promedio** | **928 ms** | **248 ms** |

![Detalle de Luke usado en la medición E6](screenshots/E6_detalle_luke.png)

## Entregables

- `app/src/main/java/com/example/holocron/...` — código fuente (estructura de la sección 4.5).
- `README.md` — esta guía, contrato de la API, capturas de las 4 pantallas.
- `screenshots/` — capturas de las pantallas y escenarios.

## Video de entrega

Video corto (máx. 3 minutos): Home → Personajes → buscar "sky" → Cargar más → Detalle de Luke (Tatooine + 4 películas) → Volver → Películas (orden 1→6) → modo avión → Error → reactivar red → Reintentar → Success.
