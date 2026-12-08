package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.delay
import mx.edu.utez.integradorahugo.ui.components.ConfirmarDialog
import mx.edu.utez.integradorahugo.ui.components.EstadoEtiqueta
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.ui.theme.colorEstado
import mx.edu.utez.integradorahugo.viewmodel.AdminViewModel
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel
import mx.edu.utez.integradorahugo.viewmodel.estados

@Composable
fun AdminScreen(
    viewModel: AdminViewModel,
    sesion: ReporteViewModel,
    onReporte: (Int) -> Unit,
    onSalir: () -> Unit
) {
    val context = LocalContext.current
    var confirmar by remember { mutableStateOf(false) }
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(18.8497, -99.2006), 16f)
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.cargarReportes()
            delay(20000)
        }
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.padding(8.dp).weight(1f)) {
                Text("Panel de reportes", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(sesion.usuario?.nombre ?: "", color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { confirmar = true }) {
                Text("Salir", color = Color.White)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            for (estado in estados) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${viewModel.contar(estado)}", color = colorEstado(estado), style = MaterialTheme.typography.headlineMedium)
                    Text(estado, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (opcion in listOf("Todos") + estados) {
                val relleno = PaddingValues(horizontal = 4.dp)
                if (viewModel.filtro == opcion) {
                    Button(onClick = {}, contentPadding = relleno, modifier = Modifier.weight(1f)) {
                        Text(opcion, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    OutlinedButton(onClick = { viewModel.filtro = opcion }, contentPadding = relleno, modifier = Modifier.weight(1f)) {
                        Text(opcion, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (opcion in listOf("Lista", "Mapa")) {
                if (viewModel.vista == opcion) {
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text(opcion) }
                } else {
                    OutlinedButton(onClick = { viewModel.vista = opcion }, modifier = Modifier.weight(1f)) { Text(opcion) }
                }
            }
        }

        Text(viewModel.mensaje, color = Color.Red, modifier = Modifier.padding(horizontal = 16.dp))

        val lista = viewModel.filtrados()
        if (lista.isEmpty()) {
            Text("No hay reportes en esta sección.", modifier = Modifier.padding(16.dp))
        }

        if (viewModel.vista == "Mapa") {
            GoogleMap(modifier = Modifier.weight(1f), cameraPositionState = camara) {
                for (reporte in lista) {
                    key(reporte.id) {
                        Marker(
                            state = rememberUpdatedMarkerState(LatLng(reporte.latitud, reporte.longitud)),
                            title = "#${reporte.id} ${reporte.categoria}",
                            snippet = reporte.estado,
                            onClick = {
                                onReporte(reporte.id)
                                true
                            }
                        )
                    }
                }
            }
        } else LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(lista) { reporte ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onReporte(reporte.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${reporte.id} ${reporte.categoria}", style = MaterialTheme.typography.titleSmall)
                            Text(reporte.fecha, style = MaterialTheme.typography.bodySmall)
                            if (reporte.descripcion != "") {
                                Text(reporte.descripcion, maxLines = 1, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        EstadoEtiqueta(reporte.estado)
                    }
                }
            }
        }
    }

    if (confirmar) {
        ConfirmarDialog(
            titulo = "Cerrar sesión",
            texto = "¿Seguro que quieres salir?",
            onConfirmar = {
                sesion.cerrarSesion(context)
                onSalir()
            },
            onCancelar = { confirmar = false }
        )
    }
}
