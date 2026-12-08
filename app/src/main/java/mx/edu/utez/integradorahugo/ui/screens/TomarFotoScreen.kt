package mx.edu.utez.integradorahugo.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.ui.theme.Fondo
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel
import java.io.File

// La camara del sistema no se puede diseñar: esta pantalla del Figma la abre con el boton
@Composable
fun TomarFotoScreen(viewModel: ReporteViewModel, onVolver: () -> Unit, onFotoLista: () -> Unit) {
    val context = LocalContext.current

    // Archivo donde la app de camara guardara la foto
    val archivo = remember { File(context.cacheDir, "fotos/foto.jpg").apply { parentFile?.mkdirs() } }
    val uri = remember { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo) }

    // Sensor 1: camara. Al volver con la foto se lee el Sensor 2: GPS
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) {
            viewModel.fotoTomada(archivo)
            viewModel.obtenerUbicacion(context)
            onFotoLista()
        }
    }

    // Antes de abrir la camara se pide permiso de ubicacion
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        camara.launch(uri)
    }

    fun tomarFoto() {
        permisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Azul)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Encabezado
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Tomar foto", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        // Visor: muestra la ultima foto o un aviso
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Fondo)
                .clickable { tomarFoto() },
            contentAlignment = Alignment.Center
        ) {
            val foto = viewModel.foto
            if (foto != null) {
                Image(foto.asImageBitmap(), "Foto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text("Se abrirá la cámara de tu teléfono")
            }
        }

        Text(
            "Enfoca la situación que quieres reportar",
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Disparador
        Box(
            modifier = Modifier
                .padding(24.dp)
                .size(72.dp)
                .align(Alignment.CenterHorizontally)
                .border(3.dp, Color.White, CircleShape)
                .clickable { tomarFoto() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.PhotoCamera, "Tomar foto", tint = Color.White)
        }
    }
}
