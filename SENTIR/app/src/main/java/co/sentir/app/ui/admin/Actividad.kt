package co.sentir.app.ui.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.MovimientoActividad
import co.sentir.app.data.model.PaginaActividad
import co.sentir.app.data.model.ResumenCentro
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.aEstado
import co.sentir.app.ui.components.BarraProgreso
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.Ficha
import co.sentir.app.ui.components.Paginador
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Separador
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.components.Vacio
import co.sentir.app.ui.components.textoRango
import co.sentir.app.ui.components.totalPaginas
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.launch
import java.time.YearMonth

private const val TAM_ACTIVIDAD = 3

/** Filtros de la API: null = todos, "entradas", "salidas", "ajustes". */
private val filtrosTipo = listOf(null to "Todos", "entradas" to "Entradas", "salidas" to "Salidas", "ajustes" to "Ajustes")

class ActividadViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var mes by mutableStateOf(YearMonth.now())
        private set
    var tipo by mutableStateOf<String?>(null)
        private set
    var pagina by mutableStateOf(1)
        private set
    var resumen by mutableStateOf<Estado<ResumenCentro>>(Estado.Cargando)
        private set
    var movimientos by mutableStateOf<Estado<PaginaActividad>>(Estado.Cargando)
        private set
    var actualizado by mutableStateOf(Formato.ahoraHora())
        private set

    init { cargarTodo() }

    fun elegirMes(m: YearMonth) { mes = m; pagina = 1; cargarTodo() }
    fun elegirTipo(t: String?) { tipo = t; pagina = 1; cargarMovimientos() }
    fun irAPagina(p: Int) { pagina = p; cargarMovimientos() }

    fun cargarTodo() {
        resumen = Estado.Cargando
        viewModelScope.launch {
            resumen = repo.resumen(idCentro, Formato.mesApi(mes)).aEstado()
            actualizado = Formato.ahoraHora()
        }
        cargarMovimientos()
    }

    fun cargarMovimientos() {
        movimientos = Estado.Cargando
        viewModelScope.launch {
            movimientos = repo.actividad(idCentro, Formato.mesApi(mes), tipo, pagina, TAM_ACTIVIDAD).aEstado()
        }
    }
}

@Composable
fun PantallaActividad(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: ActividadViewModel = viewModel { ActividadViewModel(repo, idCentro) }

    PantallaBase(
        encabezado = {
            Encabezado(ROL_ADMIN, "Actividad del centro", "${sesion.nombreCentro ?: ""} · Movimientos y estadísticas", onAtras)
        },
        barraInferior = barra
    ) {
        SelectorMes(vm.mes, vm::elegirMes, textoFiltro = "Fechas", mostrarAnterior = false) {
            FichaTipo(vm.tipo, vm::elegirTipo)
        }

        TituloSeccion("Estadísticas básicas", "Actualizado · ${vm.actualizado}")
        when (val e = vm.resumen) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargarTodo)
            is Estado.Listo -> {
                val r = e.datos
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Cifra(r.recepciones, "Recepciones", Modifier.weight(1f))
                    Cifra(r.entregas, "Entregas", Modifier.weight(1f))
                    Cifra(r.faltantes, "Faltantes", Modifier.weight(1f))
                }
                Tarjeta {
                    Row {
                        Text("Recursos sobre el mínimo", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
                        Text("${r.sobreMinimo.cuantos} de ${r.sobreMinimo.de} · ${r.sobreMinimo.porcentaje} %",
                            fontSize = 14.sp, color = Sentir.AzulOscuro)
                    }
                    Spacer(Modifier.height(10.dp))
                    BarraProgreso(r.sobreMinimo.porcentaje / 100f, Sentir.Verde)
                }
            }
        }

        TituloSeccion("Historial de movimientos")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filtrosTipo.forEach { (clave, nombre) -> Ficha(nombre, vm.tipo == clave) { vm.elegirTipo(clave) } }
        }

        when (val e = vm.movimientos) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargarMovimientos)
            is Estado.Listo -> {
                val p = e.datos
                if (p.items.isEmpty()) Vacio("No hay movimientos con estos filtros.")
                else Tarjeta {
                    p.items.forEachIndexed { i, m ->
                        if (i > 0) Separador()
                        FilaMovimiento(m)
                    }
                }
                Paginador(
                    textoRango(vm.pagina, TAM_ACTIVIDAD, p.total, "movimientos"),
                    vm.pagina, totalPaginas(p.total, TAM_ACTIVIDAD),
                    { vm.irAPagina(vm.pagina - 1) }, { vm.irAPagina(vm.pagina + 1) }
                )
            }
        }
    }
}

/** Ficha "Tipo" con menú; se sincroniza con las fichas del historial. */
@Composable
private fun FichaTipo(tipo: String?, onElegir: (String?) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Ficha(filtrosTipo.firstOrNull { it.first == tipo && tipo != null }?.second ?: "Tipo", tipo != null) { abierto = true }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            filtrosTipo.forEach { (clave, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = { abierto = false; onElegir(clave) })
            }
        }
    }
}

@Composable
private fun FilaMovimiento(m: MovimientoActividad) {
    val (icono, color) = when (m.tipo) {
        "entrada" -> Icons.Filled.ArrowDownward to Sentir.Verde
        "salida" -> Icons.Filled.ArrowUpward to Sentir.Azul
        else -> Icons.Filled.Tune to Sentir.Ambar
    }
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.width(30.dp)) {
            Spacer(Modifier.height(22.dp))
            // Flechas diagonales: ↙ entrada, ↗ salida
            Icon(icono, null, tint = color, modifier = Modifier.size(20.dp).rotate(if (m.tipo == "ajuste") 0f else 45f))
        }
        Column(Modifier.weight(1f)) {
            Row {
                Text(m.codigo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro,
                    modifier = Modifier.weight(1f))
                Text(Formato.fechaHoraCorta(m.fecha, m.hora), fontSize = 12.sp, color = Sentir.Gris)
            }
            Spacer(Modifier.height(4.dp))
            Text(m.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(4.dp))
            Text(m.detalle, fontSize = 13.sp, color = Sentir.Gris)
        }
    }
}
