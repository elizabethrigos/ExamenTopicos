package co.sentir.app.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.sentir.app.data.Resultado
import co.sentir.app.data.SentirRepositorio
import co.sentir.app.data.Sesion
import co.sentir.app.data.model.EntregaCreada
import co.sentir.app.data.model.EntregaCrear
import co.sentir.app.data.model.ItemCantidad
import co.sentir.app.data.model.ItemInventario
import co.sentir.app.ui.Estado
import co.sentir.app.ui.Formato
import co.sentir.app.ui.ROL_ADMIN
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.BotonSecundario
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.CampoTexto
import co.sentir.app.ui.components.Cargando
import co.sentir.app.ui.components.Encabezado
import co.sentir.app.ui.components.ErrorCarga
import co.sentir.app.ui.components.Insignia
import co.sentir.app.ui.components.NotaPie
import co.sentir.app.ui.components.PantallaBase
import co.sentir.app.ui.components.SelectorCantidad
import co.sentir.app.ui.components.Selector
import co.sentir.app.ui.components.Separador
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.components.TipoInsignia
import co.sentir.app.ui.components.TituloSeccion
import co.sentir.app.ui.components.Vacio
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.launch

class EntregaViewModel(private val repo: SentirRepositorio, private val idCentro: Int) : ViewModel() {
    var paso by mutableStateOf(1)
        private set

    // Paso 1: destinatario
    var tipo by mutableStateOf("organizacion_comunitaria")
    var destinatario by mutableStateOf("")
    var contacto by mutableStateOf("")
    var telefono by mutableStateOf("")
    var motivo by mutableStateOf("")
    var municipio by mutableStateOf<String?>(null)
        private set

    // Paso 2: recursos (idRecurso → cantidad, en el orden en que se añadieron)
    var inventario by mutableStateOf<Estado<List<ItemInventario>>>(Estado.Cargando)
        private set
    var seleccion by mutableStateOf<List<Pair<Int, Int>>>(emptyList())
        private set
    var enviando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Paso 3: comprobante
    var resultado by mutableStateOf<EntregaCreada?>(null)
        private set

    val destinatarioValido: Boolean
        get() = destinatario.trim().length >= 2 && motivo.trim().length >= 3

    init {
        cargarInventario()
        viewModelScope.launch {
            (repo.centro(idCentro) as? Resultado.Exito)?.let { municipio = it.datos.municipio }
        }
    }

    fun cargarInventario() {
        inventario = Estado.Cargando
        viewModelScope.launch {
            inventario = when (val r = repo.inventario(idCentro, size = 500)) {
                is Resultado.Exito -> Estado.Listo(r.datos.items)
                is Resultado.Error -> Estado.Error(r.mensaje)
            }
        }
    }

    fun irAPaso(n: Int) { error = null; paso = n }

    fun agregar(idRecurso: Int) {
        if (seleccion.none { it.first == idRecurso }) seleccion = seleccion + (idRecurso to 1)
    }

    fun cambiarCantidad(idRecurso: Int, cantidad: Int) {
        error = null
        seleccion = if (cantidad <= 0) seleccion.filterNot { it.first == idRecurso }
        else seleccion.map { if (it.first == idRecurso) idRecurso to cantidad else it }
    }

    fun confirmar() {
        enviando = true; error = null
        viewModelScope.launch {
            val peticion = EntregaCrear(
                tipoDestinatario = tipo,
                destinatario = destinatario.trim(),
                contacto = contacto.trim().ifEmpty { null },
                telefono = telefono.trim().ifEmpty { null },
                motivo = motivo.trim(),
                items = seleccion.map { ItemCantidad(it.first, it.second) }
            )
            when (val r = repo.registrarEntrega(peticion)) {
                is Resultado.Exito -> { resultado = r.datos; paso = 3 }
                is Resultado.Error -> error =
                    if (r.codigo == 409) "${r.mensaje}\nRevisa las cantidades: alguna supera el disponible."
                    else r.mensaje
            }
            enviando = false
        }
    }
}

@Composable
fun PantallaRegistrarEntrega(
    sesion: Sesion,
    barra: @Composable () -> Unit,
    salir: () -> Unit,
    verMovimientos: () -> Unit
) {
    val idCentro = sesion.idCentro ?: return SinCentro(salir, barra)
    val repo = repositorio()
    val vm: EntregaViewModel = viewModel { EntregaViewModel(repo, idCentro) }
    val centro = sesion.nombreCentro ?: ""

    val atras: () -> Unit = { if (vm.paso == 2) vm.irAPaso(1) else salir() }
    BackHandler(onBack = atras)

    when (vm.paso) {
        1 -> PantallaBase(
            encabezado = { Encabezado(ROL_ADMIN, "Registrar entrega", "$centro · Paso 1 de 2", atras) },
            barraInferior = barra,
            pie = {
                BotonPrincipal(
                    "Continuar a recursos", { vm.irAPaso(2) },
                    icono = Icons.AutoMirrored.Filled.ArrowForward, habilitado = vm.destinatarioValido
                )
                NotaPie("Aún no se descontarán existencias.")
            }
        ) {
            IndicadorPasos(1)
            PasoDestinatario(vm)
        }

        2 -> PantallaBase(
            encabezado = { Encabezado(ROL_ADMIN, "Registrar entrega", "$centro · Paso 2 de 2", atras) },
            barraInferior = barra,
            pie = {
                BotonPrincipal(
                    "Confirmar entrega", vm::confirmar, icono = Icons.Filled.Check,
                    habilitado = puedeConfirmar(vm), cargando = vm.enviando
                )
                NotaPie("Al confirmar se descontarán los recursos indicados.")
            }
        ) {
            IndicadorPasos(2)
            PasoRecursos(vm)
        }

        else -> {
            val r = vm.resultado ?: return
            PantallaBase(
                encabezado = { Encabezado(ROL_ADMIN, "Entrega registrada", "$centro · ${r.codigo}", salir) },
                barraInferior = barra,
                pie = {
                    BotonPrincipal("Ver movimientos", verMovimientos, icono = Icons.Outlined.History)
                    BotonSecundario("Volver al inicio", salir)
                }
            ) {
                Comprobante(vm, r)
            }
        }
    }
}

private fun puedeConfirmar(vm: EntregaViewModel): Boolean {
    val inv = (vm.inventario as? Estado.Listo)?.datos ?: return false
    if (vm.seleccion.isEmpty()) return false
    return vm.seleccion.all { (id, cant) ->
        val item = inv.firstOrNull { it.idRecurso == id }
        item != null && cant in 1..item.disponible
    }
}

/** "1 Destinatario ─────── 2 Recursos" */
@Composable
private fun IndicadorPasos(paso: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Destinatario", "Recursos").forEachIndexed { i, nombre ->
            val n = i + 1
            val activo = n <= paso
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (n < paso) {
                        Icon(Icons.Filled.Check, null, tint = Sentir.AzulOscuro, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro)
                    } else {
                        Text(
                            "$n  $nombre", fontSize = 14.sp,
                            fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (activo) Sentir.AzulOscuro else Sentir.Gris,
                            textAlign = if (i == 1) TextAlign.End else TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (activo) Sentir.Azul else Sentir.AzulSuave.copy(alpha = 0.9f))
                )
            }
        }
    }
}

@Composable
private fun PasoDestinatario(vm: EntregaViewModel) {
    Text("¿A quién vamos a apoyar?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
    Text("Completa el destinatario y el motivo. * Obligatorio", fontSize = 13.sp, color = Sentir.Gris)

    Selector(
        "Tipo de destinatario *",
        Formato.tiposDestinatario.map { it.first },
        vm.tipo,
        Formato::tipoDestinatario,
        { vm.tipo = it }
    )
    CampoTexto(
        "Nombre del destinatario *", vm.destinatario, { vm.destinatario = it.take(120) },
        valido = vm.destinatario.trim().length >= 2, placeholder = "Ej.: Hogar San José"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CampoTexto("Persona de contacto", vm.contacto, { vm.contacto = it.take(80) }, Modifier.weight(1f))
        CampoTexto(
            "Teléfono", vm.telefono, { vm.telefono = it.take(20) }, Modifier.weight(1f),
            teclado = KeyboardType.Phone
        )
    }
    CampoTexto(
        "Motivo de la entrega *", vm.motivo, { vm.motivo = it.take(300) }, lineas = 2,
        placeholder = "Ej.: apoyo alimentario para 6 familias"
    )
    CajaAviso(
        vm.municipio?.let { "Destino en $it. Los recursos salen de tu centro asignado." }
            ?: "Los recursos salen de tu centro asignado.",
        TipoCaja.Info, Icons.Outlined.LocationOn
    )
}

@Composable
private fun PasoRecursos(vm: EntregaViewModel) {
    when (val e = vm.inventario) {
        is Estado.Cargando -> Cargando("Cargando existencias…")
        is Estado.Error -> ErrorCarga(e.mensaje, vm::cargarInventario)
        is Estado.Listo -> {
            val inv = e.datos.associateBy { it.idRecurso }
            val n = vm.seleccion.size
            TituloSeccion("Recursos a entregar", if (n == 1) "1 seleccionado" else "$n seleccionados")

            if (n == 0) Vacio("Añade los recursos que vas a entregar.")
            vm.seleccion.forEach { (id, cant) ->
                val item = inv[id] ?: return@forEach
                TarjetaRecursoEntrega(item, cant) { vm.cambiarCantidad(id, it) }
            }

            BotonAnadirRecurso(
                disponibles = e.datos.filter { it.disponible > 0 && vm.seleccion.none { s -> s.first == it.idRecurso } },
                onElegir = vm::agregar
            )

            if (n > 0) {
                Tarjeta {
                    Text("Resumen de la entrega", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                    Spacer(Modifier.height(10.dp))
                    Text(vm.destinatario, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOf(vm.contacto.trim(), vm.motivo.trim()).filter { it.isNotEmpty() }.joinToString(" · "),
                        fontSize = 13.sp, color = Sentir.Gris, maxLines = 2
                    )
                    Separador()
                    vm.seleccion.forEach { (id, cant) ->
                        val item = inv[id] ?: return@forEach
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Text(item.nombre, fontSize = 15.sp, color = Sentir.AzulOscuro, modifier = Modifier.weight(1f))
                            Text(Formato.cantidad(cant, item.unidad), fontSize = 15.sp, color = Sentir.AzulOscuro)
                        }
                    }
                }

                val quedanBajo = vm.seleccion.mapNotNull { (id, cant) ->
                    val item = inv[id] ?: return@mapNotNull null
                    val min = item.minimo ?: return@mapNotNull null
                    if (item.disponible - cant < min) item.nombre else null
                }
                when {
                    quedanBajo.isEmpty() && n == 2 -> NotaOk("Ambos recursos quedarán por encima del mínimo.")
                    quedanBajo.isEmpty() && n == 1 -> NotaOk("El recurso quedará por encima del mínimo.")
                    quedanBajo.isEmpty() -> NotaOk("Todos los recursos quedarán por encima del mínimo.")
                    else -> CajaAviso(
                        "Quedarán bajo el mínimo: ${quedanBajo.joinToString(", ")}.", TipoCaja.Alerta
                    )
                }
            }
            vm.error?.let { CajaAviso(it, TipoCaja.Error) }
        }
    }
}

@Composable
private fun NotaOk(texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, null, tint = Sentir.Verde, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, fontSize = 13.sp, color = Sentir.Verde)
    }
}

@Composable
private fun TarjetaRecursoEntrega(item: ItemInventario, cantidad: Int, onCambio: (Int) -> Unit) {
    val quedan = item.disponible - cantidad
    val ok = cantidad in 1..item.disponible
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                Spacer(Modifier.height(2.dp))
                Text("Disponible: ${Formato.cantidad(item.disponible, item.unidad)}", fontSize = 13.sp, color = Sentir.Gris)
            }
            SelectorCantidad(cantidad, onCambio, maximo = item.disponible)
            Spacer(Modifier.width(8.dp))
            Text(item.unidad, fontSize = 14.sp, color = Sentir.AzulOscuro)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (ok) {
                NotaOk("Cantidad válida · Quedarán ${Formato.cantidad(quedan, item.unidad)}")
            } else {
                Text("Supera el disponible (${Formato.cantidad(item.disponible, item.unidad)})",
                    fontSize = 13.sp, color = Sentir.Rojo, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Filled.Close, "Quitar", tint = Sentir.Gris,
                modifier = Modifier.clip(CircleShape).clickable { onCambio(0) }.padding(4.dp).size(18.dp)
            )
        }
    }
}

/** Botón "Añadir otro recurso" con la lista de recursos con existencias. */
@Composable
fun BotonAnadirRecurso(disponibles: List<ItemInventario>, onElegir: (Int) -> Unit, texto: String = "Añadir otro recurso") {
    var abierto by remember { mutableStateOf(false) }
    Box {
        BotonSecundario(texto, { abierto = true }, icono = Icons.Filled.Add)
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            if (disponibles.isEmpty()) {
                DropdownMenuItem(text = { Text("No hay más recursos con existencias") }, onClick = { abierto = false })
            }
            disponibles.forEach { item ->
                DropdownMenuItem(
                    text = { Text("${item.nombre} · ${Formato.cantidad(item.disponible, item.unidad)}") },
                    onClick = { abierto = false; onElegir(item.idRecurso) }
                )
            }
        }
    }
}

@Composable
private fun Comprobante(vm: EntregaViewModel, r: EntregaCreada) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(Sentir.VerdeSuave),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, null, tint = Sentir.Verde, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("¡Gracias por acompañar!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
        Spacer(Modifier.height(6.dp))
        Text("La entrega a ${vm.destinatario.trim()} quedó registrada.", fontSize = 14.sp, color = Sentir.Gris,
            textAlign = TextAlign.Center)
    }

    Tarjeta(padding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.codigo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro,
                modifier = Modifier.weight(1f))
            Insignia(r.estado.replaceFirstChar { it.uppercase() }, TipoInsignia.Verde)
        }
        Spacer(Modifier.height(8.dp))
        Text(Formato.fechaHoraLarga(r.fecha, r.hora), fontSize = 14.sp, color = Sentir.Gris)
        Separador()
        Text(
            listOf(vm.destinatario.trim(), vm.contacto.trim()).filter { it.isNotEmpty() }.joinToString(" · "),
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro
        )
        Spacer(Modifier.height(6.dp))
        Text(vm.motivo.trim(), fontSize = 14.sp, color = Sentir.Gris)
        Spacer(Modifier.height(6.dp))
        Text("Registrada por ${r.registradoPor}", fontSize = 13.sp, color = Sentir.Gris)
    }

    TituloSeccion("Inventario actualizado", "Después de la entrega")
    Tarjeta {
        r.inventarioActualizado.forEachIndexed { i, it ->
            if (i > 0) Separador()
            Text(it.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${Formato.cantidad(it.antes, it.unidad)} antes", fontSize = 14.sp, color = Sentir.Gris,
                    modifier = Modifier.weight(1f))
                Text(Formato.conSigno(it.ahora - it.antes, it.unidad), fontSize = 14.sp, color = Sentir.Gris,
                    modifier = Modifier.weight(1f))
                Text("${Formato.cantidad(it.ahora, it.unidad)} ahora", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
            }
        }
    }
    NotaOk("Existencias descontadas y movimiento guardado.")
}
