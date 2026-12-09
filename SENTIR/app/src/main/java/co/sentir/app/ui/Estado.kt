package co.sentir.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import co.sentir.app.SentirApp
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio

/** Estado de una carga de datos en pantalla. */
sealed interface Estado<out T> {
    data object Cargando : Estado<Nothing>
    data class Listo<T>(val datos: T) : Estado<T>
    data class Error(val mensaje: String) : Estado<Nothing>
}

fun <T> Resultado<T>.aEstado(): Estado<T> = when (this) {
    is Resultado.Exito -> Estado.Listo(datos)
    is Resultado.Error -> Estado.Error(mensaje)
}

/** Repositorio único de la app, para crear los ViewModel. */
@Composable
fun repositorio(): SentirRepositorio =
    (LocalContext.current.applicationContext as SentirApp).repositorio

const val ROL_ADMIN = "Administrador del centro"
const val ROL_DONANTE = "Donante"

/** Texto de formulario que sobrevive a la rotación de pantalla. */
@Composable
fun textoGuardado(inicial: String): MutableState<String> = rememberSaveable { mutableStateOf(inicial) }
