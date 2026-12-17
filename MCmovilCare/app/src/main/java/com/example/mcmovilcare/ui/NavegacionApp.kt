package com.example.mcmovilcare.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mcmovilcare.repository.SesionManager
import com.example.mcmovilcare.viewmodel.AdminUsuariosViewModel
import com.example.mcmovilcare.viewmodel.AtencionesViewModel
import com.example.mcmovilcare.viewmodel.DetalleAtencionViewModel
import com.example.mcmovilcare.viewmodel.DetalleEquipoViewModel
import com.example.mcmovilcare.viewmodel.EquiposViewModel
import com.example.mcmovilcare.viewmodel.GestionEquiposViewModel
import com.example.mcmovilcare.viewmodel.SesionViewModel
import com.example.mcmovilcare.viewmodel.SolicitudViewModel

private object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val PERFIL = "perfil"
    const val INICIO = "inicio"
    const val EQUIPOS = "equipos"
    const val GESTION_EQUIPOS = "gestionEquipos"
    const val GESTION_USUARIOS = "gestionUsuarios"
    const val ATENCIONES = "atenciones"
    const val DETALLE_EQUIPO = "detalle/{equipoId}"
    const val SOLICITUD = "solicitud/{equipoId}"
    const val DETALLE_ATENCION = "detalleAtencion/{atencionId}"
    const val ARG_EQUIPO_ID = "equipoId"
    const val ARG_ATENCION_ID = "atencionId"

    fun detalleEquipo(id: Int) = "detalle/$id"
    fun solicitud(id: Int) = "solicitud/$id"
    fun detalleAtencion(id: Int) = "detalleAtencion/$id"
}

@Composable
fun NavegacionApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val sesionViewModel: SesionViewModel = viewModel()
    val sesionState by sesionViewModel.uiState.collectAsStateWithLifecycle()
    val sesion = sesionState.sesion
    val sesionExpirada by SesionManager.sesionExpirada.collectAsStateWithLifecycle()

    LaunchedEffect(sesionExpirada) {
        if (sesionExpirada) {
            sesionViewModel.sesionExpirada()
            navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (sesion == null) Rutas.LOGIN else Rutas.INICIO,
        modifier = modifier
    ) {
        composable(Rutas.LOGIN) {
            LaunchedEffect(sesion) { if (sesion != null) navController.navigate(Rutas.INICIO) { popUpTo(Rutas.LOGIN) { inclusive = true } } }
            LoginScreen(
                cargando = sesionState.cargando,
                error = sesionState.error,
                onLogin = { e, p -> sesionViewModel.login(e, p) },
                onIrRegistro = { sesionViewModel.limpiarMensajes(); navController.navigate(Rutas.REGISTRO) },
                onIrRecuperar = { sesionViewModel.limpiarMensajes(); navController.navigate(Rutas.RECUPERAR) }
            )
        }
        composable(Rutas.REGISTRO) {
            LaunchedEffect(sesion) { if (sesion != null) navController.navigate(Rutas.INICIO) { popUpTo(Rutas.LOGIN) { inclusive = true } } }
            RegistroScreen(sesionState.cargando, sesionState.error, onRegistrar = { n, e, p -> sesionViewModel.registrar(n, e, p) }, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.RECUPERAR) {
            RecuperarPasswordScreen(sesionState.cargando, sesionState.error, sesionState.mensaje, sesionState.codigoDemo, onSolicitarCodigo = { sesionViewModel.recuperar(it) }, onRestablecer = { e, c, p -> sesionViewModel.restablecer(e, c, p) }, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PERFIL) {
            val actual = sesion ?: return@composable
            PerfilScreen(actual, sesionState.cargando, sesionState.error, sesionState.mensaje, onGuardar = { n, e -> sesionViewModel.actualizarPerfil(n, e) }, onCerrarSesion = { sesionViewModel.logout(); navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } } }, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.INICIO) {
            val actual = sesion
            if (actual == null) {
                LaunchedEffect(Unit) { navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } } }
            } else {
                InicioScreen(
                    nombreUsuario = actual.nombre,
                    rol = actual.rol,
                    onEquiposClick = { navController.navigate(Rutas.EQUIPOS) },
                    onAtencionesClick = { navController.navigate(Rutas.ATENCIONES) },
                    onGestionEquiposClick = { navController.navigate(Rutas.GESTION_EQUIPOS) },
                    onGestionUsuariosClick = { navController.navigate(Rutas.GESTION_USUARIOS) },
                    onPerfilClick = { sesionViewModel.limpiarMensajes(); navController.navigate(Rutas.PERFIL) },
                    onCerrarSesion = { sesionViewModel.logout(); navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } } }
                )
            }
        }

        composable(Rutas.EQUIPOS) {
            val viewModel: EquiposViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            Column {
                OutlinedButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(start = 16.dp, top = 8.dp)) { Text("Volver al inicio") }
                EquiposScreen(uiState = uiState, onEquipoClick = { navController.navigate(Rutas.detalleEquipo(it)) })
            }
        }

        composable(Rutas.GESTION_EQUIPOS) {
            val viewModel: GestionEquiposViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            GestionEquiposScreen(
                uiState = uiState,
                onGuardar = { id, nombre, marca, modelo, estado -> viewModel.guardar(id, nombre, marca, modelo, estado) },
                onEliminar = { viewModel.eliminar(it) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.GESTION_USUARIOS) {
            val viewModel: AdminUsuariosViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            AdminUsuariosScreen(
                uiState = uiState,
                onCambiarRol = { id, rol -> viewModel.cambiarRol(id, rol) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(route = Rutas.DETALLE_EQUIPO, arguments = listOf(navArgument(Rutas.ARG_EQUIPO_ID) { type = NavType.IntType })) { entry ->
            val equipoId = entry.arguments?.getInt(Rutas.ARG_EQUIPO_ID)
            if (equipoId != null) {
                val viewModel: DetalleEquipoViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(equipoId) { viewModel.cargarEquipo(equipoId) }
                DetalleEquipoScreen(uiState = uiState, onSolicitarAtencion = { navController.navigate(Rutas.solicitud(it)) }, onVolver = { navController.popBackStack() })
            }
        }

        composable(route = Rutas.SOLICITUD, arguments = listOf(navArgument(Rutas.ARG_EQUIPO_ID) { type = NavType.IntType })) { entry ->
            val equipoId = entry.arguments?.getInt(Rutas.ARG_EQUIPO_ID)
            if (equipoId != null) {
                val viewModel: SolicitudViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(equipoId) { viewModel.cargarEquipo(equipoId) }
                val rol = sesion?.rol ?: ""
                SolicitudScreen(
                    uiState = uiState,
                    puedeCrear = rol in listOf("CLIENTE", "ADMIN"),
                    puedeEditar = rol in listOf("TECNICO", "SUPERVISOR", "ADMIN"),
                    puedeEliminar = rol == "ADMIN",
                    onEvent = viewModel::onEvent,
                    onVolver = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.ATENCIONES) {
            val viewModel: AtencionesViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val rol = sesion?.rol ?: ""
            Column {
                OutlinedButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(start = 16.dp, top = 8.dp)) { Text("Volver al inicio") }
                AtencionesScreen(
                    uiState = uiState,
                    puedeGestionar = rol in listOf("TECNICO", "SUPERVISOR", "ADMIN"),
                    puedeEliminar = rol == "ADMIN",
                    onGuardar = { id, equipoId, diagnostico, cotizacion, estado -> viewModel.guardar(id, equipoId, diagnostico, cotizacion, estado) },
                    onEliminar = { viewModel.eliminar(it) },
                    onAtencionClick = { navController.navigate(Rutas.detalleAtencion(it)) }
                )
            }
        }

        composable(route = Rutas.DETALLE_ATENCION, arguments = listOf(navArgument(Rutas.ARG_ATENCION_ID) { type = NavType.IntType })) { entry ->
            val atencionId = entry.arguments?.getInt(Rutas.ARG_ATENCION_ID)
            if (atencionId != null) {
                val viewModel: DetalleAtencionViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(atencionId) { viewModel.cargarAtencion(atencionId) }
                Column {
                    OutlinedButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(start = 16.dp, top = 8.dp)) { Text("Volver a mis atenciones") }
                    DetalleAtencionScreen(uiState = uiState, onEvent = viewModel::onEvent)
                }
            }
        }
    }
}
