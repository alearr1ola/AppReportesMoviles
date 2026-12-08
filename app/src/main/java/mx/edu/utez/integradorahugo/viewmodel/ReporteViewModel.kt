package mx.edu.utez.integradorahugo.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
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
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import java.io.File

class ReporteViewModel : ViewModel() {
    var reportes by mutableStateOf(listOf<Reporte>())
    var reporte by mutableStateOf<Reporte?>(null)
    var misReportes by mutableStateOf(listOf<Reporte>())
    var usuario by mutableStateOf<Usuario?>(null)
    var mensaje by mutableStateOf("")
    var enviando by mutableStateOf(false)

    var categoria by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var foto by mutableStateOf<File?>(null)
    var latitud by mutableStateOf<Double?>(null)
    var longitud by mutableStateOf<Double?>(null)

    fun cargarUsuario(context: Context) {
        val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
        val id = preferencias.getInt("id", 0)
        if (id != 0) {
            usuario = Usuario(
                id,
                preferencias.getString("nombre", "")!!,
                preferencias.getString("correo", "")!!,
                preferencias.getString("rol", "usuario")
            )
        }
    }

    fun esAdmin() = usuario?.rol == "admin"

    fun guardarSesion(context: Context, nuevo: Usuario) {
        context.getSharedPreferences("sesion", Context.MODE_PRIVATE).edit()
            .putInt("id", nuevo.id)
            .putString("nombre", nuevo.nombre)
            .putString("correo", nuevo.correo)
            .putString("rol", nuevo.rol ?: "usuario")
            .apply()
        usuario = nuevo
        mensaje = ""
    }

    fun registrar(context: Context, nombre: String, correo: String, onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                guardarSesion(context, ReporteRepository.registrar(nombre, correo))
                onListo()
            } catch (e: HttpException) {
                mensaje = if (e.code() == 403) "Ese correo es de un administrador, entra como administrador."
                else "No se pudo registrar: ${e.message}"
            } catch (e: Exception) {
                mensaje = "No se pudo registrar: ${e.message}"
            }
        }
    }

    fun entrarAdmin(context: Context, correo: String, codigo: String, onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                guardarSesion(context, ReporteRepository.loginAdmin(correo, codigo))
                onListo()
            } catch (e: HttpException) {
                mensaje = if (e.code() == 401) "Correo o código incorrecto." else "No se pudo entrar: ${e.message}"
            } catch (e: Exception) {
                mensaje = "No se pudo entrar: ${e.message}"
            }
        }
    }

    fun cerrarSesion(context: Context) {
        context.getSharedPreferences("sesion", Context.MODE_PRIVATE).edit().clear().apply()
        usuario = null
        mensaje = ""
    }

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
                mensaje = ""
            } catch (e: Exception) {
                mensaje = "No se pudieron cargar tus reportes: ${e.message}"
            }
        }
    }

    fun obtenerUbicacion(context: Context) {
        val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        if (permiso != PackageManager.PERMISSION_GRANTED) {
            mensaje = "Da permiso de ubicación a la app."
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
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
    }

    fun enviar(onEnviado: (Int) -> Unit) {
        if (foto == null || latitud == null || categoria == "") {
            mensaje = "Elige el tipo, toma la foto y espera tu ubicación."
            return
        }
        enviando = true
        viewModelScope.launch {
            try {
                val fotoTexto = fotoChica()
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
            enviando = false
        }
    }

    fun fotoChica(): String {
        val opciones = BitmapFactory.Options()
        opciones.inSampleSize = 4
        val imagen = BitmapFactory.decodeFile(foto!!.path, opciones)

        val giro = ExifInterface(foto!!.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0)
        val matriz = Matrix()
        if (giro == ExifInterface.ORIENTATION_ROTATE_90) matriz.postRotate(90f)
        if (giro == ExifInterface.ORIENTATION_ROTATE_180) matriz.postRotate(180f)
        if (giro == ExifInterface.ORIENTATION_ROTATE_270) matriz.postRotate(270f)
        val imagenDerecha = Bitmap.createBitmap(imagen, 0, 0, imagen.width, imagen.height, matriz, true)

        val salida = ByteArrayOutputStream()
        imagenDerecha.compress(Bitmap.CompressFormat.JPEG, 80, salida)
        return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
    }
}
