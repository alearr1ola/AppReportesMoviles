package mx.edu.utez.integradorahugo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.edu.utez.integradorahugo.ui.screens.AdminDetalleScreen
import mx.edu.utez.integradorahugo.ui.screens.AdminLoginScreen
import mx.edu.utez.integradorahugo.ui.screens.AdminScreen
import mx.edu.utez.integradorahugo.ui.screens.DetalleScreen
import mx.edu.utez.integradorahugo.ui.screens.EnviadoScreen
import mx.edu.utez.integradorahugo.ui.screens.MapaScreen
import mx.edu.utez.integradorahugo.ui.screens.NuevoReporteScreen
import mx.edu.utez.integradorahugo.ui.screens.PerfilScreen
import mx.edu.utez.integradorahugo.ui.screens.RegistroScreen
import mx.edu.utez.integradorahugo.viewmodel.AdminViewModel
import mx.edu.utez.integradorahugo.viewmodel.ReporteViewModel

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val viewModel: ReporteViewModel = viewModel()
    val adminViewModel: AdminViewModel = viewModel()

    val inicio = remember {
        viewModel.cargarUsuario(context)
        when {
            viewModel.usuario == null -> "registro"
            viewModel.esAdmin() -> "admin"
            else -> "mapa"
        }
    }

    NavHost(navController = navController, startDestination = inicio) {
        composable("registro") {
            RegistroScreen(
                viewModel,
                onListo = { navController.navigate("mapa") { popUpTo(0) } },
                onAdmin = { navController.navigate("admin_login") }
            )
        }

        composable("admin_login") {
            AdminLoginScreen(
                viewModel,
                onListo = { navController.navigate("admin") { popUpTo(0) } },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("mapa") {
            MapaScreen(
                viewModel,
                onReporte = { id -> navController.navigate("detalle/$id") },
                onCamara = { navController.navigate("nuevo/true") },
                onReportar = { navController.navigate("nuevo/false") },
                onPerfil = { navController.navigate("perfil") }
            )
        }

        // camara=true abre la camara en cuanto entra a la pantalla
        composable(
            "nuevo/{camara}",
            arguments = listOf(navArgument("camara") { type = NavType.BoolType })
        ) {
            NuevoReporteScreen(
                viewModel,
                abrirCamara = it.arguments?.getBoolean("camara") ?: false,
                onVolver = { navController.popBackStack() },
                onEnviado = { id -> navController.navigate("enviado/$id") { popUpTo("mapa") } }
            )
        }

        composable(
            "enviado/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("id") ?: 0
            EnviadoScreen(
                onVerReporte = { navController.navigate("detalle/$id") { popUpTo("mapa") } },
                onVolverMapa = { navController.popBackStack() }
            )
        }

        composable(
            "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            DetalleScreen(viewModel, it.arguments?.getInt("id") ?: 0, onVolver = { navController.popBackStack() })
        }

        composable("perfil") {
            PerfilScreen(
                viewModel,
                onVolver = { navController.popBackStack() },
                onReporte = { id -> navController.navigate("detalle/$id") },
                onSalir = { navController.navigate("registro") { popUpTo(0) } }
            )
        }

        composable("admin") {
            AdminScreen(
                adminViewModel,
                viewModel,
                onReporte = { id -> navController.navigate("admin/detalle/$id") },
                onSalir = { navController.navigate("registro") { popUpTo(0) } }
            )
        }

        composable(
            "admin/detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            AdminDetalleScreen(adminViewModel, it.arguments?.getInt("id") ?: 0, onVolver = { navController.popBackStack() })
        }
    }
}
