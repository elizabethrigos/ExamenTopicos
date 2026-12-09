package co.sentir.app.data.remote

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
import co.sentir.app.data.model.TokenRespuesta
import co.sentir.app.data.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Todas las llamadas pasan por el API Gateway, que enruta a cada servicio.
 * El token JWT lo agrega [AuthInterceptor].
 */
interface SentirApi {

    // ---------- Usuarios ----------
    @POST("auth/login")
    suspend fun login(@Body peticion: LoginPeticion): TokenRespuesta

    @POST("auth/registro")
    suspend fun registro(@Body peticion: RegistroPeticion): Usuario

    @GET("usuarios/me")
    suspend fun usuarioActual(): Usuario

    // ---------- Centros ----------
    @GET("centros")
    suspend fun centros(
        @Query("departamento") departamento: String? = null,
        @Query("estado") estado: String? = null,
        @Query("id_admin") idAdmin: Int? = null
    ): List<CentroResumen>

    @GET("centros/{id}")
    suspend fun centro(@Path("id") idCentro: Int): CentroDetalle

    @PUT("centros/{id}")
    suspend fun actualizarCentro(
        @Path("id") idCentro: Int,
        @Body datos: CentroActualizar
    ): CentroDetalle

    // ---------- Inventario ----------
    @GET("recursos")
    suspend fun recursos(
        @Query("categoria") categoria: String? = null,
        @Query("q") q: String? = null
    ): List<Recurso>

    @GET("centros/{id}/inventario")
    suspend fun inventario(
        @Path("id") idCentro: Int,
        @Query("categoria") categoria: String? = null,
        @Query("q") q: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 100
    ): PaginaInventario

    @GET("centros/{id}/faltantes")
    suspend fun faltantes(@Path("id") idCentro: Int): RespuestaFaltantes

    @POST("centros/{id}/ajustes")
    suspend fun ajustar(
        @Path("id") idCentro: Int,
        @Body ajuste: AjusteCrear
    ): AjusteRespuesta

    @GET("centros/{id}/resumen")
    suspend fun resumen(
        @Path("id") idCentro: Int,
        @Query("mes") mes: String? = null
    ): ResumenCentro

    @GET("centros/{id}/actividad")
    suspend fun actividad(
        @Path("id") idCentro: Int,
        @Query("mes") mes: String? = null,
        @Query("tipo") tipo: String? = null, // entradas | salidas | ajustes
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 3
    ): PaginaActividad

    // ---------- Donaciones ----------
    @POST("donaciones")
    suspend fun donar(@Body donacion: DonacionCrear): DonacionCreada

    @GET("donaciones")
    suspend fun donaciones(
        @Query("centro") centro: Int? = null,
        @Query("donante") donante: Int? = null,
        @Query("mes") mes: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 3
    ): PaginaDonaciones

    @GET("donaciones/{id}")
    suspend fun donacion(@Path("id") idDonacion: Int): DonacionDetalle

    // ---------- Entregas ----------
    @POST("entregas")
    suspend fun registrarEntrega(@Body entrega: EntregaCrear): EntregaCreada
}
