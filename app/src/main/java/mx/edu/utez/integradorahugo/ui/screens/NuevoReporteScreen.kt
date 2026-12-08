package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import mx.edu.utez.integradorahugo.ui.theme.Fondo
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.ui.theme.VerdeAccion
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel
import java.io.File

val categorias = listOf("Seguridad", "Mantenimiento", "Emergencia médica", "Desechos", "Otros")

// abrirCamara = true cuando se entra desde el boton de camara del mapa
@Composable
fun NuevoReporteScreen(
    viewModel: ReporteViewModel,
    abrirCamara: Boolean,
    onVolver: () -> Unit,
    onEnviado: (Int) -> Unit
) {
    val context = LocalContext.current

    // ---------- Sensor 1: camara del sistema ----------

    // Archivo donde la app de camara guardara la foto
    val archivo = remember { File(context.cacheDir, "fotos/foto.jpg").apply { parentFile?.mkdirs() } }
    val uri = remember { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo) }

    // Al volver con la foto se lee el Sensor 2: GPS
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) {
            viewModel.fotoTomada(archivo)
            viewModel.obtenerUbicacion(context)
        }
    }

    // Antes de abrir la camara se pide permiso de ubicacion
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        camara.launch(uri)
    }

    fun tomarFoto() {
        permisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    // Si se entro desde el boton de camara, se abre de inmediato
    LaunchedEffect(Unit) {
        if (abrirCamara) tomarFoto()
    }


    // ---------- Pantalla ----------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Verde)
                .statusBarsPadding()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Nuevo reporte", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        // Formulario
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tipo de situación", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in categorias) {
                    if (viewModel.categoria == c) {
                        Button(onClick = {}) { Text(c) }
                    } else {
                        OutlinedButton(onClick = { viewModel.categoria = c }) { Text(c) }
                    }
                }
            }

            Text("Foto", style = MaterialTheme.typography.labelLarge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Fondo)
                    .border(1.dp, Gris, RoundedCornerShape(8.dp))
                    .clickable { tomarFoto() },
                contentAlignment = Alignment.Center
            ) {
                val foto = viewModel.foto
                if (foto != null) {
                    Image(foto.asImageBitmap(), "Foto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Text("Agregar foto", color = VerdeAccion, style = MaterialTheme.typography.labelLarge)
                }
            }

            Text("Ubicación", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(
                onClick = { viewModel.obtenerUbicacion(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (viewModel.latitud == null) "Usar mi ubicación actual"
                    else "${viewModel.latitud}, ${viewModel.longitud}"
                )
            }

            Text("Descripción", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = viewModel.descripcion,
                onValueChange = { viewModel.descripcion = it },
                placeholder = { Text("Describe lo que ocurre") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Text(viewModel.mensaje, color = Color.Red)
        }

        Button(
            onClick = { viewModel.enviar(onEnviado) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Enviar reporte")
        }
    }
}
