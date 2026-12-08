package mx.edu.utez.integradorahugo.model

class Reporte(
    val id: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String,
    val fecha: String
)

class NuevoReporte(
    val usuarioId: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val foto: String
)

class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String
)
