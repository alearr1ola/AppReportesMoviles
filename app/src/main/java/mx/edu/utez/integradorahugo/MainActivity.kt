package mx.edu.utez.integradorahugo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import mx.edu.utez.integradorahugo.navigation.AppNavigation
import mx.edu.utez.integradorahugo.ui.theme.IntegradoraHugoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntegradoraHugoTheme {
                AppNavigation()
            }
        }
    }
}
