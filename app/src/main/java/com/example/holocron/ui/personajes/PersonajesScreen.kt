package com.example.holocron.ui.personajes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.data.model.Personaje
import com.example.holocron.ui.components.EmptyView
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

/**
 * Lista de personajes con búsqueda por nombre, paginación y los estados
 * de carga, vacío y error.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit = {}
) {
    val viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var busqueda by rememberSaveable { mutableStateOf("") }

    fun buscar() = viewModel.buscar(busqueda)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Personajes") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text(text = "Buscar personaje") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { buscar() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { buscar() }) {
                    Text(text = "Buscar")
                }
            }

            when (val estado = state) {
                is PersonajesUiState.Loading -> LoadingView(Modifier.fillMaxSize())

                is PersonajesUiState.Error -> ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar,
                    modifier = Modifier.fillMaxSize()
                )

                is PersonajesUiState.Empty -> EmptyView(
                    mensaje = "No encontramos personajes para «${estado.consulta}».",
                    modifier = Modifier.fillMaxSize(),
                    textoAccion = "Ver todos",
                    onAccion = {
                        busqueda = ""
                        viewModel.buscar("")
                    }
                )

                is PersonajesUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = estado.personajes, key = { it.id }) { personaje ->
                        PersonajeRow(
                            personaje = personaje,
                            onClick = { onPersonajeClick(personaje.id) }
                        )
                    }

                    if (estado.cargandoMas) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (estado.hayMas) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Button(onClick = viewModel::cargarMas) {
                                    Text(text = "Cargar más")
                                }
                            }
                        }
                    }

                    estado.errorPaginacion?.let { error ->
                        item {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonajeRow(personaje: Personaje, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = personaje.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Género: ${personaje.genero}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
