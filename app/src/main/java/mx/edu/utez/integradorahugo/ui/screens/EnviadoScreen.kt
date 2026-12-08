package mx.edu.utez.integradorahugo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import mx.edu.utez.integradorahugo.ui.theme.Gris
import mx.edu.utez.integradorahugo.ui.theme.VerdeAccion

@Composable
fun EnviadoScreen(onVerReporte: () -> Unit, onVolverMapa: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp).background(VerdeAccion, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(40.dp))
        }
        Text("Reporte enviado", style = MaterialTheme.typography.titleMedium)
        Text("Lo revisaremos pronto. Puedes consultar su avance en tu perfil.", color = Gris)
        Button(onClick = onVerReporte, modifier = Modifier.fillMaxWidth()) { Text("Ver mi reporte") }
        OutlinedButton(onClick = onVolverMapa, modifier = Modifier.fillMaxWidth()) { Text("Volver al mapa") }
    }
}
