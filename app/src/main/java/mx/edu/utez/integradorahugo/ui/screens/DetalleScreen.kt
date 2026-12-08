package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import mx.edu.utez.integradorahugo.network.Service
import mx.edu.utez.integradorahugo.ui.theme.Fondo
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.ui.theme.VerdeAccion
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun DetalleScreen(viewModel: ReporteViewModel, id: Int, onVolver: () -> Unit) {

    // Trae el reporte cuando se abre la pantalla
    LaunchedEffect(id) {
        viewModel.cargarReporte(id)
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {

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

        // Foto
        AsyncImage(
            model = Service.URL + "reportes/$id/foto",
            contentDescription = "Foto del reporte",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(220.dp).background(Fondo)
        )

        // Solo se muestran los datos cuando ya llego el reporte
        Column(modifier = Modifier.weight(1f).padding(16.dp)) {
            val r = viewModel.reporte
            if (r != null) {
                Text(r.estado, color = VerdeAccion, style = MaterialTheme.typography.labelLarge)
                Text(r.categoria, style = MaterialTheme.typography.titleMedium)
                Text(r.descripcion, color = Gris)
                Spacer(Modifier.height(16.dp))
                Text("Ubicación: ${r.latitud}, ${r.longitud}")
                Text("Fecha: ${r.fecha}")
            }
            Text(viewModel.mensaje, color = Color.Red)
        }

        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Volver al mapa")
        }
    }
}
