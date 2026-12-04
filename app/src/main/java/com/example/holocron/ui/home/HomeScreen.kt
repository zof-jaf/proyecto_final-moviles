package com.example.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Pantalla de inicio: título y dos botones para navegar a Personajes o Películas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onIrPersonajes: () -> Unit,
    onIrPeliculas: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "Holocrón Galáctico") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Holocrón Galáctico",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "Universo Star Wars",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            Button(onClick = onIrPersonajes) {
                Text(text = "Personajes")
            }
            Button(onClick = onIrPeliculas) {
                Text(text = "Películas")
            }
        }
    }
}
