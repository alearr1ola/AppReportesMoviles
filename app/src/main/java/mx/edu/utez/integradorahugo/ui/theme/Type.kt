package mx.edu.utez.integradorahugo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import mx.edu.utez.integradorahugo.R

// Fuentes del Figma: Manrope para titulos, Merriweather para textos
val Manrope = FontFamily(Font(R.font.manrope, FontWeight.Bold))
val Merriweather = FontFamily(Font(R.font.merriweather))

val Typography = Typography(
    titleLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
    bodyMedium = TextStyle(fontFamily = Merriweather, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = Merriweather, fontWeight = FontWeight.Bold, fontSize = 12.sp)
)
