package co.sentir.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.CentroActualizar
import co.sentir.app.data.model.CentroDetalle
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.aEstado
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.BotonSecundario
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.CampoTexto
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.EtiquetaValor
import co.sentir.app.ui.components.IconoCaja
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Separador
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.textoGuardado
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.launch

class PerfilCentroViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var estado by mutableStateOf<Estado<CentroDetalle>>(Estado.Cargando)
        private set
    var guardando by mutableStateOf(false)
        private set
    var errorGuardar by mutableStateOf<String?>(null)
        private set

    init { cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch { estado = repo.centro(idCentro).aEstado() }
    }

    fun guardar(datos: CentroActualizar, alTerminar: () -> Unit) {
        guardando = true; errorGuardar = null
        viewModelScope.launch {
            when (val r = repo.actualizarCentro(idCentro, datos)) {
                is Resultado.Exito -> { cargar(); alTerminar() }
                is Resultado.Error -> errorGuardar = r.mensaje
            }
            guardando = false
        }
    }
}

// ------------------------------------------------------------------
// Perfil del centro
// ------------------------------------------------------------------

@Composable
fun PantallaPerfilCentro(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    irAEditar: () -> Unit,
    cerrarSesion: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: PerfilCentroViewModel = viewModel { PerfilCentroViewModel(repo, idCentro) }
    LaunchedEffect(Unit) { if (vm.estado is Estado.Listo) vm.cargar() }

    PantallaBase(
        encabezado = {
            Encabezado(ROL_ADMIN, "Perfil del centro", sesion.nombreCentro ?: "", onAtras)
        },
        barraInferior = barra,
        pie = {
            BotonPrincipal("Editar perfil", irAEditar, icono = Icons.Outlined.Edit,
                habilitado = vm.estado is Estado.Listo)
            BotonSecundario("Cerrar sesión", cerrarSesion, icono = Icons.AutoMirrored.Outlined.Logout)
        }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val c = e.datos
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Outlined.Apartment, tamano = 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                            Spacer(Modifier.height(4.dp))
                            Text("Código ${c.codigo}", fontSize = 14.sp, color = Sentir.Gris)
                        }
                        InsigniaEstadoCentro(c.estado)
                    }
                }

                TituloSeccion("Información del centro")
                Tarjeta {
                    EtiquetaValor("Dirección", c.direccion)
                    Separador()
                    Row {
                        EtiquetaValor("Municipio", c.municipio, Modifier.weight(1f))
                        EtiquetaValor("Departamento", c.departamento, Modifier.weight(1f))
                    }
                    Separador()
                    EtiquetaValor("Horario de atención", c.horarioAtencion ?: "Sin definir")
                }

                Tarjeta {
                    Text("Contacto", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                    Spacer(Modifier.height(10.dp))
                    Row {
                        EtiquetaValor("Teléfono", c.telefono ?: "—", Modifier.weight(1f))
                        EtiquetaValor("Correo electrónico", c.correo ?: "—", Modifier.weight(1f))
                    }
                    Separador()
                    EtiquetaValor("Administrador asignado", c.administrador?.nombre ?: sesion.nombre)
                }

                CajaAviso("Tu acceso está vinculado a ${c.nombre}.", TipoCaja.Info, Icons.Outlined.Lock)
            }
        }
    }
}

// ------------------------------------------------------------------
// Editar perfil
// ------------------------------------------------------------------

@Composable
fun PantallaEditarPerfil(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    // Misma instancia de ViewModel que no comparte estado con el perfil: se recarga aquí.
    val vm: PerfilCentroViewModel = viewModel(key = "editar") { PerfilCentroViewModel(repo, idCentro) }

    PantallaBase(
        encabezado = {
            Encabezado(ROL_ADMIN, "Editar perfil", "${sesion.nombreCentro ?: ""} · Datos del centro", onAtras)
        },
        barraInferior = barra
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> FormularioPerfil(e.datos, vm, onAtras)
        }
    }
}

@Composable
private fun FormularioPerfil(c: CentroDetalle, vm: PerfilCentroViewModel, onAtras: () -> Unit) {
    var nombre by textoGuardado(c.nombre)
    var direccion by textoGuardado(c.direccion)
    var telefono by textoGuardado(c.telefono ?: "")
    var correo by textoGuardado(c.correo ?: "")
    var horario by textoGuardado(c.horarioAtencion ?: "")

    val correoOk = Formato.correoValido(correo)
    val telefonoOk = telefono.count(Char::isDigit) >= 7
    val valido = nombre.isNotBlank() && direccion.isNotBlank() && telefonoOk && correoOk

    CajaAviso(
        "${c.nombre} · ${c.codigo} · ${c.municipio}, ${c.departamento.replace("Norte de", "N. de")}",
        TipoCaja.Info, Icons.Outlined.Lock
    )
    Text("Actualiza los datos de contacto. * Campo obligatorio", fontSize = 13.sp, color = Sentir.Gris)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CampoTexto("Nombre del centro *", nombre, { nombre = it },
            error = if (nombre.isBlank()) "El nombre es obligatorio" else null)
        CampoTexto("Dirección *", direccion, { direccion = it },
            error = if (direccion.isBlank()) "La dirección es obligatoria" else null)
        CampoTexto("Teléfono *", telefono, { telefono = it }, teclado = KeyboardType.Phone,
            error = if (!telefonoOk) "Escribe un teléfono válido" else null)
        CampoTexto("Correo electrónico *", correo, { correo = it }, teclado = KeyboardType.Email,
            valido = correoOk, textoValido = "Correo válido",
            error = if (!correoOk) "Escribe un correo válido" else null)
        CampoTexto("Horario de atención", horario, { horario = it },
            placeholder = "Lunes a viernes · 8:00–17:00")
    }

    vm.errorGuardar?.let { CajaAviso(it, TipoCaja.Error) }

    BotonPrincipal(
        "Guardar cambios",
        {
            vm.guardar(
                CentroActualizar(
                    nombre = nombre.trim(),
                    direccion = direccion.trim(),
                    telefono = telefono.trim(),
                    correo = correo.trim(),
                    horarioAtencion = horario.trim().ifEmpty { null }
                ),
                onAtras
            )
        },
        icono = Icons.Filled.Check,
        habilitado = valido,
        cargando = vm.guardando
    )
    BotonSecundario("Cancelar", onAtras)
}

/** Se muestra si el admin no tiene centro asignado. */
@Composable
fun SinCentro(onAtras: () -> Unit, barra: @Composable () -> Unit) {
    PantallaBase(
        encabezado = { Encabezado(ROL_ADMIN, "Sin centro", null, onAtras) },
        barraInferior = barra
    ) {
        CajaAviso(
            "Tu usuario no tiene un centro de acopio asignado. Pide al superadministrador que te asigne uno.",
            TipoCaja.Alerta
        )
    }
}
