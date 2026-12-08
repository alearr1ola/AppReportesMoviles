package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import mx.edu.utez.integradorahugo.ui.theme.Verde
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

// Esta pantalla solo sale la primera vez
@Composable
fun RegistroScreen(viewModel: ReporteViewModel, onListo: () -> Unit) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth().background(Verde).statusBarsPadding().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Alertas UTEZ", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text("Reporta lo que ves en el campus", color = Color.White)
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(correo, { correo = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
            Text(viewModel.mensaje, color = Color.Red)
            Button(
                onClick = { viewModel.registrar(context, nombre.trim(), correo.trim(), onListo) },
                enabled = nombre.isNotBlank() && correo.contains("@"),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continuar") }
        }
    }
}
