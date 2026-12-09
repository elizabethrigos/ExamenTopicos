package co.sentir.app.data

import co.sentir.app.data.model.AjusteCrear
import co.sentir.app.data.model.AjusteRespuesta
import co.sentir.app.data.model.CentroActualizar
import co.sentir.app.data.model.CentroDetalle
import co.sentir.app.data.model.CentroResumen
import co.sentir.app.data.model.DonacionCrear
import co.sentir.app.data.model.DonacionCreada
import co.sentir.app.data.model.DonacionDetalle
import co.sentir.app.data.model.EntregaCreada
import co.sentir.app.data.model.EntregaCrear
import co.sentir.app.data.model.LoginPeticion
import co.sentir.app.data.model.PaginaActividad
import co.sentir.app.data.model.PaginaDonaciones
import co.sentir.app.data.model.PaginaInventario
import co.sentir.app.data.model.Recurso
import co.sentir.app.data.model.RegistroPeticion
import co.sentir.app.data.model.RespuestaFaltantes
import co.sentir.app.data.model.ResumenCentro
import co.sentir.app.data.model.Usuario
import co.sentir.app.data.remote.JsonSentir
import co.sentir.app.data.remote.SentirApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/** Resultado de una llamada: éxito con datos o error con un mensaje listo para mostrar. */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>
    data class Error(val mensaje: String, val codigo: Int? = null) : Resultado<Nothing>
}

class SentirRepositorio(
    private val api: SentirApi,
    private val sesion: SesionManager
) {
    private var cacheRecursos: List<Recurso>? = null
    private val cacheNombresCentro = mutableMapOf<Int, String>()

    // ---------- Autenticación ----------

    suspend fun login(correo: String, clave: String): Resultado<Sesion> = llamar {
        val token = api.login(LoginPeticion(correo.trim(), clave))
        val u = token.usuario
        var nueva = Sesion(
            token = token.accessToken,
            expiraEnMillis = System.currentTimeMillis() + token.expiraEnMin * 60_000L,
            idUsuario = u.id,
            nombre = u.nombre,
            correo = u.correo,
            rol = u.rol
        )
        if (u.rol == "admin") {
            // El token pendiente permite consultar el centro antes de publicar la sesión.
            sesion.tokenPendiente = token.accessToken
            try {
                val centro = api.centros(idAdmin = u.id).firstOrNull()
                nueva = nueva.copy(idCentro = centro?.idCentro, nombreCentro = centro?.nombre)
            } finally {
                sesion.tokenPendiente = null
            }
        }
        if (u.rol != "superadmin") sesion.guardar(nueva)
        nueva
    }

    suspend fun registrarDonante(nombre: String, correo: String, clave: String): Resultado<Sesion> {
        val registro = llamar { api.registro(RegistroPeticion(nombre.trim(), correo.trim(), clave)) }
        if (registro is Resultado.Error) return registro
        return login(correo, clave)
    }

    fun cerrarSesion() {
        cacheRecursos = null
        cacheNombresCentro.clear()
        sesion.cerrar()
    }

    suspend fun usuarioActual(): Resultado<Usuario> = llamar { api.usuarioActual() }

    // ---------- Centros ----------

    suspend fun centros(departamento: String): Resultado<List<CentroResumen>> = llamar {
        api.centros(departamento = departamento, estado = "activo").also { lista ->
            lista.forEach { cacheNombresCentro[it.idCentro] = it.nombre }
        }
    }

    suspend fun centro(idCentro: Int): Resultado<CentroDetalle> = llamar {
        api.centro(idCentro).also { cacheNombresCentro[it.idCentro] = it.nombre }
    }

    suspend fun actualizarCentro(idCentro: Int, datos: CentroActualizar): Resultado<CentroDetalle> =
        llamar {
            api.actualizarCentro(idCentro, datos).also { c ->
                cacheNombresCentro[c.idCentro] = c.nombre
                sesion.actual?.let { s -> sesion.guardar(s.copy(nombreCentro = c.nombre)) }
            }
        }

    /** Nombre de un centro; si no está en caché lo consulta. */
    suspend fun nombreCentro(idCentro: Int): String {
        cacheNombresCentro[idCentro]?.let { return it }
        return when (val r = centro(idCentro)) {
            is Resultado.Exito -> r.datos.nombre
            is Resultado.Error -> "Centro #$idCentro"
        }
    }

    // ---------- Inventario ----------

    suspend fun recursos(): Resultado<List<Recurso>> {
        cacheRecursos?.let { return Resultado.Exito(it) }
        return llamar { api.recursos().also { cacheRecursos = it } }
    }

    suspend fun inventario(
        idCentro: Int,
        categoria: String? = null,
        q: String? = null,
        page: Int = 1,
        size: Int = 100
    ): Resultado<PaginaInventario> = llamar {
        api.inventario(idCentro, categoria, q?.takeIf { it.isNotBlank() }, page, size)
    }

    suspend fun faltantes(idCentro: Int): Resultado<RespuestaFaltantes> =
        llamar { api.faltantes(idCentro) }

    suspend fun ajustar(idCentro: Int, ajuste: AjusteCrear): Resultado<AjusteRespuesta> =
        llamar { api.ajustar(idCentro, ajuste) }

    suspend fun resumen(idCentro: Int, mes: String?): Resultado<ResumenCentro> =
        llamar { api.resumen(idCentro, mes) }

    suspend fun actividad(
        idCentro: Int,
        mes: String?,
        tipo: String?,
        page: Int,
        size: Int = 3
    ): Resultado<PaginaActividad> = llamar { api.actividad(idCentro, mes, tipo, page, size) }

    // ---------- Donaciones ----------

    suspend fun donar(donacion: DonacionCrear): Resultado<DonacionCreada> =
        llamar { api.donar(donacion) }

    suspend fun donacionesCentro(idCentro: Int, mes: String?, page: Int, size: Int = 3)
            : Resultado<PaginaDonaciones> = llamar { api.donaciones(centro = idCentro, mes = mes, page = page, size = size) }

    suspend fun donacionesDonante(idDonante: Int, page: Int, size: Int = 3)
            : Resultado<PaginaDonaciones> = llamar { api.donaciones(donante = idDonante, page = page, size = size) }

    suspend fun donacion(idDonacion: Int): Resultado<DonacionDetalle> =
        llamar { api.donacion(idDonacion) }

    // ---------- Entregas ----------

    suspend fun registrarEntrega(entrega: EntregaCrear): Resultado<EntregaCreada> =
        llamar { api.registrarEntrega(entrega) }

    // ---------- Manejo de errores ----------

    private suspend fun <T> llamar(bloque: suspend () -> T): Resultado<T> = try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resultado.Error(mensajeHttp(e), e.code())
    } catch (e: SocketTimeoutException) {
        Resultado.Error("El servidor tardó demasiado en responder. Intenta de nuevo en un momento.")
    } catch (e: IOException) {
        Resultado.Error("No hay conexión con el servidor. Revisa tu internet e intenta de nuevo.")
    } catch (e: Exception) {
        Resultado.Error("Ocurrió un error inesperado: ${e.message ?: e.javaClass.simpleName}")
    }

    private fun mensajeHttp(e: HttpException): String {
        val detalle = try {
            val cuerpo = e.response()?.errorBody()?.string().orEmpty()
            val json = JsonSentir.parseToJsonElement(cuerpo).jsonObject["detail"]
            when (json) {
                is JsonPrimitive -> json.contentOrNull
                // Errores 422 de validación: lista de {loc, msg, type}
                is JsonArray -> json.mapNotNull {
                    (it as? JsonObject)?.get("msg")?.jsonPrimitive?.contentOrNull
                }.joinToString("\n").ifBlank { null }
                else -> null
            }
        } catch (ex: Exception) {
            null
        }
        if (!detalle.isNullOrBlank()) return detalle
        return when (e.code()) {
            400 -> "Los datos enviados no son válidos."
            401 -> "Tu sesión expiró. Inicia sesión de nuevo."
            403 -> "No tienes permiso para realizar esta acción."
            404 -> "No se encontró la información solicitada."
            409 -> "La operación entra en conflicto con los datos actuales."
            422 -> "Revisa los datos del formulario."
            502, 503, 504 -> "El servicio no está disponible en este momento. Intenta de nuevo."
            else -> "Error del servidor (${e.code()})."
        }
    }
}
