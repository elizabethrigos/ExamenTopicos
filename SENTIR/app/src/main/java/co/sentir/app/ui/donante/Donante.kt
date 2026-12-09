package co.sentir.app.ui.donante

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.CardGiftcard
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.CentroDetalle
import co.sentir.app.data.model.CentroResumen
import co.sentir.app.data.model.DonacionCrear
import co.sentir.app.data.model.DonacionCreada
import co.sentir.app.data.model.DonacionResumen
import co.sentir.app.data.model.Faltante
import co.sentir.app.data.model.ItemCantidad
import co.sentir.app.data.model.Recurso
import co.sentir.app.data.model.Usuario
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_DONANTE
import co.sentir.app.ui.aEstado
import co.sentir.app.ui.admin.FilaAccion
import co.sentir.app.ui.admin.InsigniaEstadoCentro
import co.sentir.app.ui.admin.TarjetaDonacion
import co.sentir.app.ui.admin.TarjetaFaltante
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.BotonSecundario
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.CampoTexto
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.EtiquetaValor
import co.sentir.app.ui.components.IconoCaja
import co.sentir.app.ui.components.Insignia
import co.sentir.app.ui.components.NotaPie
import co.sentir.app.ui.components.Paginador
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.Selector
import co.sentir.app.ui.components.SelectorCantidad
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

private const val DEPARTAMENTO_INICIAL = "Norte de Santander"
private const val TAM_PAGINA = 3

/** Departamento elegido por el donante; se comparte entre Inicio y Donar mientras la app está abierta. */
object PreferenciaDepartamento {
    var departamento: String = DEPARTAMENTO_INICIAL
}

// ------------------------------------------------------------------
// Inicio del donante: centros del departamento
// ------------------------------------------------------------------

class CentrosViewModel(private val repo: SentirRepositorio) : ViewModel() {
    var departamento by mutableStateOf(PreferenciaDepartamento.departamento)
        private set
    var estado by mutableStateOf<Estado<List<CentroResumen>>>(Estado.Cargando)
        private set

    init { cargar() }

    fun elegir(d: String) {
        departamento = d
        PreferenciaDepartamento.departamento = d
        cargar()
    }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch { estado = repo.centros(departamento).aEstado() }
    }
}

@Composable
fun PantallaInicioDonante(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    abrirCentro: (Int) -> Unit
) {
    val repo = repositorio()
    val vm: CentrosViewModel = viewModel { CentrosViewModel(repo) }

    PantallaBase(
        encabezado = {
            Encabezado(ROL_DONANTE, "Hola, ${sesion.primerNombre}", "Tu comunidad, más cerca")
        },
        barraInferior = barra
    ) {
        CajaAviso(
            "Elige un centro de acopio de tu departamento para ver lo que necesita y donar.",
            TipoCaja.Info, Icons.Outlined.FavoriteBorder
        )
        Selector("Departamento", Formato.departamentos, vm.departamento, { it }, vm::elegir)

        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando("Buscando centros…")
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val lista = e.datos
                TituloSeccion(
                    "Centros de acopio",
                    if (lista.size == 1) "1 centro" else "${lista.size} centros"
                )
                if (lista.isEmpty()) Vacio("No hay centros activos en ${vm.departamento}.")
                else Tarjeta(padding = 14.dp) {
                    lista.forEachIndexed { i, c ->
                        if (i > 0) Separador()
                        FilaAccion(Icons.Outlined.Apartment, c.nombre, "Ver necesidades y donar") { abrirCentro(c.idCentro) }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Detalle del centro para el donante
// ------------------------------------------------------------------

data class DatosCentro(val centro: CentroDetalle, val faltantes: List<Faltante>)

class CentroDonanteViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var estado by mutableStateOf<Estado<DatosCentro>>(Estado.Cargando)
        private set

    init { cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch {
            val f = async { repo.faltantes(idCentro) }
            estado = when (val c = repo.centro(idCentro)) {
                is Resultado.Error -> Estado.Error(c.mensaje)
                is Resultado.Exito -> Estado.Listo(
                    DatosCentro(c.datos, (f.await() as? Resultado.Exito)?.datos?.items ?: emptyList())
                )
            }
        }
    }
}

@Composable
fun PantallaCentroDonante(
    idCentro: Int,
    barra: @Composable () -> Unit,
    onAtras: () -> Unit,
    donar: (Int) -> Unit
) {
    val repo = repositorio()
    val vm: CentroDonanteViewModel = viewModel(key = "centro-$idCentro") { CentroDonanteViewModel(repo, idCentro) }
    val contexto = LocalContext.current
    val listo = (vm.estado as? Estado.Listo)?.datos

    PantallaBase(
        encabezado = {
            Encabezado(ROL_DONANTE, listo?.centro?.nombre ?: "Centro de acopio", listo?.centro?.municipio, onAtras)
        },
        barraInferior = barra,
        pie = {
            if (listo != null) {
                BotonPrincipal("Donar a este centro", { donar(idCentro) }, icono = Icons.Outlined.CardGiftcard)
                BotonSecundario("Cómo llegar", {
                    val c = listo.centro
                    val uri = Uri.parse("geo:${c.latitud},${c.longitud}?q=${c.latitud},${c.longitud}(${Uri.encode(c.nombre)})")
                    runCatching { contexto.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                }, icono = Icons.Outlined.Map)
            }
        }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val c = e.datos.centro
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Outlined.Apartment, tamano = 52.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.nombre, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                            Spacer(Modifier.height(2.dp))
                            Text("${Formato.barrio(c.direccion)} · ${c.municipio}", fontSize = 13.sp, color = Sentir.Gris)
                        }
                        InsigniaEstadoCentro(c.estado)
                    }
                }

                TituloSeccion("Lo que más necesita")
                if (e.datos.faltantes.isEmpty()) {
                    CajaAviso("Este centro tiene todos sus recursos sobre el mínimo. Igual puedes donar.", TipoCaja.Exito)
                } else {
                    e.datos.faltantes.forEach { f ->
                        TarjetaFaltante(f.nombre, f.unidad, f.disponible, f.minimo, f.faltante, f.prioridad)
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
                    Separador()
                    Row {
                        EtiquetaValor("Teléfono", c.telefono ?: "—", Modifier.weight(1f))
                        EtiquetaValor("Correo electrónico", c.correo ?: "—", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Donar
// ------------------------------------------------------------------

class DonarViewModel(private val repo: SentirRepositorio, idCentroInicial: Int?) : ViewModel() {
    var departamento by mutableStateOf(PreferenciaDepartamento.departamento)
        private set
    var centros by mutableStateOf<Estado<List<CentroResumen>>>(Estado.Cargando)
        private set
    var idCentro by mutableStateOf(idCentroInicial)
        private set
    var nombreCentro by mutableStateOf<String?>(null)
        private set
    var faltantes by mutableStateOf<List<Faltante>>(emptyList())
        private set

    var recursos by mutableStateOf<Estado<List<Recurso>>>(Estado.Cargando)
        private set
    var seleccion by mutableStateOf<List<Pair<Int, Int>>>(emptyList())
        private set
    var observaciones by mutableStateOf("")

    var enviando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var resultado by mutableStateOf<DonacionCreada?>(null)
        private set

    val centroFijo = idCentroInicial != null

    init {
        cargarRecursos()
        if (idCentroInicial == null) cargarCentros() else elegirCentro(idCentroInicial)
    }

    fun cargarRecursos() {
        recursos = Estado.Cargando
        viewModelScope.launch { recursos = repo.recursos().aEstado() }
    }

    fun elegirDepartamento(d: String) {
        departamento = d
        PreferenciaDepartamento.departamento = d
        idCentro = null; nombreCentro = null; faltantes = emptyList()
        cargarCentros()
    }

    fun cargarCentros() {
        centros = Estado.Cargando
        viewModelScope.launch { centros = repo.centros(departamento).aEstado() }
    }

    fun elegirCentro(id: Int) {
        idCentro = id
        faltantes = emptyList()
        viewModelScope.launch {
            nombreCentro = repo.nombreCentro(id)
            (repo.faltantes(id) as? Resultado.Exito)?.let { faltantes = it.datos.items }
        }
    }

    fun agregar(idRecurso: Int) {
        if (seleccion.none { it.first == idRecurso }) seleccion = seleccion + (idRecurso to 1)
    }

    fun cambiarCantidad(idRecurso: Int, cantidad: Int) {
        error = null
        seleccion = if (cantidad <= 0) seleccion.filterNot { it.first == idRecurso }
        else seleccion.map { if (it.first == idRecurso) idRecurso to cantidad else it }
    }

    fun confirmar() {
        val centro = idCentro ?: return
        enviando = true; error = null
        viewModelScope.launch {
            val peticion = DonacionCrear(
                idCentro = centro,
                items = seleccion.map { ItemCantidad(it.first, it.second) },
                observaciones = observaciones.trim().ifEmpty { null }
            )
            when (val r = repo.donar(peticion)) {
                is Resultado.Exito -> resultado = r.datos
                is Resultado.Error -> error = r.mensaje
            }
            enviando = false
        }
    }

    fun nuevaDonacion() {
        resultado = null
        seleccion = emptyList()
        observaciones = ""
    }
}

@Composable
fun PantallaDonar(
    idCentro: Int?,
    barra: @Composable () -> Unit,
    onAtras: (() -> Unit)?,
    verMisDonaciones: () -> Unit,
    irAInicio: () -> Unit
) {
    val repo = repositorio()
    val vm: DonarViewModel = viewModel(key = "donar-${idCentro ?: "libre"}") { DonarViewModel(repo, idCentro) }
    val hecho = vm.resultado

    if (hecho != null) {
        BackHandler { irAInicio() }
        PantallaBase(
            encabezado = { Encabezado(ROL_DONANTE, "Donación registrada", "${vm.nombreCentro ?: ""} · ${hecho.codigo}") },
            barraInferior = barra,
            pie = {
                BotonPrincipal("Ver mis donaciones", verMisDonaciones, icono = Icons.Outlined.MoveToInbox)
                BotonSecundario("Volver al inicio", irAInicio)
            }
        ) {
            ComprobanteDonacion(vm, hecho)
        }
        return
    }

    PantallaBase(
        encabezado = {
            Encabezado(ROL_DONANTE, "Donar", vm.nombreCentro ?: "Elige el centro y los recursos", onAtras)
        },
        barraInferior = barra,
        pie = {
            BotonPrincipal(
                "Confirmar donación", vm::confirmar, icono = Icons.Filled.Check,
                habilitado = vm.idCentro != null && vm.seleccion.isNotEmpty() && vm.seleccion.all { it.second > 0 },
                cargando = vm.enviando
            )
            NotaPie("Tu donación quedará registrada como recibida en el centro.")
        }
    ) {
        // Centro de acopio
        if (!vm.centroFijo) {
            Selector("Departamento", Formato.departamentos, vm.departamento, { it }, vm::elegirDepartamento)
            when (val e = vm.centros) {
                is Estado.Cargando -> Cargando("Buscando centros…")
                is Estado.Error -> ErrorCarga(e.mensaje, vm::cargarCentros)
                is Estado.Listo -> {
                    if (e.datos.isEmpty()) Vacio("No hay centros activos en ${vm.departamento}.")
                    else Selector(
                        "Centro de acopio *", e.datos, e.datos.firstOrNull { it.idCentro == vm.idCentro },
                        { it.nombre }, { vm.elegirCentro(it.idCentro) }, placeholder = "Selecciona un centro"
                    )
                }
            }
        }

        if (vm.faltantes.isNotEmpty()) {
            CajaAviso(
                "Este centro necesita: ${vm.faltantes.joinToString(", ") { it.nombre }}.",
                TipoCaja.Alerta
            )
        }

        // Recursos
        when (val e = vm.recursos) {
            is Estado.Cargando -> Cargando("Cargando recursos…")
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargarRecursos)
            is Estado.Listo -> {
                val catalogo = e.datos.associateBy { it.idRecurso }
                val n = vm.seleccion.size
                TituloSeccion("Recursos a donar", if (n == 1) "1 seleccionado" else "$n seleccionados")
                if (n == 0) Vacio("Añade los recursos que vas a donar.")
                vm.seleccion.forEach { (id, cant) ->
                    val r = catalogo[id] ?: return@forEach
                    TarjetaRecursoDonacion(r, cant, vm.faltantes.firstOrNull { it.idRecurso == id }) {
                        vm.cambiarCantidad(id, it)
                    }
                }
                BotonAnadirDelCatalogo(
                    e.datos.filter { r -> vm.seleccion.none { it.first == r.idRecurso } },
                    vm.faltantes.map { it.idRecurso }.toSet(),
                    vm::agregar
                )
            }
        }

        CampoTexto(
            "Observaciones", vm.observaciones, { vm.observaciones = it.take(500) }, lineas = 3,
            placeholder = "Ej.: productos en buen estado, fecha de vencimiento…"
        )
        vm.error?.let { CajaAviso(it, TipoCaja.Error) }
    }
}

@Composable
private fun TarjetaRecursoDonacion(r: Recurso, cantidad: Int, faltante: Faltante?, onCambio: (Int) -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                Spacer(Modifier.height(2.dp))
                Text(r.categoria, fontSize = 13.sp, color = Sentir.Gris)
            }
            SelectorCantidad(cantidad, onCambio)
            Spacer(Modifier.width(8.dp))
            Text(r.unidad, fontSize = 14.sp, color = Sentir.AzulOscuro)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                faltante?.let { "El centro necesita ${Formato.cantidad(it.faltante, it.unidad)}" } ?: "",
                fontSize = 13.sp, color = Sentir.Ambar, modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.Close, "Quitar", tint = Sentir.Gris,
                modifier = Modifier.clip(CircleShape).clickable { onCambio(0) }.padding(4.dp).size(18.dp)
            )
        }
    }
}

@Composable
private fun BotonAnadirDelCatalogo(recursos: List<Recurso>, necesitados: Set<Int>, onElegir: (Int) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    // Primero los que el centro necesita.
    val ordenados = recursos.sortedWith(compareBy({ it.idRecurso !in necesitados }, { it.nombre }))
    Box {
        BotonSecundario("Añadir recurso", { abierto = true }, icono = Icons.Filled.Add)
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            if (ordenados.isEmpty()) {
                DropdownMenuItem(text = { Text("Ya añadiste todos los recursos") }, onClick = { abierto = false })
            }
            ordenados.forEach { r ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${r.nombre} · ${r.categoria}" + if (r.idRecurso in necesitados) "  (lo necesitan)" else ""
                        )
                    },
                    onClick = { abierto = false; onElegir(r.idRecurso) }
                )
            }
        }
    }
}

@Composable
private fun ComprobanteDonacion(vm: DonarViewModel, d: DonacionCreada) {
    val catalogo = (vm.recursos as? Estado.Listo)?.datos?.associateBy { it.idRecurso } ?: emptyMap()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(Sentir.VerdeSuave),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, null, tint = Sentir.Verde, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("¡Gracias por sumar!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
        Spacer(Modifier.height(6.dp))
        Text(
            "Tu donación a ${vm.nombreCentro ?: "el centro"} quedó registrada.",
            fontSize = 14.sp, color = Sentir.Gris, textAlign = TextAlign.Center
        )
    }
    Tarjeta(padding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(d.codigo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                modifier = Modifier.weight(1f))
            Insignia("Recibido", TipoInsignia.Verde)
        }
        Spacer(Modifier.height(8.dp))
        Text(Formato.fechaHoraLarga(d.fecha, d.hora), fontSize = 14.sp, color = Sentir.Gris)
        Separador()
        EtiquetaValor("Recibido por", d.recibidoPor ?: "Administrador del centro")
    }
    TituloSeccion("Recursos donados")
    Tarjeta {
        vm.seleccion.forEachIndexed { i, (id, cant) ->
            val r = catalogo[id] ?: return@forEachIndexed
            if (i > 0) Separador()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                    modifier = Modifier.weight(1f))
                Insignia(Formato.conSigno(cant, r.unidad), TipoInsignia.Verde)
            }
        }
    }
    CajaAviso("Estos recursos ya se sumaron al inventario del centro.", TipoCaja.Exito)
}

// ------------------------------------------------------------------
// Mis donaciones
// ------------------------------------------------------------------

data class PaginaMisDonaciones(val total: Int, val items: List<Pair<DonacionResumen, String>>)

class MisDonacionesViewModel(private val repo: SentirRepositorio, private val idDonante: Int) : ViewModel() {
    var pagina by mutableStateOf(1)
        private set
    var estado by mutableStateOf<Estado<PaginaMisDonaciones>>(Estado.Cargando)
        private set

    init { cargar() }

    fun irAPagina(p: Int) { pagina = p; cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch {
            estado = when (val r = repo.donacionesDonante(idDonante, pagina, TAM_PAGINA)) {
                is Resultado.Error -> Estado.Error(r.mensaje)
                is Resultado.Exito -> Estado.Listo(
                    PaginaMisDonaciones(r.datos.total, r.datos.items.map { it to repo.nombreCentro(it.idCentro) })
                )
            }
        }
    }
}

@Composable
fun PantallaMisDonaciones(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    abrirDetalle: (Int) -> Unit,
    irADonar: () -> Unit
) {
    val repo = repositorio()
    val vm: MisDonacionesViewModel = viewModel { MisDonacionesViewModel(repo, sesion.idUsuario) }

    PantallaBase(
        encabezado = { Encabezado(ROL_DONANTE, "Mis donaciones", sesion.nombre) },
        barraInferior = barra
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val p = e.datos
                if (p.total == 0) {
                    CajaAviso("Aún no has registrado donaciones.", TipoCaja.Info, Icons.Outlined.FavoriteBorder)
                    BotonPrincipal("Hacer mi primera donación", irADonar, icono = Icons.Outlined.CardGiftcard)
                } else {
                    CajaAviso(
                        if (p.total == 1) "Has hecho 1 donación. Gracias por sumar."
                        else "Has hecho ${p.total} donaciones. Gracias por sumar.",
                        TipoCaja.Info, Icons.Outlined.FavoriteBorder
                    )
                    TituloSeccion("Donaciones recientes", "Orden: más recientes")
                    p.items.forEach { (d, centro) ->
                        TarjetaDonacion(
                            cabecera = "${d.codigo} · ${Formato.fechaHoraCorta(d.fecha, d.hora)}",
                            titulo = centro,
                            detalle = d.resumen,
                            onClick = { abrirDetalle(d.idDonacion) }
                        )
                    }
                    Paginador(
                        textoRango(vm.pagina, TAM_PAGINA, p.total, "donaciones"),
                        vm.pagina, totalPaginas(p.total, TAM_PAGINA),
                        { vm.irAPagina(vm.pagina - 1) }, { vm.irAPagina(vm.pagina + 1) }
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Perfil del donante
// ------------------------------------------------------------------

class PerfilDonanteViewModel(private val repo: SentirRepositorio) : ViewModel() {
    var estado by mutableStateOf<Estado<Usuario>>(Estado.Cargando)
        private set

    init { cargar() }

    fun cargar() {
        estado = Estado.Cargando
        viewModelScope.launch { estado = repo.usuarioActual().aEstado() }
    }
}

@Composable
fun PantallaPerfilDonante(
    barra: @Composable () -> Unit,
    cerrarSesion: () -> Unit
) {
    val repo = repositorio()
    val vm: PerfilDonanteViewModel = viewModel { PerfilDonanteViewModel(repo) }

    PantallaBase(
        encabezado = { Encabezado(ROL_DONANTE, "Mi perfil", "Datos de tu cuenta") },
        barraInferior = barra,
        pie = { BotonSecundario("Cerrar sesión", cerrarSesion, icono = Icons.AutoMirrored.Outlined.Logout) }
    ) {
        when (val e = vm.estado) {
            is Estado.Cargando -> Cargando()
            is Estado.Error -> ErrorCarga(e.mensaje, vm::cargar)
            is Estado.Listo -> {
                val u = e.datos
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCaja(Icons.Outlined.Person, tamano = 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                            Spacer(Modifier.height(4.dp))
                            Text(u.correo, fontSize = 14.sp, color = Sentir.Gris)
                        }
                        Insignia("Donante", TipoInsignia.Azul)
                    }
                }
                Tarjeta {
                    EtiquetaValor("Nombre o razón social", u.nombre)
                    Separador()
                    EtiquetaValor("Correo electrónico", u.correo)
                    u.creadoEn?.let {
                        Separador()
                        EtiquetaValor("Donante desde", Formato.fechaCorta(it) + " " + it.take(4))
                    }
                }
                CajaAviso("Gracias por apoyar a los centros de acopio de tu comunidad.", TipoCaja.Info, Icons.Outlined.FavoriteBorder)
            }
        }
    }
}
