package mx.edu.utez.integradorahugo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.integradorahugo.ui.screens.DetalleScreen
import mx.edu.utez.integradorahugo.ui.screens.EnviadoScreen
import mx.edu.utez.integradorahugo.ui.screens.MapaScreen
import mx.edu.utez.integradorahugo.ui.screens.NuevoReporteScreen
import mx.edu.utez.integradorahugo.ui.screens.PerfilScreen
import mx.edu.utez.integradorahugo.ui.screens.RegistroScreen
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

// Aqui se cambia de pantalla con la variable "pantalla"
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val viewModel: ReporteViewModel = viewModel()

    // Si ya hay usuario guardado entra al mapa, si no al registro
    var pantalla by remember {
        viewModel.cargarUsuario(context)
        mutableStateOf(if (viewModel.usuario == null) "registro" else "mapa")
    }
    var reporteId by remember { mutableIntStateOf(0) }

    when (pantalla) {
        "registro" -> RegistroScreen(viewModel, onListo = { pantalla = "mapa" })

        "mapa" -> MapaScreen(
            viewModel,
            onReporte = { id -> reporteId = id; pantalla = "detalle" },
            onCamara = { pantalla = "camara" },
            onReportar = { pantalla = "nuevo" },
            onPerfil = { pantalla = "perfil" }
        )

        // "camara" es el mismo formulario pero abre la camara de una vez
        "nuevo", "camara" -> NuevoReporteScreen(
            viewModel,
            abrirCamara = pantalla == "camara",
            onVolver = { pantalla = "mapa" },
            onEnviado = { id -> reporteId = id; pantalla = "enviado" }
        )

        "enviado" -> EnviadoScreen(
            onVerReporte = { pantalla = "detalle" },
            onVolverMapa = { pantalla = "mapa" }
        )

        "detalle" -> DetalleScreen(viewModel, reporteId, onVolver = { pantalla = "mapa" })

        "perfil" -> PerfilScreen(
            viewModel,
            onVolver = { pantalla = "mapa" },
            onReporte = { id -> reporteId = id; pantalla = "detalle" },
            onSalir = { pantalla = "registro" }
        )
    }
}
