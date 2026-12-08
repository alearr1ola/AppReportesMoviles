package mx.edu.utez.integradorahugo.navigation

import androidx.activity.compose.BackHandler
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
import mx.edu.utez.integradorahugo.ui.screens.TomarFotoScreen
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

// Navegacion sencilla: una variable dice que pantalla se ve
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val viewModel: ReporteViewModel = viewModel()

    // Al abrir la app: si ya hay usuario guardado va al mapa, si no al registro
    var pantalla by remember {
        viewModel.cargarUsuario(context)
        mutableStateOf(if (viewModel.usuario == null) "registro" else "mapa")
    }
    var reporteId by remember { mutableIntStateOf(0) }

    // El boton "atras" del telefono regresa al mapa
    BackHandler(enabled = pantalla != "mapa" && pantalla != "registro") {
        pantalla = "mapa"
    }

    when (pantalla) {
        "registro" -> RegistroScreen(viewModel, onListo = { pantalla = "mapa" })

        "mapa" -> MapaScreen(
            viewModel,
            onReporte = { id -> reporteId = id; pantalla = "detalle" },
            onCamara = { pantalla = "foto" },
            onReportar = { pantalla = "nuevo" },
            onPerfil = { pantalla = "perfil" }
        )

        "foto" -> TomarFotoScreen(
            viewModel,
            onVolver = { pantalla = "mapa" },
            onFotoLista = { pantalla = "nuevo" }
        )

        "nuevo" -> NuevoReporteScreen(
            viewModel,
            onVolver = { pantalla = "mapa" },
            onFoto = { pantalla = "foto" },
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
