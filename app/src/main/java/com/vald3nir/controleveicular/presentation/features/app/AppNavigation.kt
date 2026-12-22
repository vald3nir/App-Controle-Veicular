package com.vald3nir.controleveicular.presentation.features.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.presentation.features.reports.accessories.create.CreateAccessoriesScreen
import com.vald3nir.controleveicular.presentation.features.reports.accessories.edit.EditAccessoriesScreen
import com.vald3nir.controleveicular.presentation.features.reports.accessories.home.HomeAccessoriesScreen
import com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.create.CreateFuelSupplyScreen
import com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.edit.EditFuelSupplyScreen
import com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.home.HomeFuelSupplyScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.details.VehicleDetailsScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.selection.SelectVehicleScreen


@Composable
private fun NavBackStackEntry.getVehicleId(): String = arguments?.getString("vehicleId").orEmpty()

@Composable
private fun NavBackStackEntry.getItemId(): String = arguments?.getString("itemId").orEmpty()

private fun NavHostController.navigateToFeature(vehicleId: String, feature: FeaturesEnum) {
    when (feature) {
        FeaturesEnum.ACCESSORIES -> navigate(AppRoute.ReportHomeAccessoriesAppRoute(vehicleId))
        FeaturesEnum.FUEL_SUPPLY -> navigate(AppRoute.ReportHomeFuelSupplyAppRoute(vehicleId))
        else -> Unit
    }
}

@Composable
internal fun AppNavigation(modifier: Modifier = Modifier, navController: NavHostController) {
    NavHost(navController = navController, startDestination = AppRoute.SelectVehicleAppRoute, modifier = modifier) {
        composable<AppRoute.SelectVehicleAppRoute> {
            SelectVehicleScreen(
                onRedirectToDetails = { vehicleId ->
                    navController.navigate(AppRoute.VehicleDetailsAppRoute(vehicleId))
                },
            )
        }

        composable<AppRoute.VehicleDetailsAppRoute> {
            val vehicleId = it.getVehicleId()
            VehicleDetailsScreen(
                vehicleId = vehicleId,
                onRedirectToInputReports = { enum ->
                    navController.navigateToFeature(vehicleId, enum)
                },
            )
        }

        composable<AppRoute.ReportHomeAccessoriesAppRoute> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeAccessoriesScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddAccessoriesAppRoute(vehicleId = vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditAccessoriesAppRoute(itemId = itemId, vehicleId = vehicleId))
                },
            )
        }

        composable<AppRoute.ReportAddAccessoriesAppRoute> {
            val vehicleId = it.getVehicleId()
            CreateAccessoriesScreen(vehicleId = vehicleId)
        }

        composable<AppRoute.ReportEditAccessoriesAppRoute> {
            val vehicleId = it.getVehicleId()
            val itemId = it.getItemId()
            EditAccessoriesScreen(itemId = itemId, vehicleId = vehicleId)
        }

        composable<AppRoute.ReportHomeFuelSupplyAppRoute> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeFuelSupplyScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddFuelSupplyAppRoute(vehicleId = vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditFuelSupplyAppRoute(itemId = itemId, vehicleId = vehicleId))
                },
            )
        }

        composable<AppRoute.ReportAddFuelSupplyAppRoute> {
            val vehicleId = it.getVehicleId()
            CreateFuelSupplyScreen(vehicleId = vehicleId)
        }

        composable<AppRoute.ReportEditFuelSupplyAppRoute> {
            val vehicleId = it.getVehicleId()
            val itemId = it.getItemId()
            EditFuelSupplyScreen(itemId = itemId, vehicleId = vehicleId)
        }
    }
}


// to delete

internal object AppRoutes {
    const val VEHICLE_ID = "veiculoId"
    const val ARG_CATEGORIA = "categoria"

    fun lancamentos(vehicleId: String, categoria: CategoriaLancamento) = "lancamentos/$vehicleId/${categoria.name}"
    fun relatorio(vehicleId: String) = "relatorio/$vehicleId"
}