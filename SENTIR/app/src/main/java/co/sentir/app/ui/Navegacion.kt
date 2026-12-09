package co.sentir.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.sentir.app.data.Sesion
import co.sentir.app.ui.admin.PantallaActividad
import co.sentir.app.ui.admin.PantallaAjustarInventario
import co.sentir.app.ui.admin.PantallaDetalleDonacion
import co.sentir.app.ui.admin.PantallaEditarPerfil
import co.sentir.app.ui.admin.PantallaFaltantes
import co.sentir.app.ui.admin.PantallaInicioAdmin
import co.sentir.app.ui.admin.PantallaInventario
import co.sentir.app.ui.admin.PantallaPerfilCentro
import co.sentir.app.ui.admin.PantallaRecursosRecibidos
import co.sentir.app.ui.admin.PantallaRegistrarEntrega
import co.sentir.app.ui.auth.PantallaLogin
import co.sentir.app.ui.auth.PantallaRegistro
import co.sentir.app.ui.components.BarraInferior
import co.sentir.app.ui.components.ItemBarra
import co.sentir.app.ui.donante.PantallaCentroDonante
import co.sentir.app.ui.donante.PantallaDonar
import co.sentir.app.ui.donante.PantallaInicioDonante
import co.sentir.app.ui.donante.PantallaMisDonaciones
import co.sentir.app.ui.donante.PantallaPerfilDonante

// =====================================================================
// Acceso (sin sesión)
// =====================================================================

@Composable
fun NavegacionAcceso(sesionExpirada: Boolean, alEntrar: (Sesion) -> Unit) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "login") {
        composable("login") {
            PantallaLogin(sesionExpirada, alEntrar) { nav.navigate("registro") }
        }
        composable("registro") {
            PantallaRegistro(alEntrar) { nav.popBackStack() }
        }
    }
}

// =====================================================================
// Administrador del centro
// =====================================================================

private object A {
    const val INICIO = "a/inicio"
    const val INVENTARIO = "a/inventario"
    const val RECIBIDOS = "a/recibidos"
    const val RECEPCION = "a/recepcion/{id}"
    const val AJUSTAR = "a/ajustar?recurso={recurso}"
    const val FALTANTES = "a/faltantes"
    const val ENTREGA = "a/entrega"
    const val ACTIVIDAD = "a/actividad"
    const val PERFIL = "a/perfil"
    const val EDITAR = "a/editar"
}

private val pestanasAdmin = listOf(
    ItemBarra(A.INICIO, "Inicio", Icons.Outlined.Home),
    ItemBarra(A.INVENTARIO, "Inventario", Icons.Outlined.Widgets),
    ItemBarra(A.ENTREGA, "Entregas", Icons.Outlined.LocalShipping),
    ItemBarra(A.ACTIVIDAD, "Actividad", Icons.Outlined.BarChart),
    ItemBarra(A.PERFIL, "Perfil", Icons.Outlined.Apartment)
)

/** Pestaña de la barra inferior que corresponde a cada pantalla del admin. */
private fun pestanaAdmin(ruta: String?): String? = when (ruta) {
    A.INICIO -> A.INICIO
    A.INVENTARIO, A.RECIBIDOS, A.RECEPCION, A.AJUSTAR, A.FALTANTES -> A.INVENTARIO
    A.ENTREGA -> A.ENTREGA
    A.ACTIVIDAD -> A.ACTIVIDAD
    A.PERFIL, A.EDITAR -> A.PERFIL
    else -> null
}

@Composable
fun NavegacionAdmin(sesion: Sesion, cerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val pestana = pestanaAdmin(entrada?.destination?.route)
    val barra: @Composable () -> Unit = {
        BarraInferior(pestanasAdmin, pestana) { irAPestana(nav, it.ruta, A.INICIO) }
    }
    val atras: () -> Unit = { if (!nav.popBackStack()) irAPestana(nav, A.INICIO, A.INICIO) }

    NavHost(nav, startDestination = A.INICIO) {
        composable(A.INICIO) {
            PantallaInicioAdmin(
                sesion, barra,
                irARecibidos = { nav.navigate(A.RECIBIDOS) },
                irAInventario = { nav.navigate(A.INVENTARIO) },
                irAFaltantes = { nav.navigate(A.FALTANTES) },
                irAActividad = { nav.navigate(A.ACTIVIDAD) },
                irAEntrega = { nav.navigate(A.ENTREGA) }
            )
        }
        composable(A.INVENTARIO) {
            PantallaInventario(sesion, barra, atras) { id -> nav.navigate("a/ajustar?recurso=${id ?: -1}") }
        }
        composable(A.RECIBIDOS) {
            PantallaRecursosRecibidos(sesion, barra, atras) { id -> nav.navigate("a/recepcion/$id") }
        }
        composable(A.RECEPCION, listOf(navArgument("id") { type = NavType.IntType })) { e ->
            PantallaDetalleDonacion(
                e.arguments?.getInt("id") ?: 0, esAdmin = true, barra = barra, onAtras = atras,
                irAInventario = { nav.navigate(A.INVENTARIO) }
            )
        }
        composable(
            A.AJUSTAR,
            listOf(navArgument("recurso") { type = NavType.IntType; defaultValue = -1 })
        ) { e ->
            val id = e.arguments?.getInt("recurso") ?: -1
            PantallaAjustarInventario(sesion, id.takeIf { it > 0 }, barra, atras)
        }
        composable(A.FALTANTES) {
            PantallaFaltantes(sesion, barra, atras) { nav.navigate(A.INVENTARIO) }
        }
        composable(A.ENTREGA) {
            PantallaRegistrarEntrega(
                sesion, barra,
                salir = { irAPestana(nav, A.INICIO, A.INICIO) },
                verMovimientos = {
                    nav.navigate(A.ACTIVIDAD) { popUpTo(A.INICIO) }
                }
            )
        }
        composable(A.ACTIVIDAD) {
            PantallaActividad(sesion, barra, atras)
        }
        composable(A.PERFIL) {
            PantallaPerfilCentro(sesion, barra, atras, { nav.navigate(A.EDITAR) }, cerrarSesion)
        }
        composable(A.EDITAR) {
            PantallaEditarPerfil(sesion, barra, atras)
        }
    }
}

// =====================================================================
// Donante
// =====================================================================

private object D {
    const val INICIO = "d/inicio"
    const val CENTRO = "d/centro/{id}"
    const val DONAR = "d/donar?centro={centro}"
    const val MIS = "d/mis"
    const val DONACION = "d/donacion/{id}"
    const val PERFIL = "d/perfil"
}

private val pestanasDonante = listOf(
    ItemBarra(D.INICIO, "Centros", Icons.Outlined.Home),
    ItemBarra(D.DONAR, "Donar", Icons.Outlined.CardGiftcard),
    ItemBarra(D.MIS, "Mis donaciones", Icons.Outlined.MoveToInbox),
    ItemBarra(D.PERFIL, "Perfil", Icons.Outlined.Person)
)

private fun pestanaDonante(ruta: String?): String? = when (ruta) {
    D.INICIO, D.CENTRO -> D.INICIO
    D.DONAR -> D.DONAR
    D.MIS, D.DONACION -> D.MIS
    D.PERFIL -> D.PERFIL
    else -> null
}

@Composable
fun NavegacionDonante(sesion: Sesion, cerrarSesion: () -> Unit) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val pestana = pestanaDonante(entrada?.destination?.route)
    val barra: @Composable () -> Unit = {
        BarraInferior(pestanasDonante, pestana) {
            irAPestana(nav, if (it.ruta == D.DONAR) "d/donar?centro=-1" else it.ruta, D.INICIO)
        }
    }
    val atras: () -> Unit = { if (!nav.popBackStack()) irAPestana(nav, D.INICIO, D.INICIO) }

    NavHost(nav, startDestination = D.INICIO) {
        composable(D.INICIO) {
            PantallaInicioDonante(sesion, barra) { id -> nav.navigate("d/centro/$id") }
        }
        composable(D.CENTRO, listOf(navArgument("id") { type = NavType.IntType })) { e ->
            PantallaCentroDonante(e.arguments?.getInt("id") ?: 0, barra, atras) { id ->
                nav.navigate("d/donar?centro=$id")
            }
        }
        composable(D.DONAR, listOf(navArgument("centro") { type = NavType.IntType; defaultValue = -1 })) { e ->
            val id = (e.arguments?.getInt("centro") ?: -1).takeIf { it > 0 }
            PantallaDonar(
                idCentro = id,
                barra = barra,
                onAtras = if (id != null) atras else null,
                verMisDonaciones = { nav.navigate(D.MIS) { popUpTo(D.INICIO) } },
                irAInicio = { irAPestana(nav, D.INICIO, D.INICIO) }
            )
        }
        composable(D.MIS) {
            PantallaMisDonaciones(
                sesion, barra,
                abrirDetalle = { id -> nav.navigate("d/donacion/$id") },
                irADonar = { irAPestana(nav, "d/donar?centro=-1", D.INICIO) }
            )
        }
        composable(D.DONACION, listOf(navArgument("id") { type = NavType.IntType })) { e ->
            PantallaDetalleDonacion(
                e.arguments?.getInt("id") ?: 0, esAdmin = false, barra = barra, onAtras = atras,
                irAInventario = {}
            )
        }
        composable(D.PERFIL) {
            PantallaPerfilDonante(barra, cerrarSesion)
        }
    }
}

/** Cambia de pestaña dejando solo el inicio debajo en la pila. */
private fun irAPestana(nav: NavHostController, ruta: String, inicio: String) {
    if (ruta == inicio) {
        nav.popBackStack(inicio, inclusive = false)
        return
    }
    nav.navigate(ruta) {
        popUpTo(inicio)
        launchSingleTop = true
    }
}
