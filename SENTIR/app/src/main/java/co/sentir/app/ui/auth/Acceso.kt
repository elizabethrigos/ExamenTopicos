package co.sentir.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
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
import co.sentir.app.ui.Formato
import co.sentir.app.ui.components.BotonPrincipal
import co.sentir.app.ui.components.CajaAviso
import co.sentir.app.ui.components.CampoTexto
import co.sentir.app.ui.components.Tarjeta
import co.sentir.app.ui.components.TipoCaja
import co.sentir.app.ui.repositorio
import co.sentir.app.ui.textoGuardado
import co.sentir.app.ui.theme.Sentir
import kotlinx.coroutines.launch

class AccesoViewModel(private val repo: SentirRepositorio) : ViewModel() {
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun limpiarError() { error = null }

    fun entrar(correo: String, clave: String, alEntrar: (Sesion) -> Unit) {
        cargando = true; error = null
        viewModelScope.launch {
            when (val r = repo.login(correo, clave)) {
                is Resultado.Exito -> {
                    val s = r.datos
                    if (s.rol == "superadmin") {
                        repo.cerrarSesion()
                        error = "Esta app es para administradores de centro y donantes. " +
                                "La gestión de centros se hace desde el panel del superadministrador."
                    } else alEntrar(s)
                }
                is Resultado.Error -> error =
                    if (r.codigo == 401) "Correo o contraseña incorrectos." else r.mensaje
            }
            cargando = false
        }
    }

    fun registrar(nombre: String, correo: String, clave: String, alEntrar: (Sesion) -> Unit) {
        cargando = true; error = null
        viewModelScope.launch {
            when (val r = repo.registrarDonante(nombre, correo, clave)) {
                is Resultado.Exito -> alEntrar(r.datos)
                is Resultado.Error -> error =
                    if (r.codigo == 409) "Ya existe una cuenta con ese correo." else r.mensaje
            }
            cargando = false
        }
    }
}

/** Encabezado grande con el logo para las pantallas de acceso. */
@Composable
private fun EncabezadoAcceso(titulo: String, subtitulo: String, onAtras: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Sentir.Azul)
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 32.dp)
    ) {
        if (onAtras != null) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = Color.White,
                modifier = Modifier.clip(CircleShape).clickable(onClick = onAtras).padding(4.dp)
            )
            Spacer(Modifier.height(12.dp))
        } else Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(10.dp))
            Text("SENTIR", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text(titulo, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(subtitulo, color = Sentir.TextoHeader, fontSize = 14.sp)
    }
}

@Composable
fun PantallaLogin(
    sesionExpirada: Boolean,
    alEntrar: (Sesion) -> Unit,
    irARegistro: () -> Unit
) {
    val repo = repositorio()
    val vm: AccesoViewModel = viewModel(key = "login") { AccesoViewModel(repo) }
    var correo by textoGuardado("")
    var clave by textoGuardado("")
    val correoOk = Formato.correoValido(correo)

    Column(
        Modifier.fillMaxSize().background(Sentir.Fondo).imePadding()
    ) {
        EncabezadoAcceso("Bienvenido", "Centros de acopio · Tu comunidad, más cerca")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (sesionExpirada) CajaAviso("Tu sesión expiró. Inicia sesión de nuevo.", TipoCaja.Alerta)
            Tarjeta(padding = 20.dp) {
                Text("Inicia sesión", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Sentir.AzulOscuro)
                Spacer(Modifier.height(16.dp))
                CampoTexto(
                    "Correo electrónico", correo, { correo = it; vm.limpiarError() },
                    placeholder = "tu@correo.com", teclado = KeyboardType.Email,
                    valido = correoOk
                )
                Spacer(Modifier.height(14.dp))
                CampoTexto(
                    "Contraseña", clave, { clave = it; vm.limpiarError() },
                    placeholder = "••••••••", esClave = true
                )
            }
            vm.error?.let { CajaAviso(it, TipoCaja.Error) }
            BotonPrincipal(
                "Iniciar sesión", { vm.entrar(correo, clave, alEntrar) },
                icono = Icons.AutoMirrored.Filled.Login,
                habilitado = correoOk && clave.isNotEmpty(),
                cargando = vm.cargando
            )
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center) {
                Text("¿Quieres donar? ", color = Sentir.Gris, fontSize = 14.sp)
                Text(
                    "Crea tu cuenta", color = Sentir.Azul, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = irARegistro)
                )
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
fun PantallaRegistro(alEntrar: (Sesion) -> Unit, onAtras: () -> Unit) {
    val repo = repositorio()
    val vm: AccesoViewModel = viewModel(key = "registro") { AccesoViewModel(repo) }
    var nombre by textoGuardado("")
    var correo by textoGuardado("")
    var clave by textoGuardado("")
    var confirmar by textoGuardado("")

    val nombreOk = nombre.trim().length >= 2
    val correoOk = Formato.correoValido(correo)
    val claveOk = clave.length >= 8
    val confirmarOk = confirmar.isNotEmpty() && confirmar == clave

    Column(Modifier.fillMaxSize().background(Sentir.Fondo).imePadding()) {
        EncabezadoAcceso("Crea tu cuenta", "Regístrate como donante", onAtras)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("* Campo obligatorio", fontSize = 13.sp, color = Sentir.Gris)
            CampoTexto("Nombre o razón social *", nombre, { nombre = it }, valido = nombreOk,
                placeholder = "Persona u organización")
            CampoTexto("Correo electrónico *", correo, { correo = it }, teclado = KeyboardType.Email,
                valido = correoOk, textoValido = "Correo válido",
                error = if (correo.isNotEmpty() && !correoOk) "Escribe un correo válido" else null)
            CampoTexto("Contraseña *", clave, { clave = it }, esClave = true, valido = claveOk,
                ayuda = "Mínimo 8 caracteres")
            CampoTexto("Confirmar contraseña *", confirmar, { confirmar = it }, esClave = true,
                valido = confirmarOk,
                error = if (confirmar.isNotEmpty() && !confirmarOk) "Las contraseñas no coinciden" else null)
            vm.error?.let { CajaAviso(it, TipoCaja.Error) }
            BotonPrincipal(
                "Crear cuenta", { vm.registrar(nombre, correo, clave, alEntrar) },
                icono = Icons.Filled.Check,
                habilitado = nombreOk && correoOk && claveOk && confirmarOk,
                cargando = vm.cargando
            )
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

