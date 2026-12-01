package cl.duoc.protofield.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import cl.duoc.protofield.data.remote.PruebaDto
import cl.duoc.protofield.model.Reglas
import cl.duoc.protofield.ui.components.Formato
import cl.duoc.protofield.ui.components.TituloBarra
import cl.duoc.protofield.viewmodel.HistorialServidorViewModel

/** Muestra las pruebas que están guardadas en el backend (GET api/pruebas). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialServidorScreen(navController: NavController, viewModel: HistorialServidorViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { TituloBarra("Historial central", "Pruebas de todos los técnicos, desde el servidor") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargar() }, enabled = !estado.cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        val error = estado.error
        when {
            estado.cargando -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            error != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(error, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = { viewModel.cargar() }, modifier = Modifier.padding(top = 16.dp)) { Text("Reintentar") }
            }

            estado.pruebas.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("El servidor todavía no tiene pruebas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("${estado.pruebas.size} pruebas en el servidor", style = MaterialTheme.typography.labelLarge)
                }
                items(estado.pruebas, key = { it.id }) { prueba -> TarjetaPruebaServidor(prueba) }
            }
        }
    }
}

@Composable
private fun TarjetaPruebaServidor(prueba: PruebaDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (prueba.aprobada) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "${prueba.codigoEquipo ?: "Equipo ${prueba.equipoId}"} · ${prueba.tipoPrueba}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                "${Reglas.formatearNumero(prueba.valorMedido)} ${prueba.unidad.orEmpty()} · " +
                        if (prueba.aprobada) "Cumple" else "No cumple",
                color = if (prueba.aprobada) Color(0xFF1B6E2E) else MaterialTheme.colorScheme.error
            )
            Text(
                "${Formato.fechaHora(prueba.fecha)} · ${prueba.tecnico} · id ${prueba.id}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
