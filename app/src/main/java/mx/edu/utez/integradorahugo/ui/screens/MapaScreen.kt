package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.delay
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun MapaScreen(
    viewModel: ReporteViewModel,
    onReporte: (Int) -> Unit,
    onCamara: () -> Unit,
    onReportar: () -> Unit,
    onPerfil: () -> Unit
) {
    // Pedimos permiso de ubicacion y guardamos si nos lo dieron
    var concedido by remember { mutableStateOf(false) }
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (it[Manifest.permission.ACCESS_FINE_LOCATION] == true) concedido = true
    }

    // El mapa empieza en la UTEZ
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(18.8497, -99.2006), 16f)
    }

    // Pide el permiso y cada 20 segundos vuelve a traer los reportes
    LaunchedEffect(Unit) {
        permisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        while (true) {
            viewModel.cargarReportes()
            delay(20000)
        }
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {

        // Encabezado
        Row(
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Alertas UTEZ", color = Color.White, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(8.dp).weight(1f))
            TextButton(onClick = onPerfil) {
                Text("Mi perfil", color = Color.White)
            }
        }

        // Mapa con un pin por cada reporte
        GoogleMap(
            modifier = Modifier.weight(1f),
            cameraPositionState = camara,
            properties = MapProperties(isMyLocationEnabled = concedido)   // punto azul de donde estoy
        ) {
            for (reporte in viewModel.reportes) {
                Marker(
                    state = rememberUpdatedMarkerState(LatLng(reporte.latitud, reporte.longitud)),
                    title = reporte.categoria,
                    onClick = {
                        onReporte(reporte.id)
                        true
                    }
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("${viewModel.reportes.size} reportes")
            Text(viewModel.mensaje, color = Color.Red)

            Button(onClick = onCamara, modifier = Modifier.fillMaxWidth()) {
                Text("Tomar foto")
            }
            OutlinedButton(onClick = onReportar, modifier = Modifier.fillMaxWidth()) {
                Text("Nuevo reporte")
            }
        }
    }
}
