package com.marlo.micuentas.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.marlo.micuentas.ui.screen.AddDebtScreen
import com.marlo.micuentas.ui.screen.AddLoanPaymentScreen
import com.marlo.micuentas.ui.screen.AddLoanScreen
import com.marlo.micuentas.ui.screen.AddPaymentScreen
import com.marlo.micuentas.ui.screen.DebtDetailScreen
import com.marlo.micuentas.ui.screen.DebtListScreen
import com.marlo.micuentas.ui.screen.HistorialPrestamosScreen
import com.marlo.micuentas.ui.screen.HistorialScreen
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.ui.screen.HomeScreen
import com.marlo.micuentas.ui.screen.LoginScreen
import com.marlo.micuentas.ui.screen.LoanDetailScreen
import com.marlo.micuentas.ui.screen.LoanListScreen
import com.marlo.micuentas.ui.screen.SplashScreen

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"

    const val LISTA = "lista"
    const val HISTORIAL = "historial"
    const val NUEVA_DEUDA = "nueva_deuda"
    const val DETALLE = "detalle"
    const val EDITAR_DEUDA = "editar_deuda"
    const val NUEVO_ABONO = "nuevo_abono"

    const val DETALLE_CON_ID = "detalle/{debtId}"
    const val EDITAR_CON_ID = "editar_deuda/{debtId}"
    const val ABONO_CON_ID = "nuevo_abono/{debtId}"

    fun detalle(debtId: Long) = "detalle/$debtId"
    fun editar(debtId: Long) = "editar_deuda/$debtId"
    fun abono(debtId: Long) = "nuevo_abono/$debtId"

    const val LISTA_PRESTAMOS = "lista_prestamos"
    const val HISTORIAL_PRESTAMOS = "historial_prestamos"
    const val NUEVO_PRESTAMO = "nuevo_prestamo"
    const val DETALLE_PRESTAMO = "detalle_prestamo"
    const val EDITAR_PRESTAMO = "editar_prestamo"
    const val NUEVO_COBRO = "nuevo_cobro"

    const val DETALLE_PRESTAMO_CON_ID = "detalle_prestamo/{loanId}"
    const val EDITAR_PRESTAMO_CON_ID = "editar_prestamo/{loanId}"
    const val COBRO_CON_ID = "nuevo_cobro/{loanId}"

    fun detallePrestamo(loanId: Long) = "detalle_prestamo/$loanId"
    fun editarPrestamo(loanId: Long) = "editar_prestamo/$loanId"
    fun cobro(loanId: Long) = "nuevo_cobro/$loanId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val cloudSync = remember { (contexto.applicationContext as MiCuentasApp).repository.cloudSync }
    val usuario by cloudSync.currentUser.collectAsState()

    NavHost(navController = navController, startDestination = Rutas.SPLASH) {
        composable(Rutas.SPLASH) {
            SplashScreen(
                onTerminado = {
                    val destino = if (usuario != null) Rutas.HOME else Rutas.LOGIN
                    navController.navigate(destino) {
                        popUpTo(Rutas.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.LOGIN) {
            LoginScreen(
                onSesionIniciada = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.HOME) {
            HomeScreen(
                onVerMisDeudas = { navController.navigate(Rutas.LISTA) },
                onVerHistorial = { navController.navigate(Rutas.HISTORIAL) },
                onVerMisPrestamos = { navController.navigate(Rutas.LISTA_PRESTAMOS) },
                onVerHistorialPrestamos = { navController.navigate(Rutas.HISTORIAL_PRESTAMOS) },
                onSesionCerrada = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.HISTORIAL) {
            HistorialScreen(
                onVolver = { navController.popBackStack() },
                onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) }
            )
        }
        composable(Rutas.LISTA) {
            DebtListScreen(
                onVolver = { navController.popBackStack() },
                onNuevaDeuda = { navController.navigate(Rutas.NUEVA_DEUDA) },
                onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) }
            )
        }
        composable(Rutas.NUEVA_DEUDA) {
            AddDebtScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            Rutas.EDITAR_CON_ID,
            arguments = listOf(navArgument("debtId") { type = NavType.LongType })
        ) {
            AddDebtScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            Rutas.DETALLE_CON_ID,
            arguments = listOf(navArgument("debtId") { type = NavType.LongType })
        ) {
            DebtDetailScreen(
                onVolver = { navController.popBackStack() },
                onNuevoAbono = { id -> navController.navigate(Rutas.abono(id)) },
                onEditar = { id -> navController.navigate(Rutas.editar(id)) }
            )
        }
        composable(
            Rutas.ABONO_CON_ID,
            arguments = listOf(navArgument("debtId") { type = NavType.LongType })
        ) {
            AddPaymentScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.HISTORIAL_PRESTAMOS) {
            HistorialPrestamosScreen(
                onVolver = { navController.popBackStack() },
                onAbrirDetalle = { id -> navController.navigate(Rutas.detallePrestamo(id)) }
            )
        }
        composable(Rutas.LISTA_PRESTAMOS) {
            LoanListScreen(
                onVolver = { navController.popBackStack() },
                onNuevoPrestamo = { navController.navigate(Rutas.NUEVO_PRESTAMO) },
                onAbrirDetalle = { id -> navController.navigate(Rutas.detallePrestamo(id)) }
            )
        }
        composable(Rutas.NUEVO_PRESTAMO) {
            AddLoanScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            Rutas.EDITAR_PRESTAMO_CON_ID,
            arguments = listOf(navArgument("loanId") { type = NavType.LongType })
        ) {
            AddLoanScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            Rutas.DETALLE_PRESTAMO_CON_ID,
            arguments = listOf(navArgument("loanId") { type = NavType.LongType })
        ) {
            LoanDetailScreen(
                onVolver = { navController.popBackStack() },
                onNuevoCobro = { id -> navController.navigate(Rutas.cobro(id)) },
                onEditar = { id -> navController.navigate(Rutas.editarPrestamo(id)) }
            )
        }
        composable(
            Rutas.COBRO_CON_ID,
            arguments = listOf(navArgument("loanId") { type = NavType.LongType })
        ) {
            AddLoanPaymentScreen(
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
