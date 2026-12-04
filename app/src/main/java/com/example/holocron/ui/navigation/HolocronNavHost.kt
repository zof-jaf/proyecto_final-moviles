package com.example.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.holocron.ui.detalle.DetalleScreen
import com.example.holocron.ui.home.HomeScreen
import com.example.holocron.ui.peliculas.PeliculasScreen
import com.example.holocron.ui.personajes.PersonajesScreen

/**
 * Navegación de la app con 4 rutas:
 *   home          -> HomeScreen
 *   personajes    -> PersonajesScreen (pasa el id al tocar un personaje)
 *   detalle/{id}  -> DetalleScreen (solo se pasa el id como NavType.IntType)
 *   peliculas     -> PeliculasScreen
 *
 * Solo se pasa el id entre pantallas, nunca el objeto completo.
 * Todas las pantallas excepto Home tienen botón "Volver" (popBackStack).
 */
@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable(
            route = "home"
        ) {
            HomeScreen(
                onIrPersonajes = { navController.navigate("personajes") },
                onIrPeliculas = { navController.navigate("peliculas") }
            )
        }

        composable(
            route = "personajes"
        ) {
            PersonajesScreen(
                onPersonajeClick = { id -> navController.navigate("detalle/$id") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 1
            DetalleScreen(id = id, onVolver = { navController.popBackStack() })
        }

        composable(
            route = "peliculas"
        ) {
            PeliculasScreen(onVolver = { navController.popBackStack() })
        }
    }
}
