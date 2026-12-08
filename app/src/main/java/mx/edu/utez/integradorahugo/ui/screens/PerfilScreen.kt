package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import mx.edu.utez.integradorahugo.ui.components.ConfirmarDialog
import mx.edu.utez.integradorahugo.ui.components.EstadoEtiqueta
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun PerfilScreen(viewModel: ReporteViewModel, onVolver: () -> Unit, onReporte: (Int) -> Unit, onSalir: () -> Unit) {
    val context = LocalContext.current
    var confirmar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.cargarMisReportes()
            delay(20000)
        }
    }

    Column(modifier = Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White)
            }
            Text("Mi perfil", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(viewModel.mensaje, color = Color.Red)
            Text(viewModel.usuario?.nombre ?: "", style = MaterialTheme.typography.titleMedium)
            Text(viewModel.usuario?.correo ?: "")

            Text("Mis reportes", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp))
            if (viewModel.misReportes.isEmpty()) {
                Text("Todavía no has enviado reportes.")
            }
            for (reporte in viewModel.misReportes) {
                Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable { onReporte(reporte.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reporte.categoria, style = MaterialTheme.typography.titleSmall)
                            Text(reporte.fecha, style = MaterialTheme.typography.bodySmall)
                        }
                        EstadoEtiqueta(reporte.estado)
                    }
                }
            }

            OutlinedButton(onClick = { confirmar = true }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Text("Cerrar sesión")
            }
        }
    }

    if (confirmar) {
        ConfirmarDialog(
            titulo = "Cerrar sesión",
            texto = "¿Seguro que quieres salir?",
            onConfirmar = {
                viewModel.cerrarSesion(context)
                onSalir()
            },
            onCancelar = { confirmar = false }
        )
    }
}
