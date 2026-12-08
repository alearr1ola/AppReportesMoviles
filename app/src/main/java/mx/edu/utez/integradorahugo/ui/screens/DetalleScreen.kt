package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import mx.edu.utez.integradorahugo.network.Service
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun DetalleScreen(viewModel: ReporteViewModel, id: Int, onVolver: () -> Unit) {

    // Trae el reporte cuando se abre la pantalla
    LaunchedEffect(id) {
        viewModel.cargarReporte(id)
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {

        // Encabezado
        Row(
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Reporte #$id", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        AsyncImage(Service.URL + "reportes/$id/foto", "Foto del reporte", Modifier.fillMaxWidth().height(220.dp))

        Column(modifier = Modifier.padding(16.dp)) {

            // Solo se muestran los datos cuando ya llego el reporte
            val report = viewModel.reporte
            if (report != null) {
                Text(report.categoria, style = MaterialTheme.typography.titleMedium)
                Text("Estado: ${report.estado}")
                Text("Descripción: ${report.descripcion}")
                Text("Ubicación: ${report.latitud}, ${report.longitud}")
                Text("Fecha: ${report.fecha}")
            }
            Text(viewModel.mensaje, color = Color.Red)

            Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver al mapa")
            }
        }
    }
}
