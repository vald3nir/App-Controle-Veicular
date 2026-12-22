package com.vald3nir.controleveicular.presentation.features.app

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal sealed class AppRoute {

    @Serializable
    @SerialName("select_vehicle")
    data object SelectVehicleAppRoute : AppRoute()

    @Serializable
    @SerialName("vehicle_details")
    data class VehicleDetailsAppRoute(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_accessories")
    data class ReportHomeAccessoriesAppRoute(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_accessories")
    data class ReportAddAccessoriesAppRoute(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_accessories")
    data class ReportEditAccessoriesAppRoute(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_fuel_supply")
    data class ReportHomeFuelSupplyAppRoute(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_fuel_supply")
    data class ReportAddFuelSupplyAppRoute(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_fuel_supply")
    data class ReportEditFuelSupplyAppRoute(val vehicleId: String, val itemId: String) : AppRoute()
}