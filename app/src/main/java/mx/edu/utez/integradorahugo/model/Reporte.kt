package mx.edu.utez.integradorahugo.model

// Asi llega un reporte desde la API
class Reporte(
    val id: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String,
    val fecha: String
)

// Lo que mandamos para crear un reporte nuevo
class NuevoReporte(
    val usuarioId: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val foto: String
)

// El usuario que se registra en la app
class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String
)
