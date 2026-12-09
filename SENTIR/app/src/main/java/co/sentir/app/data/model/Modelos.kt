package co.sentir.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Modelos tomados de los esquemas OpenAPI de cada servicio de SENTIR.

// ---------- Usuarios ----------

@Serializable
data class LoginPeticion(val correo: String, val clave: String)

@Serializable
data class RegistroPeticion(val nombre: String, val correo: String, val clave: String)

@Serializable
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String, // superadmin | admin | donante
    @SerialName("creado_en") val creadoEn: String? = null
)

@Serializable
data class TokenRespuesta(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String = "bearer",
    @SerialName("expira_en_min") val expiraEnMin: Int,
    val usuario: Usuario
)

// ---------- Centros ----------

@Serializable
data class CentroResumen(
    @SerialName("id_centro") val idCentro: Int,
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

@Serializable
data class Administrador(val id: Int, val nombre: String? = null)

@Serializable
data class CentroDetalle(
    @SerialName("id_centro") val idCentro: Int,
    val codigo: String,
    val nombre: String,
    val estado: String = "activo",
    val direccion: String,
    val municipio: String,
    val departamento: String,
    @SerialName("horario_atencion") val horarioAtencion: String? = null,
    val telefono: String? = null,
    val correo: String? = null,
    val latitud: Double,
    val longitud: Double,
    @SerialName("id_admin") val idAdmin: Int,
    val administrador: Administrador? = null
)

@Serializable
data class CentroActualizar(
    val nombre: String? = null,
    val direccion: String? = null,
    @SerialName("horario_atencion") val horarioAtencion: String? = null,
    val telefono: String? = null,
    val correo: String? = null
)

// ---------- Inventario ----------

@Serializable
data class Recurso(
    @SerialName("id_recurso") val idRecurso: Int,
    val nombre: String,
    val categoria: String,
    val unidad: String
)

@Serializable
data class ItemInventario(
    @SerialName("id_recurso") val idRecurso: Int,
    val nombre: String,
    val categoria: String,
    val unidad: String,
    val disponible: Int,
    val minimo: Int? = null,
    val faltante: Int? = null,
    val estado: String // disponible | bajo_minimo
)

@Serializable
data class PaginaInventario(
    @SerialName("id_centro") val idCentro: Int,
    val total: Int,
    val page: Int,
    val size: Int,
    val items: List<ItemInventario>
)

@Serializable
data class Faltante(
    @SerialName("id_recurso") val idRecurso: Int,
    val nombre: String,
    val unidad: String,
    val disponible: Int,
    val minimo: Int,
    val faltante: Int,
    val prioridad: String // alta | media
)

@Serializable
data class RespuestaFaltantes(
    @SerialName("id_centro") val idCentro: Int,
    val total: Int,
    val items: List<Faltante>
)

@Serializable
data class AjusteCrear(
    @SerialName("id_recurso") val idRecurso: Int,
    val tipo: String = "conteo_fisico",
    @SerialName("nueva_existencia") val nuevaExistencia: Int,
    val minimo: Int? = null,
    val motivo: String? = null
)

@Serializable
data class AjusteRespuesta(
    @SerialName("id_ajuste") val idAjuste: Int? = null,
    val cantidad: Int,
    @SerialName("disponible_anterior") val disponibleAnterior: Int,
    @SerialName("disponible_nuevo") val disponibleNuevo: Int,
    val minimo: Int? = null
)

@Serializable
data class SobreMinimo(val cuantos: Int, val de: Int, val porcentaje: Int)

@Serializable
data class ResumenCentro(
    @SerialName("id_centro") val idCentro: Int,
    val mes: String? = null,
    val recursos: Int,
    val recepciones: Int,
    val entregas: Int,
    val faltantes: Int,
    @SerialName("sobre_minimo") val sobreMinimo: SobreMinimo
)

@Serializable
data class MovimientoActividad(
    val codigo: String,
    val tipo: String, // entrada | salida | ajuste
    val titulo: String,
    val detalle: String,
    val fecha: String,
    val hora: String
)

@Serializable
data class PaginaActividad(
    val total: Int,
    val page: Int,
    val size: Int,
    val items: List<MovimientoActividad>
)

// ---------- Donaciones ----------

@Serializable
data class ItemCantidad(
    @SerialName("id_recurso") val idRecurso: Int,
    val cantidad: Int
)

@Serializable
data class DonacionCrear(
    @SerialName("id_centro") val idCentro: Int,
    val items: List<ItemCantidad>,
    val observaciones: String? = null
)

@Serializable
data class DonacionCreada(
    @SerialName("id_donacion") val idDonacion: Int,
    val codigo: String,
    val fecha: String,
    val hora: String,
    @SerialName("recibido_por") val recibidoPor: String? = null
)

@Serializable
data class ItemDetalle(
    @SerialName("id_recurso") val idRecurso: Int,
    val nombre: String,
    val unidad: String,
    val cantidad: Int
)

@Serializable
data class DonacionDetalle(
    @SerialName("id_donacion") val idDonacion: Int,
    val codigo: String,
    @SerialName("id_centro") val idCentro: Int,
    val fecha: String,
    val hora: String,
    val donante: String? = null,
    @SerialName("recibido_por") val recibidoPor: String? = null,
    val items: List<ItemDetalle>,
    val observaciones: String? = null
)

@Serializable
data class DonacionResumen(
    @SerialName("id_donacion") val idDonacion: Int,
    val codigo: String,
    @SerialName("id_centro") val idCentro: Int,
    val fecha: String,
    val hora: String,
    val donante: String? = null,
    val resumen: String
)

@Serializable
data class PaginaDonaciones(
    val total: Int,
    val page: Int,
    val size: Int,
    val items: List<DonacionResumen>
)

// ---------- Entregas ----------

@Serializable
data class EntregaCrear(
    @SerialName("tipo_destinatario") val tipoDestinatario: String,
    val destinatario: String,
    val contacto: String? = null,
    val telefono: String? = null,
    val motivo: String,
    val items: List<ItemCantidad>
)

@Serializable
data class InventarioActualizado(
    @SerialName("id_recurso") val idRecurso: Int,
    val nombre: String,
    val unidad: String,
    val antes: Int,
    val ahora: Int
)

@Serializable
data class EntregaCreada(
    @SerialName("id_entrega") val idEntrega: Int,
    val codigo: String,
    val estado: String = "completada",
    val fecha: String,
    val hora: String,
    @SerialName("registrado_por") val registradoPor: String,
    @SerialName("inventario_actualizado") val inventarioActualizado: List<InventarioActualizado>
)
