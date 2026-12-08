package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import mx.edu.utez.integradorahugo.ui.components.ConfirmarDialog
import mx.edu.utez.integradorahugo.ui.theme.Azul
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun PerfilScreen(viewModel: ReporteViewModel, onVolver: () -> Unit, onReporte: (Int) -> Unit, onSalir: () -> Unit) {
    val context = LocalContext.current
    var confirmar by remember { mutableStateOf(false) }
    val usuario = viewModel.usuario

    LaunchedEffect(Unit) { viewModel.cargarMisReportes() }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Color.White) }
            Text("Mi perfil", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(72.dp).background(Azul, CircleShape), contentAlignment = Alignment.Center) {
                Text(usuario?.nombre?.take(2)?.uppercase() ?: "", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleMedium)
            Text(usuario?.correo ?: "", color = Gris)

            Text("Mis reportes", style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp))
            for (r in viewModel.misReportes) {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onReporte(r.id) }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(r.categoria, style = MaterialTheme.typography.labelLarge)
                        Text(r.estado, color = Gris)
                    }
                }
            }
        }

        OutlinedButton(onClick = { confirmar = true }, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Cerrar sesión")
        }
    }

    if (confirmar) {
        ConfirmarDialog(
            titulo = "Cerrar sesión",
            texto = "¿Seguro que quieres salir?",
            onConfirmar = { viewModel.cerrarSesion(context); onSalir() },
            onCancelar = { confirmar = false }
        )
    }
}
