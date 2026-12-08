package mx.edu.utez.integradorahugo.repository

import mx.edu.utez.integradorahugo.model.NuevoReporte
import mx.edu.utez.integradorahugo.model.Usuario
import mx.edu.utez.integradorahugo.network.Service

object ReporteRepository {
    private val api = Service.api

    suspend fun getReportes() = api.getReportes()
    suspend fun getReporte(id: Int) = api.getReporte(id)
    suspend fun crearReporte(reporte: NuevoReporte) = api.crearReporte(reporte)
    suspend fun registrar(nombre: String, correo: String) = api.registrar(Usuario(0, nombre, correo))
    suspend fun getMisReportes(usuarioId: Int) = api.getMisReportes(usuarioId)
}
