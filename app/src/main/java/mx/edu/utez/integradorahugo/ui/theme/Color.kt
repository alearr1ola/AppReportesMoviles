package mx.edu.utez.integradorahugo.ui.theme

import androidx.compose.ui.graphics.Color

val Verde = Color(0xFF009574)
val Azul = Color(0xFF002E60)
val VerdeAccion = Color(0xFF00735A)
val Naranja = Color(0xFFE07B00)

fun colorEstado(estado: String) = when (estado) {
    "Pendiente" -> Naranja
    "En atención" -> Azul
    "Resuelto" -> Verde
    else -> Color.Gray
}
