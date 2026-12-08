package mx.edu.utez.integradorahugo.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.os.CancellationSignal
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.edu.utez.integradorahugo.model.NuevoReporte
import mx.edu.utez.integradorahugo.model.Reporte
import mx.edu.utez.integradorahugo.model.Usuario
import mx.edu.utez.integradorahugo.repository.ReporteRepository
import java.io.File

class ReporteViewModel : ViewModel() {

    var reportes by mutableStateOf(listOf<Reporte>())
    var reporte by mutableStateOf<Reporte?>(null)
    var misReportes by mutableStateOf(listOf<Reporte>())
    var usuario by mutableStateOf<Usuario?>(null)
    var mensaje by mutableStateOf("")

    // Lo que se llena en el reporte nuevo
    var categoria by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var foto by mutableStateOf<File?>(null)
    var latitud by mutableStateOf<Double?>(null)
    var longitud by mutableStateOf<Double?>(null)


    // ---------- Usuario (se guarda en el celular) ----------

    fun cargarUsuario(context: Context) {
        val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
        val id = preferencias.getInt("id", 0)
        if (id != 0) {
            usuario = Usuario(id, preferencias.getString("nombre", "")!!, preferencias.getString("correo", "")!!)
        }
    }

    fun registrar(context: Context, nombre: String, correo: String, onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                val usuarioNuevo = ReporteRepository.registrar(nombre, correo)
                val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
                preferencias.edit().putInt("id", usuarioNuevo.id).apply()
                preferencias.edit().putString("nombre", usuarioNuevo.nombre).apply()
                preferencias.edit().putString("correo", usuarioNuevo.correo).apply()
                usuario = usuarioNuevo
                onListo()
            } catch (e: Exception) {
                mensaje = "No se pudo registrar: ${e.message}"
            }
        }
    }

    fun cerrarSesion(context: Context) {
        context.getSharedPreferences("sesion", Context.MODE_PRIVATE).edit().clear().apply()
        usuario = null
    }


    // ---------- Traer datos de la API ----------

    fun cargarReportes() {
        viewModelScope.launch {
            try {
                reportes = ReporteRepository.getReportes()
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar los reportes: ${e.message}"
            }
        }
    }

    fun cargarReporte(id: Int) {
        reporte = null
        viewModelScope.launch {
            try {
                reporte = ReporteRepository.getReporte(id)
            } catch (e: Exception) {
                mensaje = "No se pudo cargar el reporte: ${e.message}"
            }
        }
    }

    fun cargarMisReportes() {
        viewModelScope.launch {
            try {
                misReportes = ReporteRepository.getMisReportes(usuario!!.id)
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar tus reportes: ${e.message}"
            }
        }
    }


    // ---------- GPS ----------

    @SuppressLint("MissingPermission")
    fun obtenerUbicacion(context: Context) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try {
            LocationManagerCompat.getCurrentLocation(
                locationManager, LocationManager.GPS_PROVIDER, CancellationSignal(), ContextCompat.getMainExecutor(context)
            ) { ubicacion ->
                if (ubicacion != null) {
                    latitud = ubicacion.latitude
                    longitud = ubicacion.longitude
                } else {
                    mensaje = "No se pudo obtener tu ubicación. Activa el GPS."
                }
            }
        } catch (e: SecurityException) {
            mensaje = "Da permiso de ubicación a la app."
        }
    }


    // ---------- Mandar el reporte ----------

    fun enviar(onEnviado: (Int) -> Unit) {
        if (foto == null || latitud == null || categoria == "") {
            mensaje = "Elige el tipo, toma la foto y espera tu ubicación."
            return
        }
        viewModelScope.launch {
            try {
                // la foto se manda como texto (Base64) en el JSON
                val fotoTexto = Base64.encodeToString(foto!!.readBytes(), Base64.NO_WRAP)
                val nuevo = NuevoReporte(usuario!!.id, categoria, descripcion, latitud!!, longitud!!, fotoTexto)
                val reporteCreado = ReporteRepository.crearReporte(nuevo)

                categoria = ""
                descripcion = ""
                foto = null
                latitud = null
                longitud = null
                mensaje = ""
                onEnviado(reporteCreado.id)
            } catch (e: Exception) {
                mensaje = "No se pudo enviar: ${e.message}"
            }
        }
    }
}
