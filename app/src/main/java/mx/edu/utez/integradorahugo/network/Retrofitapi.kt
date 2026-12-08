package mx.edu.utez.integradorahugo.network

import mx.edu.utez.integradorahugo.model.NuevoReporte
import mx.edu.utez.integradorahugo.model.Reporte
import mx.edu.utez.integradorahugo.model.Usuario
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface Retrofitapi {

    @GET("reportes")
    suspend fun getReportes(): List<Reporte>

    @GET("reportes/{id}")
    suspend fun getReporte(@Path("id") id: Int): Reporte

    @POST("reportes")
    suspend fun crearReporte(@Body reporte: NuevoReporte): Reporte

    @POST("usuarios")
    suspend fun registrar(@Body usuario: Usuario): Usuario

    @GET("usuarios/{id}/reportes")
    suspend fun getMisReportes(@Path("id") id: Int): List<Reporte>
}

object Service {

    const val URL = "https://TU-API.onrender.com/"   // cambia por la URL de tu API (termina en /)

    val api: Retrofitapi = Retrofit.Builder()
        .baseUrl(URL)
        // el servidor gratis tarda en despertar, por eso se espera hasta 60 s
        .client(OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(Retrofitapi::class.java)
}
