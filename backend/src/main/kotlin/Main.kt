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


class Usuario(val id: Int, val nombre: String, val correo: String, val rol: String?)
class Reporte(val id: Int, val categoria: String, val descripcion: String, val latitud: Double,
              val longitud: Double, val estado: String, val fecha: String, val nota: String)
class NuevoReporte(val usuarioId: Int, val categoria: String, val descripcion: String,
                   val latitud: Double, val longitud: Double, val foto: String)
class CambioEstado(val estado: String, val nota: String?)
class LoginAdmin(val correo: String, val codigo: String)

val ESTADOS = listOf("Pendiente", "En atención", "Resuelto")

val gson = Gson()

fun conectar(): Connection =
    DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))



const val SELECT = """SELECT id, categoria, descripcion, latitud, longitud, estado, nota,
    TO_CHAR(fecha AT TIME ZONE 'America/Mexico_City', 'DD/MM/YYYY HH24:MI') AS fecha_texto FROM reportes"""

fun leer(rs: ResultSet) = Reporte(
    rs.getInt("id"),
    rs.getString("categoria"),
    rs.getString("descripcion") ?: "",
    rs.getDouble("latitud"),
    rs.getDouble("longitud"),
    rs.getString("estado"),
    rs.getString("fecha_texto"),
    rs.getString("nota") ?: ""
)

fun consultar(sql: String, vararg params: Any): List<Reporte> = conectar().use { c ->
    val st = c.prepareStatement(sql)
    params.forEachIndexed { i, p -> st.setObject(i + 1, p) }
    val rs = st.executeQuery()
    val lista = mutableListOf<Reporte>()
    while (rs.next()) lista.add(leer(rs))
    lista
}

fun buscarUsuario(c: Connection, correo: String): Usuario? {
    val st = c.prepareStatement("SELECT id, nombre, correo, rol FROM usuarios WHERE correo = ?")
    st.setString(1, correo)
    val rs = st.executeQuery()
    if (!rs.next()) return null
    return Usuario(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4))
}

fun error(ex: HttpExchange, codigo: Int, texto: String) =
    responder(ex, codigo, gson.toJson(mapOf("error" to texto)).toByteArray())



fun responder(ex: HttpExchange, codigo: Int, bytes: ByteArray, tipo: String = "application/json; charset=utf-8") {
    ex.responseHeaders.add("Content-Type", tipo)
    ex.sendResponseHeaders(codigo, bytes.size.toLong())
    ex.responseBody.use { it.write(bytes) }
}

fun json(ex: HttpExchange, objeto: Any?) =
    if (objeto == null) responder(ex, 404, """{"error":"No encontrado"}""".toByteArray())
    else responder(ex, 200, gson.toJson(objeto).toByteArray())

inline fun <reified T> cuerpo(ex: HttpExchange): T = gson.fromJson(ex.requestBody.reader(), T::class.java)



fun manejar(ex: HttpExchange) {
    val metodo = ex.requestMethod
    val partes = ex.requestURI.path.trim('/').split("/")
    println("$metodo ${ex.requestURI.path}")

    if (metodo == "HEAD") {
        ex.sendResponseHeaders(200, -1)
        ex.close()
        return
    }

    try {
        when {
            metodo == "GET" && partes == listOf("") ->
                json(ex, mapOf("estado" to "ok"))

            metodo == "GET" && partes == listOf("reportes") ->
                json(ex, consultar("$SELECT ORDER BY id DESC"))

            metodo == "GET" && partes.size == 2 && partes[0] == "reportes" ->
                json(ex, consultar("$SELECT WHERE id = ?", partes[1].toInt()).firstOrNull())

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

            metodo == "POST" && partes == listOf("reportes") -> {
                val r = cuerpo<NuevoReporte>(ex)
                val id = conectar().use { c ->
                    val st = c.prepareStatement(
                        "INSERT INTO reportes (usuario_id, categoria, descripcion, latitud, longitud, foto) VALUES (?, ?, ?, ?, ?, ?)",
                        arrayOf("ID")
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

            metodo == "PATCH" && partes.size == 3 && partes[2] == "estado" -> {
                val e = cuerpo<CambioEstado>(ex)
                if (e.estado !in ESTADOS) {
                    error(ex, 400, "Estado no válido")
                } else {
                    conectar().use { c ->
                        val st = c.prepareStatement("UPDATE reportes SET estado = ?, nota = ? WHERE id = ?")
                        st.setString(1, e.estado)
                        st.setString(2, e.nota ?: "")
                        st.setInt(3, partes[1].toInt())
                        st.executeUpdate()
                    }
                    json(ex, consultar("$SELECT WHERE id = ?", partes[1].toInt()).firstOrNull())
                }
            }

            metodo == "POST" && partes == listOf("usuarios") -> {
                val u = cuerpo<Usuario>(ex)
                val correo = u.correo.trim().lowercase()
                conectar().use { c ->
                    if (buscarUsuario(c, correo)?.rol == "admin") {
                        error(ex, 403, "Ese correo es de un administrador")
                        return
                    }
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

            metodo == "POST" && partes == listOf("admin", "login") -> {
                val l = cuerpo<LoginAdmin>(ex)
                conectar().use { c ->
                    val st = c.prepareStatement(
                        "SELECT id, nombre, correo, rol FROM usuarios WHERE correo = ? AND codigo = ? AND rol = 'admin'"
                    )
                    st.setString(1, l.correo.trim().lowercase())
                    st.setString(2, l.codigo)
                    val rs = st.executeQuery()
                    if (rs.next()) json(ex, Usuario(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)))
                    else error(ex, 401, "Correo o código incorrecto")
                }
            }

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



fun main() {
    val sentencias = object {}.javaClass.getResource("/schema.sql")!!.readText().split(";")
    conectar().use { c ->
        for (sql in sentencias) {
            if (sql.isBlank()) continue
            try {
                c.createStatement().execute(sql)
            } catch (e: SQLException) {
                if (e.errorCode != 955 && e.errorCode != 1430) throw e
            }
        }
    }

    val puerto = System.getenv("PORT")?.toInt() ?: 8080
    val server = HttpServer.create(InetSocketAddress(puerto), 0)
    server.createContext("/") { manejar(it) }
    server.executor = Executors.newFixedThreadPool(8)
    server.start()
    println("API escuchando en el puerto $puerto")
}
