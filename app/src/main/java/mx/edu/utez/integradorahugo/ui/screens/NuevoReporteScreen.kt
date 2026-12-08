package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import mx.edu.utez.integradorahugo.ui.theme.Verde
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
            .verticalScroll(rememberScrollState())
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

        Column(modifier = Modifier.padding(16.dp)) {

            // Tipo: el elegido sale relleno
            Text("Tipo de situación", style = MaterialTheme.typography.labelLarge)
            for (opcion in categorias) {
                if (viewModel.categoria == opcion) {
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text(opcion) }
                } else {
                    OutlinedButton(onClick = { viewModel.categoria = opcion }, modifier = Modifier.fillMaxWidth()) { Text(opcion) }
                }
            }

            // Foto
            Text("Foto", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
            if (viewModel.foto != null) {
                AsyncImage(viewModel.foto, "Foto", Modifier.fillMaxWidth().height(200.dp))
            }
            OutlinedButton(onClick = { tomarFoto() }, modifier = Modifier.fillMaxWidth()) {
                Text("Tomar foto")
            }

            // Ubicacion
            Text("Ubicación", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
            if (viewModel.latitud != null) {
                Text("${viewModel.latitud}, ${viewModel.longitud}")
            }
            OutlinedButton(onClick = { viewModel.obtenerUbicacion(context) }, modifier = Modifier.fillMaxWidth()) {
                Text("Usar mi ubicación actual")
            }

            // Descripcion
            Text("Descripción", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
            OutlinedTextField(
                value = viewModel.descripcion,
                onValueChange = { viewModel.descripcion = it },
                placeholder = { Text("Describe lo que ocurre") },
                modifier = Modifier.fillMaxWidth()
            )

            Text(viewModel.mensaje, color = Color.Red)

            Button(onClick = { viewModel.enviar(onEnviado) }, modifier = Modifier.fillMaxWidth()) {
                Text("Enviar reporte")
            }
        }
    }
}
