package mx.edu.utez.integradorahugo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.edu.utez.integradorahugo.model.Reporte

@Composable
fun ReporteInfo(reporte: Reporte) {
    Column {
        Text(reporte.categoria, style = MaterialTheme.typography.titleMedium)
        EstadoEtiqueta(reporte.estado, Modifier.padding(vertical = 8.dp))
        Text("Descripción: ${reporte.descripcion}")
        Text("Ubicación: ${reporte.latitud}, ${reporte.longitud}")
        Text("Fecha: ${reporte.fecha}")
    }
}
