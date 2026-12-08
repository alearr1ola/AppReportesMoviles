package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import mx.edu.utez.integradorahugo.network.Service
import mx.edu.utez.integradorahugo.ui.components.ConfirmarDialog
import mx.edu.utez.integradorahugo.ui.components.ReporteInfo
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.ui.theme.colorEstado
import mx.edu.utez.integradorahugo.viewmodel.AdminViewModel
import mx.edu.utez.integradorahugo.viewmodel.estados

@Composable
fun AdminDetalleScreen(viewModel: AdminViewModel, id: Int, onVolver: () -> Unit) {
    var nuevoEstado by remember { mutableStateOf("") }

    LaunchedEffect(id) {
        viewModel.cargarReporte(id)
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().imePadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Reporte #$id", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        AsyncImage(Service.URL + "reportes/$id/foto", "Foto del reporte", Modifier.fillMaxWidth().height(220.dp))

        Column(modifier = Modifier.padding(16.dp)) {
            val reporte = viewModel.reporte
            if (reporte != null) {
                ReporteInfo(reporte)

                val punto = LatLng(reporte.latitud, reporte.longitud)
                val camara = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(punto, 17f)
                }
                GoogleMap(
                    modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 8.dp),
                    cameraPositionState = camara
                ) {
                    Marker(state = rememberUpdatedMarkerState(punto), title = reporte.categoria)
                }

                Text("Nota para quien reportó", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
                OutlinedTextField(
                    value = viewModel.nota,
                    onValueChange = { if (it.length <= 500) viewModel.nota = it },
                    placeholder = { Text("Ej. Se envió a mantenimiento") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Cambiar estado", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
                for (estado in estados) {
                    if (reporte.estado == estado) {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = colorEstado(estado)),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("$estado (actual)") }
                    } else {
                        OutlinedButton(
                            onClick = { nuevoEstado = estado },
                            enabled = !viewModel.guardando,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(estado, color = colorEstado(estado)) }
                    }
                }
                // la nota tambien se puede guardar sin cambiar el estado
                OutlinedButton(
                    onClick = { viewModel.cambiarEstado(id, reporte.estado) },
                    enabled = !viewModel.guardando,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) { Text("Guardar solo la nota") }
            }

            Text(viewModel.aviso, color = Verde)
            Text(viewModel.mensaje, color = Color.Red)
        }
    }

    if (nuevoEstado != "") {
        ConfirmarDialog(
            titulo = "Cambiar estado",
            texto = "¿Marcar el reporte #$id como \"$nuevoEstado\"?",
            onConfirmar = {
                viewModel.cambiarEstado(id, nuevoEstado)
                nuevoEstado = ""
            },
            onCancelar = { nuevoEstado = "" }
        )
    }
}
