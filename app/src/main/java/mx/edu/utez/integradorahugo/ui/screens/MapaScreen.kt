package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.ui.theme.Fondo
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.ui.theme.VerdeAccion
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun MapaScreen(
    viewModel: ReporteViewModel,
    onReporte: (Int) -> Unit,
    onCamara: () -> Unit,
    onReportar: () -> Unit,
    onPerfil: () -> Unit
) {
    // Igual que en GPSMaps4e: se pide el permiso y se guarda si fue concedido
    var concedido by remember { mutableStateOf(false) }
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (it[Manifest.permission.ACCESS_FINE_LOCATION] == true) concedido = true
    }
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(18.8497, -99.2006), 16f)   // UTEZ
    }

    // Pide permiso de ubicacion y recarga los reportes cada 20 s mientras se ve el mapa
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
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(44.dp).background(Azul, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                Text("UT", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            Text("Alertas", color = Color.White, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 12.dp).weight(1f))
            Box(
                Modifier.size(44.dp).background(Color.White, CircleShape).clickable { onPerfil() },
                contentAlignment = Alignment.Center
            ) {
                Text(viewModel.usuario?.nombre?.take(2)?.uppercase() ?: "", color = Azul, style = MaterialTheme.typography.labelLarge)
            }
        }

        Column(modifier = Modifier.fillMaxWidth().background(Fondo).padding(16.dp, 12.dp)) {
            Text("Campus UTEZ", color = VerdeAccion, style = MaterialTheme.typography.labelLarge)
            Text("Mapa de reportes", style = MaterialTheme.typography.titleMedium)
        }

        // Igual que en UsersMarkers: Box pone el mapa abajo y el mensaje encima
        Box(modifier = Modifier.weight(1f)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camara,
                properties = MapProperties(isMyLocationEnabled = concedido)   // punto azul de "mi ubicacion"
            ) {
                for (reporte in viewModel.reportes) {
                    // key + remember: cada pin conserva su estado aunque la lista se recargue
                    key(reporte.id) {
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
            }

            if (viewModel.mensaje.isNotEmpty()) {
                Card(modifier = Modifier.align(Alignment.TopCenter).padding(16.dp)) {
                    Text(viewModel.mensaje, color = Color.Red, modifier = Modifier.padding(12.dp))
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp, 8.dp)) {
            Text("${viewModel.reportes.size}", style = MaterialTheme.typography.titleMedium)
            Text("reportes", color = Gris)
        }

        // Barra inferior: Mapa | camara | Reportar
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Map, null, tint = VerdeAccion)
                Text("Mapa", color = VerdeAccion, style = MaterialTheme.typography.labelLarge)
            }
            Box(
                Modifier.size(56.dp).background(Azul, CircleShape).clickable { onCamara() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.PhotoCamera, "Tomar foto", tint = Color.White)
            }
            Column(Modifier.clickable { onReportar() }, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Place, null, tint = Gris)
                Text("Reportar", color = Gris, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
