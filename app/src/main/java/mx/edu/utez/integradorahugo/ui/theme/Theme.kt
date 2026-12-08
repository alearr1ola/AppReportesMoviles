package mx.edu.utez.integradorahugo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun IntegradoraHugoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = VerdeAccion, secondary = Azul, onSurface = Azul),
        typography = Typography,
        content = content
    )
}
