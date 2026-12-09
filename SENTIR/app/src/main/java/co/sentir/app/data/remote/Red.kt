package co.sentir.app.data.remote

import co.sentir.app.BuildConfig
import co.sentir.app.data.SesionManager
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

val JsonSentir = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
    encodeDefaults = true
}

/** Agrega "Authorization: Bearer <token>" y cierra la sesión si el servidor responde 401. */
class AuthInterceptor(private val sesion: SesionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sesion.token
        val esAuth = original.url.encodedPath.contains("/auth/")
        val peticion = if (token != null && !esAuth) {
            original.newBuilder().header("Authorization", "Bearer $token").build()
        } else original
        val respuesta = chain.proceed(peticion)
        if (respuesta.code == 401 && !esAuth && sesion.actual != null) {
            sesion.cerrar(porExpiracion = true)
        }
        return respuesta
    }
}

object Red {
    fun crearApi(sesion: SesionManager): SentirApi {
        val log = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
        // Los servicios están en Render (plan gratuito): el primer llamado puede
        // tardar hasta un minuto mientras el servicio "despierta".
        val cliente = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sesion))
            .addInterceptor(log)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(cliente)
            .addConverterFactory(JsonSentir.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SentirApi::class.java)
    }
}
