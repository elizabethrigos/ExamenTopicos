package co.sentir.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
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
import co.sentir.app.data.model.AjusteCrear
import co.sentir.app.data.model.AjusteRespuesta
import co.sentir.app.data.model.ItemInventario
import co.sentir.app.data.model.PaginaInventario
import co.sentir.app.data.model.RespuestaFaltantes
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.aEstado
import co.sentir.app.ui.components.BarraProgreso
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.BotonSecundario
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.CampoTexto
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.Ficha
import co.sentir.app.ui.components.Insignia
import co.sentir.app.ui.components.NotaPie
import co.sentir.app.ui.components.Paginador
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Selector
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.components.TipoInsignia
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.components.Vacio
import co.sentir.app.ui.components.textoRango
import co.sentir.app.ui.components.totalPaginas
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.textoGuardado
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAM_INVENTARIO = 4
private const val TAM_FALTANTES = 3

// ------------------------------------------------------------------
// Inventario
// ------------------------------------------------------------------

class InventarioViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var categorias by mutableStateOf(listOf("Alimentos", "Higiene", "Abrigo"))
        private set
    var categoria by mutableStateOf<String?>(null)
        private set
    var busqueda by mutableStateOf("")
        private set
    var pagina by mutableStateOf(1)
        private set
    var estado by mutableStateOf<Estado<PaginaInventario>>(Estado.Cargando)
        private set
    var actualizado by mutableStateOf(Formato.ahora())
        private set

    private var trabajoBusqueda: Job? = null

    init {
        viewModelScope.launch {
            (repo.recursos() as? Resultado.Exito)?.datos
                ?.map { it.categoria }?.distinct()?.sorted()
                ?.takeIf { it.isNotEmpty() }
                ?.let { categorias = it }
        }
        cargar()
    }

    fun elegirCategoria(c: String?) { categoria = c; pagina = 1; cargar() }
    fun irAPagina(p: Int) { pagina = p; cargar() }

    fun buscar(texto: String) {
        busqueda = texto
        trabajoBusqueda?.cancel()
        trabajoBusqueda = viewModelScope.launch {
            delay(400) // espera a que el usuario termine de escribir
            pagina = 1
            cargarAhora()
        }
    }

    fun cargar() {
        trabajoBusqueda?.cancel()
        trabajoBusqueda = viewModelScope.launch { cargarAhora() }
    }

    private suspend fun cargarAhora() {
        estado = Estado.Cargando
        estado = repo.inventario(idCentro, categoria, busqueda, pagina, TAM_INVENTARIO).aEstado()
        actualizado = Formato.ahora()
    }
}

@Composable
fun PantallaInventario(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    ajustar: (Int?) -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: InventarioViewModel = viewModel { InventarioViewModel(repo, idCentro) }
    LaunchedEffect(Unit) { if (vm.estado is Estado.Listo) vm.cargar() }

    PantallaBase(
        encabezado = { Encabezado(ROL_ADMIN, "Inventario", sesion.nombreCentro, onAtras) },
        barraInferior = barra,
        pie = { BotonPrincipal("Ajustar inventario", { ajustar(null) }, icono = Icons.Filled.Tune) }
    ) {
        CampoBusqueda(vm.busqueda, vm::buscar)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Ficha("Todos", vm.categoria == null) { vm.elegirCategoria(null) }
            vm.categorias.forEach { c -> Ficha(c, vm.categoria == c) { vm.elegirCategoria(c) } }
        }
        TituloSeccion("Existencias del centro", vm.actualizado)

        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val p = e.datos
                if (p.items.isEmpty()) Vacio("No se encontraron recursos.")
                p.items.forEach { item -> TarjetaInventario(item) { ajustar(item.idRecurso) } }
                Paginador(
                    textoRango(vm.pagina, TAM_INVENTARIO, p.total, "recursos"),
                    vm.pagina, totalPaginas(p.total, TAM_INVENTARIO),
                    { vm.irAPagina(vm.pagina - 1) }, { vm.irAPagina(vm.pagina + 1) }
                )
            }
        }
    }
}

@Composable
private fun CampoBusqueda(valor: String, onCambio: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Search, null, tint = Sentir.AzulOscuro)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = valor,
            onValueChange = onCambio,
            singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = Sentir.AzulOscuro),
            modifier = Modifier.weight(1f),
            decorationBox = { campo ->
                Box {
                    if (valor.isEmpty()) Text("Buscar recurso", fontSize = 16.sp, color = Sentir.Gris)
                    campo()
                }
            }
        )
    }
}

@Composable
private fun TarjetaInventario(item: ItemInventario, onAjustar: () -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(item.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                Spacer(Modifier.height(2.dp))
                Text(item.categoria, fontSize = 13.sp, color = Sentir.Gris)
            }
            if (item.estado == "bajo_minimo") Insignia("Bajo mínimo", TipoInsignia.Ambar)
            else Insignia("Disponible", TipoInsignia.Verde)
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Formato.cantidad(item.disponible, item.unidad), fontSize = 24.sp,
                fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            Spacer(Modifier.weight(1f))
            Text(
                item.minimo?.let { "Mínimo: ${Formato.cantidad(it, item.unidad)}" } ?: "Sin mínimo",
                fontSize = 14.sp, color = Sentir.Gris
            )
            Spacer(Modifier.width(16.dp))
            Icon(
                Icons.Filled.Tune, "Ajustar", tint = Sentir.AzulOscuro,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onAjustar).padding(4.dp)
            )
        }
    }
}

// ------------------------------------------------------------------
// Ajustar inventario
// ------------------------------------------------------------------

class AjusteViewModel(
    private val repo: SentirRepositorio,
    private val idCentro: Int,
    idRecursoInicial: Int?
) : ViewModel() {
    var items by mutableStateOf<Estado<List<ItemInventario>>>(Estado.Cargando)
        private set
    var seleccionado by mutableStateOf<ItemInventario?>(null)
        private set
    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var resultado by mutableStateOf<AjusteRespuesta?>(null)
        private set

    private var idInicial = idRecursoInicial

    init { cargar() }

    fun cargar() {
        items = Estado.Cargando
        viewModelScope.launch {
            when (val r = repo.inventario(idCentro, size = 500)) {
                is Resultado.Exito -> {
                    val lista = r.datos.items
                    items = Estado.Listo(lista)
                    seleccionado = lista.firstOrNull { it.idRecurso == (seleccionado?.idRecurso ?: idInicial) }
                        ?: lista.firstOrNull()
                }
                is Resultado.Error -> items = Estado.Error(r.mensaje)
            }
        }
    }

    fun elegir(item: ItemInventario) { seleccionado = item; idInicial = item.idRecurso; error = null }

    fun guardar(nueva: Int, minimo: Int, motivo: String) {
        val item = seleccionado ?: return
        guardando = true; error = null
        viewModelScope.launch {
            when (val r = repo.ajustar(idCentro, AjusteCrear(item.idRecurso, "conteo_fisico", nueva, minimo, motivo.trim()))) {
                is Resultado.Exito -> resultado = r.datos
                is Resultado.Error -> error = r.mensaje
            }
            guardando = false
        }
    }
}

@Composable
fun PantallaAjustarInventario(
    sesion: Sesion,
    idRecurso: Int?,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: AjusteViewModel = viewModel { AjusteViewModel(repo, idCentro, idRecurso) }
    val guardado = vm.resultado

    PantallaBase(
        encabezado = {
            Encabezado(
                ROL_ADMIN, "Ajustar inventario",
                "${sesion.nombreCentro ?: ""} · ${if (guardado != null) "Ajuste guardado" else "Ajuste sin guardar"}",
                onAtras
            )
        },
        barraInferior = barra
    ) {
        when (val e = vm.items) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val item = vm.seleccionado
                if (item == null) {
                    Vacio("Este centro aún no tiene recursos en su inventario.")
                } else if (guardado != null) {
                    AjusteGuardado(item, guardado, onAtras)
                } else {
                    // key: al cambiar de recurso el formulario se reinicia con sus valores.
                    key(item.idRecurso) { FormularioAjuste(e.datos, item, vm) }
                }
            }
        }
    }
}

@Composable
private fun FormularioAjuste(lista: List<ItemInventario>, item: ItemInventario, vm: AjusteViewModel) {
    var nueva by textoGuardado(item.disponible.toString())
    var minimo by textoGuardado(item.minimo?.toString() ?: "")
    var motivo by textoGuardado("")

    val nuevaNum = nueva.toIntOrNull()
    val minimoNum = minimo.toIntOrNull()
    val nuevaOk = nuevaNum != null && nuevaNum >= 0
    val minimoOk = minimoNum != null && minimoNum >= 0
    val motivoOk = motivo.trim().length >= 3
    val unidad = item.unidad

    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                modifier = Modifier.weight(1f))
            Insignia(item.categoria, TipoInsignia.Azul)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Existencias actuales: ${Formato.cantidad(item.disponible, unidad)}" +
                    (item.minimo?.let { " · Mínimo: ${Formato.cantidad(it, unidad)}" } ?: ""),
            fontSize = 13.sp, color = Sentir.Gris
        )
    }

    if (lista.size > 1) {
        Selector("Recurso *", lista, item, { "${it.nombre} · ${it.categoria}" }, vm::elegir)
    }
    Selector(
        "Tipo de ajuste *", listOf("conteo_fisico"), "conteo_fisico",
        { "Corregir por conteo físico" }, {}
    )

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CampoTexto(
            "Nueva existencia *", nueva, { nueva = it.filter(Char::isDigit) },
            modifier = Modifier.weight(1f), teclado = KeyboardType.Number,
            valido = nuevaOk && nueva != item.disponible.toString(),
            textoValido = "Unidad: ${Formato.nombreUnidad(unidad)}",
            ayuda = "Unidad: ${Formato.nombreUnidad(unidad)}",
            error = if (!nuevaOk) "Escribe una cantidad" else null
        )
        CampoTexto(
            "Mínimo del recurso *", minimo, { minimo = it.filter(Char::isDigit) },
            modifier = Modifier.weight(1f), teclado = KeyboardType.Number,
            ayuda = "Unidad: ${Formato.nombreUnidad(unidad)}",
            error = if (!minimoOk) "Escribe un mínimo" else null
        )
    }
    CampoTexto(
        "Motivo del ajuste *", motivo, { motivo = it.take(300) }, lineas = 2,
        placeholder = "Ej.: diferencia al verificar el peso en bodega"
    )

    if (nuevaNum != null) {
        val diferencia = nuevaNum - item.disponible
        Tarjeta {
            Text("Vista previa del ajuste", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Formato.cantidad(item.disponible, unidad), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.Gris)
                Spacer(Modifier.width(18.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Sentir.Gris, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(18.dp))
                Text(Formato.cantidad(nuevaNum, unidad), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
                Insignia(
                    Formato.conSigno(diferencia, unidad),
                    when {
                        diferencia < 0 -> TipoInsignia.Ambar
                        diferencia > 0 -> TipoInsignia.Verde
                        else -> TipoInsignia.Azul
                    }
                )
            }
        }
    }

    CajaAviso(
        "Borrador: el inventario sigue en ${Formato.cantidad(item.disponible, unidad)} hasta guardar.",
        TipoCaja.Info
    )
    vm.error?.let { CajaAviso(it, TipoCaja.Error) }

    BotonPrincipal(
        "Guardar ajuste",
        { vm.guardar(nuevaNum!!, minimoNum!!, motivo) },
        icono = Icons.Filled.Check,
        habilitado = nuevaOk && minimoOk && motivoOk,
        cargando = vm.guardando
    )
    NotaPie("El ajuste quedará registrado en movimientos.")
}

@Composable
private fun AjusteGuardado(item: ItemInventario, r: AjusteRespuesta, volver: () -> Unit) {
    CajaAviso("Ajuste guardado y registrado en movimientos.", TipoCaja.Exito)
    Tarjeta {
        Text(item.nombre, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Formato.cantidad(r.disponibleAnterior, item.unidad), fontSize = 20.sp, color = Sentir.Gris)
            Spacer(Modifier.width(14.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Sentir.Gris, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(14.dp))
            Text(Formato.cantidad(r.disponibleNuevo, item.unidad), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
            Insignia(Formato.conSigno(r.cantidad, item.unidad), if (r.cantidad < 0) TipoInsignia.Ambar else TipoInsignia.Verde)
        }
        r.minimo?.let {
            Spacer(Modifier.height(10.dp))
            Text("Mínimo: ${Formato.cantidad(it, item.unidad)}", fontSize = 14.sp, color = Sentir.Gris)
        }
    }
    BotonPrincipal("Volver al inventario", volver, icono = Icons.Outlined.Widgets)
}

// ------------------------------------------------------------------
// Recursos faltantes
// ------------------------------------------------------------------

class FaltantesViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var estado by mutableStateOf<Estado<RespuestaFaltantes>>(Estado.Cargando)
        private set
    var pagina by mutableStateOf(1)

    init { cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch { estado = repo.faltantes(idCentro).aEstado() }
    }
}

@Composable
fun PantallaFaltantes(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    irAInventario: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(onAtras, barra)
    val repo = repositorio()
    val vm: FaltantesViewModel = viewModel { FaltantesViewModel(repo, idCentro) }

    PantallaBase(
        encabezado = { Encabezado(ROL_ADMIN, "Recursos faltantes", sesion.nombreCentro, onAtras) },
        barraInferior = barra,
        pie = { BotonSecundario("Ver inventario", irAInventario, icono = Icons.Outlined.Widgets) }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val lista = e.datos.items
                if (lista.isEmpty()) {
                    CajaAviso("Todos los recursos están sobre el mínimo. ¡Buen trabajo!", TipoCaja.Exito)
                } else {
                    CajaAviso(
                        if (lista.size == 1) "1 recurso necesita reposición en tu centro."
                        else "${lista.size} recursos necesitan reposición en tu centro.",
                        TipoCaja.Alerta
                    )
                    TituloSeccion("Priorizar la reposición", Formato.ahora())
                    val paginas = totalPaginas(lista.size, TAM_FALTANTES)
                    val pag = vm.pagina.coerceIn(1, paginas)
                    lista.drop((pag - 1) * TAM_FALTANTES).take(TAM_FALTANTES).forEach { f ->
                        TarjetaFaltante(f.nombre, f.unidad, f.disponible, f.minimo, f.faltante, f.prioridad)
                    }
                    Paginador(
                        "${minOf(pag * TAM_FALTANTES, lista.size)} de ${lista.size} recursos",
                        pag, paginas, { vm.pagina = pag - 1 }, { vm.pagina = pag + 1 }
                    )
                    Text(
                        "Alta: menos del 50 % del mínimo. Media: entre el 50 % y el 99 %.",
                        fontSize = 12.sp, color = Sentir.Gris
                    )
                }
            }
        }
    }
}

/** Tarjeta de un recurso faltante con su barra de avance hacia el mínimo. */
@Composable
fun TarjetaFaltante(nombre: String, unidad: String, disponible: Int, minimo: Int, faltante: Int, prioridad: String) {
    val alta = prioridad == "alta"
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(nombre, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                modifier = Modifier.weight(1f))
            Insignia(
                if (alta) "Prioridad alta" else "Prioridad media",
                if (alta) TipoInsignia.Rojo else TipoInsignia.Ambar
            )
        }
        Spacer(Modifier.height(10.dp))
        Row {
            Text("${Formato.cantidad(disponible, unidad)} disponibles", fontSize = 15.sp,
                color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
            Text("Mínimo: ${Formato.cantidad(minimo, unidad)}", fontSize = 14.sp, color = Sentir.Gris)
        }
        Spacer(Modifier.height(10.dp))
        BarraProgreso(
            if (minimo > 0) disponible.toFloat() / minimo else 1f,
            if (alta) Sentir.Rojo else Sentir.Ambar
        )
        Spacer(Modifier.height(10.dp))
        Text("Faltan ${Formato.cantidad(faltante, unidad)} para alcanzar el mínimo.", fontSize = 13.sp, color = Sentir.Gris)
    }
}
