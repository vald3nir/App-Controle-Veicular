package com.vald3nir.controleveicular.presentation.features.app

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal sealed class AppRoute {

    @Serializable
    @SerialName("home_vehicle")
    data object HomeVehicle : AppRoute()

    @Serializable
    @SerialName("create_vehicle")
    data object CreateVehicle : AppRoute()

    @Serializable
    @SerialName("edit_vehicle")
    data class EditVehicle(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("vehicle_services")
    data class VehicleServices(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report")
    data class Report(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_export_pdf")
    data class ReportExportPdf(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_accessories")
    data class ReportHomeAccessories(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_accessories")
    data class ReportAddAccessories(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_accessories")
    data class ReportEditAccessories(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_fuel_supply")
    data class ReportHomeFuelSupply(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_fuel_supply")
    data class ReportAddFuelSupply(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_fuel_supply")
    data class ReportEditFuelSupply(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_maintenance")
    data class ReportHomeMaintenance(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_maintenance")
    data class ReportAddMaintenance(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_maintenance")
    data class ReportEditMaintenance(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_purchase_and_sales")
    data class ReportHomePurchaseAndSales(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_purchase_and_sales")
    data class ReportAddPurchaseAndSales(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_purchase_and_sales")
    data class ReportEditPurchaseAndSales(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_taxes")
    data class ReportHomeTaxes(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_taxes")
    data class ReportAddTaxes(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_taxes")
    data class ReportEditTaxes(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_insurance")
    data class ReportHomeInsurance(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_insurance")
    data class ReportAddInsurance(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_insurance")
    data class ReportEditInsurance(val vehicleId: String, val itemId: String) : AppRoute()

    @Serializable
    @SerialName("report_home_traffic_violation")
    data class ReportHomeTrafficViolation(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_add_traffic_violation")
    data class ReportAddTrafficViolation(val vehicleId: String) : AppRoute()

    @Serializable
    @SerialName("report_edit_traffic_violation")
    data class ReportEditTrafficViolation(val vehicleId: String, val itemId: String) : AppRoute()
}