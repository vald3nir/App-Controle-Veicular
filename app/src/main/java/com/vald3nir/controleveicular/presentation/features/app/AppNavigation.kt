package com.vald3nir.controleveicular.presentation.features.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.presentation.features.vehicles.selection.SelectVehicleScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.veiculo.VeiculoScreen

internal object AppRoutes {
    const val VEHICLE_ID = "veiculoId"
    const val ARG_CATEGORIA = "categoria"
    const val SELECT_VEHICLE = "SELECT_VEHICLE"
    const val VEHICLE_DETAILS = "vehicle/{$VEHICLE_ID}"
    const val LANCAMENTOS = "lancamentos/{$VEHICLE_ID}/{$ARG_CATEGORIA}"
    const val FORMULARIO = "formulario/{$VEHICLE_ID}/{$ARG_CATEGORIA}"
    const val RELATORIO = "relatorio/{$VEHICLE_ID}"

    fun redirectToVehicleDetails(vehicleId: String) = "vehicle/$vehicleId"
    fun lancamentos(vehicleId: String, categoria: CategoriaLancamento) = "lancamentos/$vehicleId/${categoria.name}"
    fun formulario(vehicleId: String, categoria: CategoriaLancamento) = "formulario/$vehicleId/${categoria.name}"
    fun relatorio(vehicleId: String) = "relatorio/$vehicleId"
}

private val argsVehicleId = navArgument(AppRoutes.VEHICLE_ID) { type = NavType.StringType }

private fun NavBackStackEntry.vehicleId(): String = arguments?.getString(AppRoutes.VEHICLE_ID) ?: ""

@Composable
internal fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.SELECT_VEHICLE,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable(AppRoutes.SELECT_VEHICLE) {
            SelectVehicleScreen(
                onRedirectToDetails = { vehicleId ->
                    navController.navigate(AppRoutes.redirectToVehicleDetails(vehicleId))
                },
            )
        }

        composable(AppRoutes.VEHICLE_DETAILS, arguments = listOf(argsVehicleId)) { entry ->
            val vehicleId = entry.vehicleId()
            VeiculoScreen(
                onVoltar = { navController.popBackStack() },
                onAbrirCategoria = { categoria ->
                    navController.navigate(AppRoutes.lancamentos(vehicleId, categoria))
                },
                onAbrirRelatorio = {
                    navController.navigate(AppRoutes.relatorio(vehicleId))
                },
            )
        }

//        composable(AppRoutes.LANCAMENTOS, arguments = listOf(argsVehicleId)) { entry ->
//            val vehicleId = entry.vehicleId()
//            val categoria = CategoriaLancamento.valueOf(
//                checkNotNull(entry.arguments?.getString(AppRoutes.ARG_CATEGORIA)),
//            )
//            LancamentosScreen(
//                onVoltar = { navController.popBackStack() },
//                onNovoLancamento = { navController.navigate(AppRoutes.formulario(vehicleId, categoria)) },
//            )
//        }
//
//        composable(AppRoutes.FORMULARIO, arguments = listOf(argsVehicleId)) {
//            FormularioScreen(onVoltar = { navController.popBackStack() })
//        }
//
//        composable(AppRoutes.RELATORIO, arguments = listOf(argsVehicleId)) {
//            RelatorioScreen(onVoltar = { navController.popBackStack() })
//        }
    }
}