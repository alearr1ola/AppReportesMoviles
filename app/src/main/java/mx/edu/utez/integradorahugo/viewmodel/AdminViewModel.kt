package mx.edu.utez.integradorahugo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.edu.utez.integradorahugo.model.Reporte
import mx.edu.utez.integradorahugo.repository.ReporteRepository

val estados = listOf("Pendiente", "En atención", "Resuelto")

class AdminViewModel : ViewModel() {
    var reportes by mutableStateOf(listOf<Reporte>())
    var filtro by mutableStateOf("Todos")
    var vista by mutableStateOf("Lista")
    var reporte by mutableStateOf<Reporte?>(null)
    var nota by mutableStateOf("")
    var mensaje by mutableStateOf("")
    var aviso by mutableStateOf("")
    var guardando by mutableStateOf(false)

    fun filtrados() = if (filtro == "Todos") reportes else reportes.filter { it.estado == filtro }

    fun contar(estado: String) = reportes.count { it.estado == estado }

    fun cargarReportes() {
        viewModelScope.launch {
            try {
                reportes = ReporteRepository.getReportes()
                mensaje = ""
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar los reportes: ${e.message}"
            }
        }
    }

    fun cargarReporte(id: Int) {
        reporte = null
        nota = ""
        aviso = ""
        viewModelScope.launch {
            try {
                reporte = ReporteRepository.getReporte(id)
                nota = reporte?.nota ?: ""
                mensaje = ""
            } catch (e: Exception) {
                mensaje = "No se pudo cargar el reporte: ${e.message}"
            }
        }
    }

    fun cambiarEstado(id: Int, estado: String) {
        guardando = true
        aviso = ""
        viewModelScope.launch {
            try {
                reporte = ReporteRepository.cambiarEstado(id, estado, nota)
                // se actualiza la lista aqui mismo para no esperar los 20 segundos
                reportes = reportes.map { if (it.id == id) reporte!! else it }
                mensaje = ""
                aviso = "Reporte marcado como $estado"
            } catch (e: Exception) {
                mensaje = "No se pudo cambiar el estado: ${e.message}"
            }
            guardando = false
        }
    }
}
