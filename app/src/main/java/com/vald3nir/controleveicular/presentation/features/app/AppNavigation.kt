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
import com.vald3nir.controleveicular.presentation.features.reports.insurance.create.CreateInsuranceScreen
import com.vald3nir.controleveicular.presentation.features.reports.insurance.edit.EditInsuranceScreen
import com.vald3nir.controleveicular.presentation.features.reports.insurance.home.HomeInsuranceScreen
import com.vald3nir.controleveicular.presentation.features.reports.maintenance.create.CreateMaintenanceScreen
import com.vald3nir.controleveicular.presentation.features.reports.maintenance.edit.EditMaintenanceScreen
import com.vald3nir.controleveicular.presentation.features.reports.maintenance.home.HomeMaintenanceScreen
import com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.create.CreatePurchaseAndSalesScreen
import com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.edit.EditPurchaseAndSalesScreen
import com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.home.HomePurchaseAndSalesScreen
import com.vald3nir.controleveicular.presentation.features.reports.export.ReportExportScreen
import com.vald3nir.controleveicular.presentation.features.reports.summary.ReportsSummaryScreen
import com.vald3nir.controleveicular.presentation.features.reports.taxes.create.CreateTaxesScreen
import com.vald3nir.controleveicular.presentation.features.reports.taxes.edit.EditTaxesScreen
import com.vald3nir.controleveicular.presentation.features.reports.taxes.home.HomeTaxesScreen
import com.vald3nir.controleveicular.presentation.features.reports.trafficviolation.create.CreateTrafficViolationScreen
import com.vald3nir.controleveicular.presentation.features.reports.trafficviolation.edit.EditTrafficViolationScreen
import com.vald3nir.controleveicular.presentation.features.reports.trafficviolation.home.HomeTrafficViolationScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.create.CreateVehicleScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.edit.EditVehicleScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.home.HomeVehicleScreen
import com.vald3nir.controleveicular.presentation.features.vehicles.services.VehicleServicesScreen


@Composable
private fun NavBackStackEntry.getVehicleId(): String = arguments?.getString("vehicleId").orEmpty()

@Composable
private fun NavBackStackEntry.getItemId(): String = arguments?.getString("itemId").orEmpty()

private fun NavHostController.navigateToFeature(vehicleId: String, feature: FeaturesEnum) {
    when (feature) {
        FeaturesEnum.REPORT -> navigate(AppRoute.Report(vehicleId))
        FeaturesEnum.ACCESSORIES -> navigate(AppRoute.ReportHomeAccessories(vehicleId))
        FeaturesEnum.FUEL_SUPPLY -> navigate(AppRoute.ReportHomeFuelSupply(vehicleId))
        FeaturesEnum.MAINTENANCE, FeaturesEnum.PREVENTIVE_MAINTENANCE -> navigate(AppRoute.ReportHomeMaintenance(vehicleId))
        FeaturesEnum.PURCHASE_AND_SALE -> navigate(AppRoute.ReportHomePurchaseAndSales(vehicleId))
        FeaturesEnum.TAXES -> navigate(AppRoute.ReportHomeTaxes(vehicleId))
        FeaturesEnum.INSURANCE -> navigate(AppRoute.ReportHomeInsurance(vehicleId))
        FeaturesEnum.TRAFFIC_VIOLATIONS -> navigate(AppRoute.ReportHomeTrafficViolation(vehicleId))
    }
}

@Composable
internal fun AppNavigation(modifier: Modifier = Modifier, navController: NavHostController) {
    NavHost(navController = navController, startDestination = AppRoute.HomeVehicle, modifier = modifier) {
        composable<AppRoute.HomeVehicle> {
            HomeVehicleScreen(
                onRedirectToServices = { vehicleId ->
                    navController.navigate(AppRoute.VehicleServices(vehicleId))
                },
                onRedirectToEdit = { vehicleId ->
                    navController.navigate(AppRoute.EditVehicle(vehicleId))
                },
                onRedirectToCreate = {
                    navController.navigate(AppRoute.CreateVehicle)
                },
            )
        }

        composable<AppRoute.CreateVehicle> {
            CreateVehicleScreen()
        }

        composable<AppRoute.EditVehicle> {
            EditVehicleScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.VehicleServices> {
            val vehicleId = it.getVehicleId()
            VehicleServicesScreen(
                vehicleId = vehicleId,
                onRedirectToInputReports = { enum ->
                    navController.navigateToFeature(vehicleId, enum)
                },
            )
        }

        composable<AppRoute.Report> {
            val vehicleId = it.getVehicleId()
            ReportsSummaryScreen(
                vehicleId = vehicleId,
                onExportPdf = { navController.navigate(AppRoute.ReportExportPdf(vehicleId)) },
            )
        }

        composable<AppRoute.ReportExportPdf> {
            ReportExportScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportHomeAccessories> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeAccessoriesScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddAccessories(vehicleId = vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditAccessories(itemId = itemId, vehicleId = vehicleId))
                },
            )
        }

        composable<AppRoute.ReportAddAccessories> {
            val vehicleId = it.getVehicleId()
            CreateAccessoriesScreen(vehicleId = vehicleId)
        }

        composable<AppRoute.ReportEditAccessories> {
            val vehicleId = it.getVehicleId()
            val itemId = it.getItemId()
            EditAccessoriesScreen(itemId = itemId, vehicleId = vehicleId)
        }

        composable<AppRoute.ReportHomeFuelSupply> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeFuelSupplyScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddFuelSupply(vehicleId = vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditFuelSupply(itemId = itemId, vehicleId = vehicleId))
                },
            )
        }

        composable<AppRoute.ReportAddFuelSupply> {
            val vehicleId = it.getVehicleId()
            CreateFuelSupplyScreen(vehicleId = vehicleId)
        }

        composable<AppRoute.ReportEditFuelSupply> {
            val vehicleId = it.getVehicleId()
            val itemId = it.getItemId()
            EditFuelSupplyScreen(itemId = itemId, vehicleId = vehicleId)
        }

        composable<AppRoute.ReportHomeMaintenance> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeMaintenanceScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddMaintenance(vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditMaintenance(vehicleId, itemId))
                },
            )
        }

        composable<AppRoute.ReportAddMaintenance> {
            CreateMaintenanceScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportEditMaintenance> {
            EditMaintenanceScreen(itemId = it.getItemId(), vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportHomePurchaseAndSales> { entry ->
            val vehicleId = entry.getVehicleId()
            HomePurchaseAndSalesScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddPurchaseAndSales(vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditPurchaseAndSales(vehicleId, itemId))
                },
            )
        }

        composable<AppRoute.ReportAddPurchaseAndSales> {
            CreatePurchaseAndSalesScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportEditPurchaseAndSales> {
            EditPurchaseAndSalesScreen(itemId = it.getItemId(), vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportHomeTaxes> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeTaxesScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddTaxes(vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditTaxes(vehicleId, itemId))
                },
            )
        }

        composable<AppRoute.ReportAddTaxes> {
            CreateTaxesScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportEditTaxes> {
            EditTaxesScreen(itemId = it.getItemId(), vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportHomeInsurance> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeInsuranceScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddInsurance(vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditInsurance(vehicleId, itemId))
                },
            )
        }

        composable<AppRoute.ReportAddInsurance> {
            CreateInsuranceScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportEditInsurance> {
            EditInsuranceScreen(itemId = it.getItemId(), vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportHomeTrafficViolation> { entry ->
            val vehicleId = entry.getVehicleId()
            HomeTrafficViolationScreen(
                vehicleId = vehicleId,
                onRedirectToCreate = {
                    navController.navigate(AppRoute.ReportAddTrafficViolation(vehicleId))
                },
                onRedirectToEdit = { itemId ->
                    navController.navigate(AppRoute.ReportEditTrafficViolation(vehicleId, itemId))
                },
            )
        }

        composable<AppRoute.ReportAddTrafficViolation> {
            CreateTrafficViolationScreen(vehicleId = it.getVehicleId())
        }

        composable<AppRoute.ReportEditTrafficViolation> {
            EditTrafficViolationScreen(itemId = it.getItemId(), vehicleId = it.getVehicleId())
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