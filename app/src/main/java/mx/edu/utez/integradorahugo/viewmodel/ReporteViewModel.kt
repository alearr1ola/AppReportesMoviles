package mx.edu.utez.integradorahugo.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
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
import java.io.ByteArrayOutputStream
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
    var foto by mutableStateOf<Bitmap?>(null)
    var latitud by mutableStateOf<Double?>(null)
    var longitud by mutableStateOf<Double?>(null)


    // ---------- Usuario (se guarda en el celular) ----------

    fun cargarUsuario(context: Context) {
        val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
        val id = prefs.getInt("id", 0)
        if (id != 0) usuario = Usuario(id, prefs.getString("nombre", "")!!, prefs.getString("correo", "")!!)
    }

    fun registrar(context: Context, nombre: String, correo: String, onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                val u = ReporteRepository.registrar(nombre, correo)
                context.getSharedPreferences("sesion", Context.MODE_PRIVATE).edit()
                    .putInt("id", u.id).putString("nombre", u.nombre).putString("correo", u.correo).apply()
                usuario = u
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


    // ---------- Camara ----------

    // Lee la foto 4 veces mas chica (ImageDecoder la endereza solo)
    fun fotoTomada(archivo: File) {
        foto = ImageDecoder.decodeBitmap(ImageDecoder.createSource(archivo)) { decoder, _, _ ->
            decoder.setTargetSampleSize(4)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }


    // ---------- GPS ----------

    @SuppressLint("MissingPermission")
    fun obtenerUbicacion(context: Context) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try {
            LocationManagerCompat.getCurrentLocation(
                lm, LocationManager.GPS_PROVIDER, CancellationSignal(), ContextCompat.getMainExecutor(context)
            ) { location ->
                // si el GPS no responde usamos la ultima ubicacion
                val l = location ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (l != null) {
                    latitud = l.latitude
                    longitud = l.longitude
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
        if (foto == null || latitud == null || categoria.isEmpty()) {
            mensaje = "Elige el tipo, toma la foto y espera tu ubicación."
            return
        }
        viewModelScope.launch {
            try {
                // la foto se manda como texto (Base64) en el JSON
                val salida = ByteArrayOutputStream()
                foto!!.compress(Bitmap.CompressFormat.JPEG, 80, salida)
                val base64 = Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)

                val nuevo = ReporteRepository.crearReporte(
                    NuevoReporte(usuario!!.id, categoria, descripcion, latitud!!, longitud!!, base64)
                )
                categoria = ""; descripcion = ""; foto = null; latitud = null; longitud = null; mensaje = ""
                onEnviado(nuevo.id)
            } catch (e: Exception) {
                mensaje = "No se pudo enviar: ${e.message}"
            }
        }
    }
}
