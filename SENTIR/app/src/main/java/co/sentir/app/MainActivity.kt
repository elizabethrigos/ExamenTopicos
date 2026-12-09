package co.sentir.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.sentir.app.ui.NavegacionAcceso
import co.sentir.app.ui.NavegacionAdmin
import co.sentir.app.ui.NavegacionDonante
import co.sentir.app.ui.theme.SentirTema

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Íconos claros sobre el encabezado azul; barra de navegación blanca.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )
        super.onCreate(savedInstanceState)

        val app = application as SentirApp

        setContent {
            SentirTema {
                val sesion by app.sesion.sesion.collectAsStateWithLifecycle()
                val expirada by app.sesion.expirada.collectAsStateWithLifecycle()
                val actual = sesion
                val cerrar = { app.repositorio.cerrarSesion() }

                // Cada usuario tiene su propia pila de navegación.
                key(actual?.idUsuario, actual?.rol) {
                    when {
                        actual == null -> NavegacionAcceso(expirada) { /* la sesión se publica sola */ }
                        actual.esAdmin -> NavegacionAdmin(actual, cerrar)
                        else -> NavegacionDonante(actual, cerrar)
                    }
                }
            }
        }
    }
}
