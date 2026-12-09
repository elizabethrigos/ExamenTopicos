package co.sentir.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.sentir.app.ui.theme.Sentir

// =====================================================================
// Estructura de pantalla
// =====================================================================

/**
 * Estructura común: encabezado azul, contenido desplazable sobre fondo celeste,
 * botones fijos opcionales y barra inferior.
 */
@Composable
fun PantallaBase(
    encabezado: @Composable () -> Unit,
    barraInferior: (@Composable () -> Unit)? = null,
    pie: (@Composable ColumnScope.() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Sentir.Fondo)
            .imePadding()
    ) {
        encabezado()
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = contenido
        )
        if (pie != null) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = pie
            )
        }
        if (barraInferior != null) barraInferior() else Spacer(Modifier.navigationBarsPadding())
    }
}

/** Encabezado azul con el logo, el rol y el título de la pantalla. */
@Composable
fun Encabezado(
    rol: String,
    titulo: String,
    subtitulo: String? = null,
    onAtras: (() -> Unit)? = null,
    accion: (@Composable () -> Unit)? = null
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Sentir.Azul)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("SENTIR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Text(rol.uppercase(), color = Sentir.TextoHeader, fontSize = 11.sp, letterSpacing = 0.3.sp)
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onAtras != null) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAtras)
                        .padding(4.dp)
                        .size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    titulo, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (subtitulo != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(subtitulo, color = Sentir.TextoHeader, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            accion?.invoke()
        }
    }
}

data class ItemBarra(val ruta: String, val etiqueta: String, val icono: ImageVector)

/** Barra de navegación inferior hecha con Row/Column. */
@Composable
fun BarraInferior(items: List<ItemBarra>, seleccionado: String?, onClick: (ItemBarra) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = Sentir.Borde)
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val activo = item.ruta == seleccionado
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (activo) Sentir.AzulSuave else Color.Transparent)
                        .clickable { onClick(item) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(item.icono, null, tint = Sentir.AzulOscuro, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.etiqueta, fontSize = 11.sp, maxLines = 1,
                        color = if (activo) Sentir.AzulOscuro else Sentir.Gris,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// =====================================================================
// Bloques básicos
// =====================================================================

private val formaTarjeta = RoundedCornerShape(18.dp)

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .shadow(1.dp, formaTarjeta)
            .clip(formaTarjeta)
            .background(Sentir.Tarjeta)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = contenido
    )
}

@Composable
fun TituloSeccion(texto: String, derecha: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, style = TextStyleSeccion, modifier = Modifier.weight(1f))
        if (derecha != null) Text(derecha, fontSize = 12.sp, color = Sentir.Gris)
    }
}

private val TextStyleSeccion = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)

@Composable
fun Separador() = HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Sentir.Borde)

/** Etiqueta gris y valor en negrita (Dirección, Municipio, etc.). */
@Composable
fun EtiquetaValor(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(etiqueta, fontSize = 12.sp, color = Sentir.Gris)
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro)
    }
}

@Composable
fun IconoCaja(icono: ImageVector, tamano: Dp = 44.dp, tinte: Color = Sentir.AzulOscuro) {
    Box(
        Modifier
            .size(tamano)
            .clip(RoundedCornerShape(12.dp))
            .background(Sentir.AzulSuave),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, null, tint = tinte, modifier = Modifier.size(tamano * 0.5f))
    }
}

enum class TipoInsignia(val fondo: Color, val texto: Color) {
    Verde(Sentir.VerdeSuave, Sentir.Verde),
    Ambar(Sentir.AmbarSuave, Sentir.Ambar),
    Rojo(Sentir.RojoSuave, Sentir.Rojo),
    Azul(Sentir.AzulSuave, Sentir.AzulOscuro)
}

/** Insignias "Activo", "Recibido", "Bajo mínimo", "Prioridad alta"... */
@Composable
fun Insignia(texto: String, tipo: TipoInsignia = TipoInsignia.Verde) {
    Text(
        texto,
        color = tipo.texto,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tipo.fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Fichas de filtro: "Todos", "Alimentos", "Octubre 2026"... */
@Composable
fun Ficha(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    Text(
        texto,
        color = if (seleccionada) Color.White else Sentir.AzulOscuro,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (seleccionada) Sentir.Azul else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

enum class TipoCaja(val fondo: Color, val texto: Color, val icono: ImageVector) {
    Info(Sentir.AzulSuave, Sentir.AzulOscuro, Icons.Outlined.Info),
    Exito(Sentir.VerdeSuave, Sentir.Verde, Icons.Outlined.CheckCircle),
    Alerta(Sentir.AmbarSuave, Color(0xFF6E4A06), Icons.Outlined.Warning),
    Error(Sentir.RojoSuave, Sentir.Rojo, Icons.Outlined.ErrorOutline)
}

/** Caja de aviso con ícono: información, éxito, alerta o error. */
@Composable
fun CajaAviso(texto: String, tipo: TipoCaja = TipoCaja.Info, icono: ImageVector = tipo.icono) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tipo.fondo)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, null, tint = tipo.texto, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(texto, color = tipo.texto, fontSize = 13.sp)
    }
}

/** Barra de progreso hecha con dos Box. */
@Composable
fun BarraProgreso(fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(Sentir.AzulSuave)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraccion.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

// =====================================================================
// Botones
// =====================================================================

private val formaBoton = RoundedCornerShape(14.dp)

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    icono: ImageVector? = null,
    habilitado: Boolean = true,
    cargando: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        shape = formaBoton,
        colors = ButtonDefaults.buttonColors(
            containerColor = Sentir.Azul,
            contentColor = Color.White,
            disabledContainerColor = Sentir.Azul.copy(alpha = 0.45f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            if (icono != null) {
                Icon(icono, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, icono: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick,
        shape = formaBoton,
        border = BorderStroke(1.dp, Sentir.Borde),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Sentir.AzulOscuro),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        if (icono != null) {
            Icon(icono, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Texto pequeño centrado bajo los botones ("Aún no se descontarán existencias."). */
@Composable
fun NotaPie(texto: String) {
    Text(
        texto, fontSize = 12.sp, color = Sentir.Gris, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

// =====================================================================
// Formularios
// =====================================================================

@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    valido: Boolean = false,
    textoValido: String? = null,
    error: String? = null,
    ayuda: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    lineas: Int = 1,
    esClave: Boolean = false
) {
    Column(modifier) {
        if (etiqueta.isNotEmpty()) {
            Text(etiqueta, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(8.dp))
        }
        val borde = when {
            error != null -> Sentir.Rojo
            valido -> Sentir.Verde
            else -> Sentir.Borde
        }
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Sentir.Gris) },
            singleLine = lineas == 1,
            minLines = lineas,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else teclado),
            visualTransformation = if (esClave) androidx.compose.ui.text.input.PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None,
            trailingIcon = if (valido && error == null) {
                { Icon(Icons.Filled.CheckCircle, null, tint = Sentir.Verde, modifier = Modifier.size(20.dp)) }
            } else null,
            textStyle = TextStyle(fontSize = 16.sp, color = Sentir.AzulOscuro),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = if (borde == Sentir.Borde) Sentir.Azul else borde,
                unfocusedBorderColor = borde,
                cursorColor = Sentir.Azul
            )
        )
        val (nota, color) = when {
            error != null -> error to Sentir.Rojo
            valido && textoValido != null -> textoValido to Sentir.Verde
            ayuda != null -> ayuda to Sentir.Gris
            else -> null to Sentir.Gris
        }
        if (nota != null) {
            Spacer(Modifier.height(6.dp))
            Text(nota, fontSize = 12.sp, color = color)
        }
    }
}

/** Lista desplegable sencilla: una fila con flecha y un DropdownMenu. */
@Composable
fun <T> Selector(
    etiqueta: String,
    opciones: List<T>,
    seleccion: T?,
    texto: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Selecciona una opción"
) {
    var abierto by remember { mutableStateOf(false) }
    Column(modifier) {
        if (etiqueta.isNotEmpty()) {
            Text(etiqueta, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sentir.AzulOscuro)
            Spacer(Modifier.height(8.dp))
        }
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Sentir.Borde, RoundedCornerShape(12.dp))
                    .clickable { abierto = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    seleccion?.let(texto) ?: placeholder,
                    fontSize = 16.sp,
                    color = if (seleccion != null) Sentir.AzulOscuro else Sentir.Gris,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.KeyboardArrowDown, null, tint = Sentir.AzulOscuro)
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { op ->
                    DropdownMenuItem(
                        text = { Text(texto(op)) },
                        onClick = { abierto = false; onSeleccion(op) }
                    )
                }
            }
        }
    }
}

/** Selector de cantidad: − [valor] + (el número también se puede escribir). */
@Composable
fun SelectorCantidad(valor: Int, onCambio: (Int) -> Unit, maximo: Int? = null) {
    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Sentir.AzulSuave)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Remove, "Menos", tint = Sentir.AzulOscuro,
            modifier = Modifier.clip(CircleShape).clickable { onCambio((valor - 1).coerceAtLeast(0)) }.padding(6.dp)
        )
        BasicTextField(
            value = valor.toString(),
            onValueChange = { t -> onCambio(t.filter(Char::isDigit).take(6).toIntOrNull() ?: 0) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = if (maximo != null && valor > maximo) Sentir.Rojo else Sentir.AzulOscuro,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.widthIn(min = 36.dp, max = 64.dp)
        )
        Icon(
            Icons.Filled.Add, "Más", tint = Sentir.AzulOscuro,
            modifier = Modifier.clip(CircleShape).clickable { onCambio(valor + 1) }.padding(6.dp)
        )
    }
}

/** "1–3 de 18 recepciones        ‹  1 / 6  ›" */
@Composable
fun Paginador(texto: String, pagina: Int, totalPaginas: Int, onAnterior: () -> Unit, onSiguiente: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, fontSize = 13.sp, color = Sentir.Gris, modifier = Modifier.weight(1f))
        val puedeAtras = pagina > 1
        val puedeAdelante = pagina < totalPaginas
        Icon(
            Icons.Filled.ChevronLeft, "Anterior",
            tint = if (puedeAtras) Sentir.AzulOscuro else Sentir.Gris.copy(alpha = 0.4f),
            modifier = Modifier.clip(CircleShape).clickable(enabled = puedeAtras, onClick = onAnterior).padding(4.dp)
        )
        Text(
            "$pagina / ${totalPaginas.coerceAtLeast(1)}", fontWeight = FontWeight.SemiBold,
            color = Sentir.AzulOscuro, modifier = Modifier.padding(horizontal = 8.dp)
        )
        Icon(
            Icons.Filled.ChevronRight, "Siguiente",
            tint = if (puedeAdelante) Sentir.AzulOscuro else Sentir.Gris.copy(alpha = 0.4f),
            modifier = Modifier.clip(CircleShape).clickable(enabled = puedeAdelante, onClick = onSiguiente).padding(4.dp)
        )
    }
}

/** Texto "1–3 de 18 recepciones" a partir de la página actual. */
fun textoRango(pagina: Int, tamano: Int, total: Int, nombre: String): String {
    if (total == 0) return "0 $nombre"
    val desde = (pagina - 1) * tamano + 1
    val hasta = minOf(pagina * tamano, total)
    return "$desde–$hasta de $total $nombre"
}

fun totalPaginas(total: Int, tamano: Int) = ((total + tamano - 1) / tamano).coerceAtLeast(1)

// =====================================================================
// Estados de carga y error
// =====================================================================

@Composable
fun Cargando(texto: String = "Cargando…") {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Sentir.Azul)
        Spacer(Modifier.height(14.dp))
        Text(texto, color = Sentir.AzulOscuro)
        Spacer(Modifier.height(6.dp))
        Text(
            "La primera conexión puede tardar hasta un minuto.",
            fontSize = 12.sp, color = Sentir.Gris, textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorCarga(mensaje: String, onReintentar: () -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, null, tint = Sentir.Rojo)
            Spacer(Modifier.width(10.dp))
            Text("No se pudo cargar", fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
        }
        Spacer(Modifier.height(8.dp))
        Text(mensaje, fontSize = 14.sp, color = Sentir.Gris)
        Spacer(Modifier.height(14.dp))
        BotonPrincipal("Reintentar", onReintentar)
    }
}

@Composable
fun Vacio(texto: String) {
    Text(
        texto, color = Sentir.Gris, fontSize = 14.sp, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
    )
}
