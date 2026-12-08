package mx.edu.utez.integradorahugo.model

class Reporte(
    val id: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String,       // Recibido, En revisión, Resuelto
    val fecha: String         // ya viene con formato desde el servidor
)

class NuevoReporte(
    val usuarioId: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val foto: String          // JPEG en Base64
)

class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String
)
