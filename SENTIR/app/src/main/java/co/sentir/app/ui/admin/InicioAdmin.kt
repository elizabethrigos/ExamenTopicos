package co.sentir.app.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.CentroDetalle
import co.sentir.app.data.model.ResumenCentro
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.IconoCaja
import co.sentir.app.ui.components.Insignia
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Separador
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.components.TipoInsignia
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.time.YearMonth

data class DatosInicio(val centro: CentroDetalle, val resumen: ResumenCentro)

class InicioAdminViewModel(private val repo: SentirRepositorio, private val idCentro: Int?) : ViewModel() {
    var estado by mutableStateOf<Estado<DatosInicio>>(Estado.Cargando)
        private set
    var actualizado by mutableStateOf(Formato.ahora())
        private set

    init { cargar() }

    fun cargar() {
        if (idCentro == null) {
            estado = Estado.Error("Tu usuario no tiene un centro de acopio asignado. Pide al superadministrador que te asigne uno.")
            return
        }
        estado = Estado.Cargando
        viewModelScope.launch {
            val c = async { repo.centro(idCentro) }
            val r = async { repo.resumen(idCentro, Formato.mesApi(YearMonth.now())) }
            val centro = c.await()
            val resumen = r.await()
            estado = when {
                centro is Resultado.Error -> Estado.Error(centro.mensaje)
                resumen is Resultado.Error -> Estado.Error(resumen.mensaje)
                else -> Estado.Listo(
                    DatosInicio((centro as Resultado.Exito).datos, (resumen as Resultado.Exito).datos)
                )
            }
            actualizado = Formato.ahora()
        }
    }
}

@Composable
fun PantallaInicioAdmin(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    irARecibidos: () -> Unit,
    irAInventario: () -> Unit,
    irAFaltantes: () -> Unit,
    irAActividad: () -> Unit,
    irAEntrega: () -> Unit
) {
    val repo = repositorio()
    val vm: InicioAdminViewModel = viewModel { InicioAdminViewModel(repo, sesion.idCentro) }
    LaunchedEffect(Unit) { if (vm.estado !is Estado.Cargando) vm.cargar() }

    val nombreCentro = (vm.estado as? Estado.Listo)?.datos?.centro?.nombre ?: sesion.nombreCentro ?: "Tu centro"

    PantallaBase(
        encabezado = {
            Encabezado(
                rol = ROL_ADMIN,
                titulo = "Hola, ${sesion.primerNombre}",
                subtitulo = "$nombreCentro · Tu comunidad, más cerca",
                accion = {
                    Icon(
                        Icons.Outlined.NotificationsNone, "Alertas", tint = Color.White,
                        modifier = Modifier.clip(CircleShape).clickable(onClick = irAFaltantes).padding(6.dp).size(26.dp)
                    )
                }
            )
        },
        barraInferior = barra,
        pie = { BotonPrincipal("Registrar entrega", irAEntrega, icono = Icons.Filled.Add) }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val centro = e.datos.centro
                val resumen = e.datos.resumen

                Tarjeta(padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(centro.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                            color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
                        InsigniaEstadoCentro(centro.estado)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("${Formato.barrio(centro.direccion)} · ${centro.municipio}", fontSize = 14.sp, color = Sentir.Gris)
                    Spacer(Modifier.height(14.dp))
                    CajaAviso("Administras únicamente este centro.", TipoCaja.Info, Icons.Outlined.Shield)
                }

                TituloSeccion("Tu centro de un vistazo", vm.actualizado)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Cifra(resumen.recursos, "Recursos", Modifier.weight(1f))
                    Cifra(resumen.recepciones, "Recepciones", Modifier.weight(1f))
                    Cifra(resumen.entregas, "Entregas", Modifier.weight(1f))
                }

                TituloSeccion("¿Qué necesitas hacer?")
                Tarjeta(padding = 14.dp) {
                    FilaAccion(Icons.Outlined.MoveToInbox, "Recursos recibidos", "Consulta las donaciones", irARecibidos)
                    Separador()
                    FilaAccion(Icons.Outlined.Widgets, "Gestionar inventario", "Existencias y mínimos", irAInventario)
                    Separador()
                    val n = resumen.faltantes
                    FilaAccion(
                        Icons.Outlined.Warning, "Recursos faltantes",
                        when (n) { 0 -> "Todo sobre el mínimo"; 1 -> "1 recurso por reponer"; else -> "$n recursos por reponer" },
                        irAFaltantes
                    )
                    Separador()
                    FilaAccion(Icons.Outlined.BarChart, "Movimientos y estadísticas", "Actividad de tu centro", irAActividad)
                }
            }
        }
    }
}

@Composable
fun InsigniaEstadoCentro(estado: String) {
    if (estado == "activo") Insignia("Activo", TipoInsignia.Verde)
    else Insignia("Inactivo", TipoInsignia.Rojo)
}

/** Tarjeta pequeña con una cifra grande y su etiqueta. */
@Composable
fun Cifra(valor: Int, etiqueta: String, modifier: Modifier = Modifier) {
    Tarjeta(modifier = modifier, padding = 14.dp) {
        Text(valor.toString(), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
        Spacer(Modifier.height(6.dp))
        Text(etiqueta, fontSize = 13.sp, color = Sentir.Gris)
    }
}

/** Fila con ícono, título, subtítulo y flecha. */
@Composable
fun FilaAccion(icono: ImageVector, titulo: String, subtitulo: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCaja(icono)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(2.dp))
            Text(subtitulo, fontSize = 13.sp, color = Sentir.Gris)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = Sentir.AzulOscuro)
    }
}
