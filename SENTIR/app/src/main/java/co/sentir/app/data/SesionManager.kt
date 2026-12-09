package co.sentir.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Sesion(
    val token: String,
    val expiraEnMillis: Long,
    val idUsuario: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val idCentro: Int? = null,
    val nombreCentro: String? = null
) {
    val esAdmin: Boolean get() = rol == "admin"
    val esDonante: Boolean get() = rol == "donante"
    val primerNombre: String get() = nombre.trim().substringBefore(" ")
}

/** Guarda el token y los datos básicos del usuario en SharedPreferences. */
class SesionManager(context: Context) {

    private val prefs = context.getSharedPreferences("sentir_sesion", Context.MODE_PRIVATE)
    private val _sesion = MutableStateFlow(leer())
    val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    /** Se emite cuando el servidor rechaza el token (401) para volver al login. */
    private val _expirada = MutableStateFlow(false)
    val expirada: StateFlow<Boolean> = _expirada.asStateFlow()

    val actual: Sesion? get() = _sesion.value

    /** Token recién emitido mientras se completan los datos de la sesión (antes de publicarla). */
    @Volatile
    var tokenPendiente: String? = null

    val token: String? get() = _sesion.value?.token ?: tokenPendiente

    fun guardar(sesion: Sesion) {
        prefs.edit()
            .putString("token", sesion.token)
            .putLong("expira", sesion.expiraEnMillis)
            .putInt("id", sesion.idUsuario)
            .putString("nombre", sesion.nombre)
            .putString("correo", sesion.correo)
            .putString("rol", sesion.rol)
            .putInt("id_centro", sesion.idCentro ?: -1)
            .putString("nombre_centro", sesion.nombreCentro)
            .apply()
        tokenPendiente = null
        _expirada.value = false
        _sesion.value = sesion
    }

    fun cerrar(porExpiracion: Boolean = false) {
        tokenPendiente = null
        prefs.edit().clear().apply()
        _sesion.value = null
        _expirada.value = porExpiracion
    }

    private fun leer(): Sesion? {
        val token = prefs.getString("token", null) ?: return null
        val expira = prefs.getLong("expira", 0L)
        if (expira in 1 until System.currentTimeMillis()) {
            prefs.edit().clear().apply()
            return null
        }
        val idCentro = prefs.getInt("id_centro", -1)
        return Sesion(
            token = token,
            expiraEnMillis = expira,
            idUsuario = prefs.getInt("id", 0),
            nombre = prefs.getString("nombre", "") ?: "",
            correo = prefs.getString("correo", "") ?: "",
            rol = prefs.getString("rol", "") ?: "",
            idCentro = if (idCentro > 0) idCentro else null,
            nombreCentro = prefs.getString("nombre_centro", null)
        )
    }
}
