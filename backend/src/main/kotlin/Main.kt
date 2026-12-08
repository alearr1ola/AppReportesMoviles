import com.google.gson.Gson
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.SQLException
import java.util.Base64
import java.util.concurrent.Executors

// API REST: servidor HTTP de Java + Gson + Oracle (Autonomous Database)
// Variables de entorno: DB_URL (jdbc:oracle:thin:@(description=...)), DB_USER, DB_PASSWORD, PORT

class Usuario(val id: Int, val nombre: String, val correo: String)
class Reporte(val id: Int, val categoria: String, val descripcion: String, val latitud: Double,
              val longitud: Double, val estado: String, val fecha: String)
class NuevoReporte(val usuarioId: Int, val categoria: String, val descripcion: String,
                   val latitud: Double, val longitud: Double, val foto: String)
class CambioEstado(val estado: String)

val gson = Gson()

fun conectar(): Connection =
    DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))


// ---------- Consultas ----------

// La fecha sale ya formateada en hora de Mexico
const val SELECT = """SELECT id, categoria, descripcion, latitud, longitud, estado,
    TO_CHAR(fecha AT TIME ZONE 'America/Mexico_City', 'DD/MM/YYYY HH24:MI') AS fecha_texto FROM reportes"""

fun leer(rs: ResultSet) = Reporte(
    rs.getInt("id"),
    rs.getString("categoria"),
    rs.getString("descripcion") ?: "",       // en Oracle el texto vacio se guarda como NULL
    rs.getDouble("latitud"),
    rs.getDouble("longitud"),
    rs.getString("estado"),
    rs.getString("fecha_texto")
)

fun consultar(sql: String, vararg params: Any): List<Reporte> = conectar().use { c ->
    val st = c.prepareStatement(sql)
    params.forEachIndexed { i, p -> st.setObject(i + 1, p) }
    val rs = st.executeQuery()
    val lista = mutableListOf<Reporte>()
    while (rs.next()) lista.add(leer(rs))
    lista
}

fun buscarUsuario(c: Connection, correo: String): Usuario {
    val st = c.prepareStatement("SELECT id, nombre, correo FROM usuarios WHERE correo = ?")
    st.setString(1, correo)
    val rs = st.executeQuery()
    rs.next()
    return Usuario(rs.getInt(1), rs.getString(2), rs.getString(3))
}


// ---------- Respuestas HTTP ----------

fun responder(ex: HttpExchange, codigo: Int, bytes: ByteArray, tipo: String = "application/json; charset=utf-8") {
    ex.responseHeaders.add("Content-Type", tipo)
    ex.sendResponseHeaders(codigo, bytes.size.toLong())
    ex.responseBody.use { it.write(bytes) }
}

fun json(ex: HttpExchange, objeto: Any?) =
    if (objeto == null) responder(ex, 404, """{"error":"No encontrado"}""".toByteArray())
    else responder(ex, 200, gson.toJson(objeto).toByteArray())

inline fun <reified T> cuerpo(ex: HttpExchange): T = gson.fromJson(ex.requestBody.reader(), T::class.java)


// ---------- Rutas ----------

fun manejar(ex: HttpExchange) {
    val metodo = ex.requestMethod
    val partes = ex.requestURI.path.trim('/').split("/")      // ej. reportes/5/foto -> [reportes, 5, foto]
    println("$metodo ${ex.requestURI.path}")

    // Render revisa el servidor con HEAD: se contesta sin cuerpo
    if (metodo == "HEAD") {
        ex.sendResponseHeaders(200, -1)
        ex.close()
        return
    }

    try {
        when {
            // GET /  (para comprobar que la API esta viva)
            metodo == "GET" && partes == listOf("") ->
                json(ex, mapOf("estado" to "ok"))

            // GET /reportes
            metodo == "GET" && partes == listOf("reportes") ->
                json(ex, consultar("$SELECT ORDER BY id DESC"))

            // GET /reportes/{id}
            metodo == "GET" && partes.size == 2 && partes[0] == "reportes" ->
                json(ex, consultar("$SELECT WHERE id = ?", partes[1].toInt()).firstOrNull())

            // GET /reportes/{id}/foto
            metodo == "GET" && partes.size == 3 && partes[2] == "foto" -> conectar().use { c ->
                val st = c.prepareStatement("SELECT foto FROM reportes WHERE id = ?")
                st.setInt(1, partes[1].toInt())
                val rs = st.executeQuery()
                if (rs.next()) {
                    val blob = rs.getBlob(1)
                    responder(ex, 200, blob.getBytes(1, blob.length().toInt()), "image/jpeg")
                } else {
                    json(ex, null)
                }
            }

            // POST /reportes
            metodo == "POST" && partes == listOf("reportes") -> {
                val r = cuerpo<NuevoReporte>(ex)
                val id = conectar().use { c ->
                    val st = c.prepareStatement(
                        "INSERT INTO reportes (usuario_id, categoria, descripcion, latitud, longitud, foto) VALUES (?, ?, ?, ?, ?, ?)",
                        arrayOf("ID")                                   // para recuperar el id generado
                    )
                    st.setInt(1, r.usuarioId)
                    st.setString(2, r.categoria)
                    st.setString(3, r.descripcion)
                    st.setDouble(4, r.latitud)
                    st.setDouble(5, r.longitud)
                    st.setBytes(6, Base64.getDecoder().decode(r.foto))
                    st.executeUpdate()
                    val llaves = st.generatedKeys
                    llaves.next()
                    llaves.getInt(1)
                }
                json(ex, consultar("$SELECT WHERE id = ?", id).first())
            }

            // PATCH /reportes/{id}/estado  (para la demo: Recibido, En revisión, Resuelto)
            metodo == "PATCH" && partes.size == 3 && partes[2] == "estado" -> {
                val e = cuerpo<CambioEstado>(ex)
                conectar().use { c ->
                    val st = c.prepareStatement("UPDATE reportes SET estado = ? WHERE id = ?")
                    st.setString(1, e.estado)
                    st.setInt(2, partes[1].toInt())
                    st.executeUpdate()
                }
                json(ex, consultar("$SELECT WHERE id = ?", partes[1].toInt()).firstOrNull())
            }

            // POST /usuarios  (si el correo ya existe, solo actualiza el nombre y lo devuelve)
            metodo == "POST" && partes == listOf("usuarios") -> {
                val u = cuerpo<Usuario>(ex)
                val correo = u.correo.trim().lowercase()
                conectar().use { c ->
                    val st = c.prepareStatement(
                        """MERGE INTO usuarios u
                           USING (SELECT ? AS nombre, ? AS correo FROM dual) n ON (u.correo = n.correo)
                           WHEN MATCHED THEN UPDATE SET u.nombre = n.nombre
                           WHEN NOT MATCHED THEN INSERT (nombre, correo) VALUES (n.nombre, n.correo)"""
                    )
                    st.setString(1, u.nombre)
                    st.setString(2, correo)
                    st.executeUpdate()
                    json(ex, buscarUsuario(c, correo))
                }
            }

            // GET /usuarios/{id}/reportes
            metodo == "GET" && partes.size == 3 && partes[0] == "usuarios" ->
                json(ex, consultar("$SELECT WHERE usuario_id = ? ORDER BY id DESC", partes[1].toInt()))

            else -> json(ex, null)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        responder(ex, 500, gson.toJson(mapOf("error" to e.message)).toByteArray())
    } finally {
        ex.close()
    }
}


// ---------- Inicio ----------

fun main() {
    // Crea las tablas; si ya existen Oracle da el error ORA-00955 y se ignora
    val sentencias = object {}.javaClass.getResource("/schema.sql")!!.readText().split(";")
    conectar().use { c ->
        for (sql in sentencias) {
            if (sql.isBlank()) continue
            try {
                c.createStatement().execute(sql)
            } catch (e: SQLException) {
                if (e.errorCode != 955) throw e
            }
        }
    }

    val puerto = System.getenv("PORT")?.toInt() ?: 8080
    val server = HttpServer.create(InetSocketAddress(puerto), 0)
    server.createContext("/") { manejar(it) }
    server.executor = Executors.newFixedThreadPool(8)       // atiende hasta 8 peticiones a la vez
    server.start()
    println("API escuchando en el puerto $puerto")
}
