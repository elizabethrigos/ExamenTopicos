package co.sentir.app

import android.app.Application
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.SesionManager
import co.sentir.app.data.remote.Red

/** Contenedor simple de dependencias (sin librerías de inyección). */
class SentirApp : Application() {

    lateinit var sesion: SesionManager
        private set
    lateinit var repositorio: SentirRepositorio
        private set

    override fun onCreate() {
        super.onCreate()
        sesion = SesionManager(this)
        repositorio = SentirRepositorio(Red.crearApi(sesion), sesion)
    }
}
