package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.edu.utez.integradorahugo.ui.theme.Verde

@Composable
fun EnviadoScreen(onVerReporte: () -> Unit, onVolverMapa: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(96.dp))
        Text("Reporte enviado", style = MaterialTheme.typography.titleLarge)
        Text("Puedes ver cómo va en tu perfil.")

        Button(onClick = onVerReporte, modifier = Modifier.fillMaxWidth()) {
            Text("Ver mi reporte")
        }
        OutlinedButton(onClick = onVolverMapa, modifier = Modifier.fillMaxWidth()) {
            Text("Volver al mapa")
        }
    }
}
