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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.MarkunreadMailbox
import androidx.compose.material.icons.outlined.Widgets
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.DonacionDetalle
import co.sentir.app.data.model.PaginaDonaciones
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.ROL_DONANTE
import co.sentir.app.ui.aEstado
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.BotonSecundario
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.EtiquetaValor
import co.sentir.app.ui.components.Ficha
import co.sentir.app.ui.components.Insignia
import co.sentir.app.ui.components.Paginador
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Separador
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.components.TipoInsignia
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.components.Vacio
import co.sentir.app.ui.components.textoRango
import co.sentir.app.ui.components.totalPaginas
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.time.YearMonth

private const val TAM_PAGINA = 3

// ------------------------------------------------------------------
// Recursos recibidos (lista de donaciones del centro)
// ------------------------------------------------------------------

class RecibidosViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var mes by mutableStateOf(YearMonth.now())
        private set
    var pagina by mutableStateOf(1)
        private set
    var estado by mutableStateOf<Estado<PaginaDonaciones>>(Estado.Cargando)
        private set

    init { cargar() }

    fun elegirMes(m: YearMonth) { mes = m; pagina = 1; cargar() }
    fun irAPagina(p: Int) { pagina = p; cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch {
            estado = repo.donacionesCentro(idCentro, Formato.mesApi(mes), pagina, TAM_PAGINA).aEstado()
        }
    }
}

@Composable
fun PantallaRecursosRecibidos(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    abrirDetalle: (Int) -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: RecibidosViewModel = viewModel { RecibidosViewModel(repo, idCentro) }

    PantallaBase(
        encabezado = { Encabezado(ROL_ADMIN, "Recursos recibidos", sesion.nombreCentro, onAtras) },
        barraInferior = barra
    ) {
        SelectorMes(vm.mes, vm::elegirMes)

        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val p = e.datos
                val mesTexto = Formato.mesMinuscula(vm.mes)
                CajaAviso(
                    when (p.total) {
                        0 -> "Aún no hay recepciones en $mesTexto."
                        1 -> "1 recepción en $mesTexto. Gracias por sumar."
                        else -> "${p.total} recepciones en $mesTexto. Gracias por sumar."
                    },
                    TipoCaja.Info, Icons.Outlined.FavoriteBorder
                )
                TituloSeccion("Donaciones recientes", "Orden: más recientes")
                if (p.items.isEmpty()) Vacio("No hay donaciones registradas en este mes.")
                p.items.forEach { d ->
                    TarjetaDonacion(
                        cabecera = "${d.codigo} · ${Formato.fechaHoraCorta(d.fecha, d.hora)}",
                        titulo = d.donante ?: "Donante",
                        detalle = d.resumen,
                        onClick = { abrirDetalle(d.idDonacion) }
                    )
                }
                Paginador(
                    textoRango(vm.pagina, TAM_PAGINA, p.total, "recepciones"),
                    vm.pagina, totalPaginas(p.total, TAM_PAGINA),
                    { vm.irAPagina(vm.pagina - 1) }, { vm.irAPagina(vm.pagina + 1) }
                )
                Text(
                    "Selecciona una recepción para ver su origen y los recursos ingresados al inventario.",
                    fontSize = 13.sp, color = Sentir.Gris
                )
            }
        }
    }
}

/** Fichas de mes: mes actual, mes anterior y "Filtrar" con los últimos 12 meses. */
@Composable
fun SelectorMes(
    mes: YearMonth,
    onElegir: (YearMonth) -> Unit,
    textoFiltro: String = "Filtrar",
    mostrarAnterior: Boolean = true,
    extra: @Composable () -> Unit = {}
) {
    val actual = YearMonth.now()
    val anterior = actual.minusMonths(1)
    var abierto by remember { mutableStateOf(false) }
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Ficha(Formato.mesAnio(actual), mes == actual) { onElegir(actual) }
        if (mostrarAnterior) Ficha(Formato.mes(anterior), mes == anterior) { onElegir(anterior) }
        val otro = mes != actual && (!mostrarAnterior || mes != anterior)
        Box {
            Ficha(if (otro) Formato.mesAnio(mes) else textoFiltro, otro) { abierto = true }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                (0L until 12L).map { actual.minusMonths(it) }.forEach { m ->
                    DropdownMenuItem(
                        text = { Text(Formato.mesAnio(m)) },
                        onClick = { abierto = false; onElegir(m) }
                    )
                }
            }
        }
        extra()
    }
}

/** Tarjeta de una donación: "REC-018 · 6 oct · 14:20", insignia Recibido, título y detalle. */
@Composable
fun TarjetaDonacion(cabecera: String, titulo: String, detalle: String, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(cabecera, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro,
                modifier = Modifier.weight(1f))
            Insignia("Recibido", TipoInsignia.Verde)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.MarkunreadMailbox, null, tint = Sentir.AzulOscuro, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                Spacer(Modifier.height(2.dp))
                Text(detalle, fontSize = 13.sp, color = Sentir.Gris)
            }
            Icon(Icons.Filled.ChevronRight, null, tint = Sentir.AzulOscuro)
        }
    }
}

// ------------------------------------------------------------------
// Detalle de recepción (admin) / detalle de donación (donante)
// ------------------------------------------------------------------

data class DatosDetalle(val donacion: DonacionDetalle, val categorias: Map<Int, String>, val centro: String)

class DetalleDonacionViewModel(private val repo: SentirRepositorio, private val idDonacion: Int) : ViewModel() {
    var estado by mutableStateOf<Estado<DatosDetalle>>(Estado.Cargando)
        private set

    init { cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch {
            val rec = async { repo.recursos() }
            when (val d = repo.donacion(idDonacion)) {
                is Resultado.Error -> estado = Estado.Error(d.mensaje)
                is Resultado.Exito -> {
                    val categorias = (rec.await() as? Resultado.Exito)?.datos
                        ?.associate { it.idRecurso to it.categoria } ?: emptyMap()
                    val centro = repo.nombreCentro(d.datos.idCentro)
                    estado = Estado.Listo(DatosDetalle(d.datos, categorias, centro))
                }
            }
        }
    }
}

@Composable
fun PantallaDetalleDonacion(
    idDonacion: Int,
    esAdmin: Boolean,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    irAInventario: () -> Unit
) {
    val repo = repositorio()
    val vm: DetalleDonacionViewModel = viewModel(key = "donacion-$idDonacion") {
        DetalleDonacionViewModel(repo, idDonacion)
    }
    val listo = vm.estado as? Estado.Listo
    val codigo = listo?.datos?.donacion?.codigo ?: ""

    PantallaBase(
        encabezado = {
            Encabezado(
                if (esAdmin) ROL_ADMIN else ROL_DONANTE,
                if (esAdmin) "Detalle de recepción" else "Detalle de donación",
                listo?.let { "${it.datos.centro} · $codigo" },
                onAtras
            )
        },
        barraInferior = barra,
        pie = {
            if (esAdmin) BotonPrincipal("Ver inventario", irAInventario, icono = Icons.Outlined.Widgets)
            else BotonSecundario("Volver", onAtras)
        }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val d = e.datos.donacion
                Tarjeta(padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(d.codigo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                            modifier = Modifier.weight(1f))
                        Insignia("Recibido", TipoInsignia.Verde)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(Formato.fechaHoraLarga(d.fecha, d.hora), fontSize = 14.sp, color = Sentir.Gris)
                    Separador()
                    if (esAdmin) EtiquetaValor("Donante", d.donante ?: "—")
                    else EtiquetaValor("Centro de acopio", e.datos.centro)
                    Spacer(Modifier.height(12.dp))
                    EtiquetaValor("Recibido por", d.recibidoPor ?: "—")
                }

                TituloSeccion("Recursos ingresados", if (d.items.size == 1) "1 tipo" else "${d.items.size} tipos")
                Tarjeta {
                    d.items.forEachIndexed { i, item ->
                        if (i > 0) Separador()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.MoveToInbox, null, tint = Sentir.AzulOscuro, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                                e.datos.categorias[item.idRecurso]?.let {
                                    Spacer(Modifier.height(2.dp))
                                    Text(it, fontSize = 13.sp, color = Sentir.Gris)
                                }
                            }
                            Insignia(Formato.conSigno(item.cantidad, item.unidad), TipoInsignia.Verde)
                        }
                    }
                }

                if (!d.observaciones.isNullOrBlank()) {
                    Tarjeta {
                        Text("Observaciones", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                        Spacer(Modifier.height(8.dp))
                        Text(d.observaciones, fontSize = 14.sp, color = Sentir.Gris)
                    }
                }

                CajaAviso("Estos recursos ya se sumaron al inventario.", TipoCaja.Exito, Icons.Outlined.CheckCircle)
            }
        }
    }
}
