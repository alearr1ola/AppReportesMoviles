package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import mx.edu.utez.integradorahugo.ui.theme.Fondo
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.ui.theme.VerdeAccion
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel
import java.io.File

val categorias = listOf("Seguridad", "Mantenimiento", "Emergencia médica", "Desechos", "Otros")

@Composable
fun NuevoReporteScreen(
    viewModel: ReporteViewModel,
    abrirCamara: Boolean,
    onVolver: () -> Unit,
    onEnviado: (Int) -> Unit
) {
    val context = LocalContext.current


    // Archivo donde la camara guarda la foto
    var archivo by remember { mutableStateOf(File("")) }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) {
            viewModel.foto = archivo
            viewModel.obtenerUbicacion(context)
        }
    }

    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        // cada foto lleva un nombre nuevo (la hora) para que no se repita
        File(context.cacheDir, "fotos").mkdirs()
        archivo = File(context.cacheDir, "fotos/${System.currentTimeMillis()}.jpg")
        camara.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo))
    }

    fun tomarFoto() {
        permisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    LaunchedEffect(Unit) {
        if (abrirCamara) tomarFoto()
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
    ) {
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tipo de situación", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (opcion in categorias) {
                    if (viewModel.categoria == opcion) {
                        Button(onClick = {}) { Text(opcion) }
                    } else {
                        OutlinedButton(onClick = { viewModel.categoria = opcion }) { Text(opcion) }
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
                if (viewModel.foto != null) {
                    AsyncImage(viewModel.foto, "Foto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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
