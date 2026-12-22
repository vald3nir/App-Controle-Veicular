package com.vald3nir.controleveicular.domain.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FuelSupplyDTO(
    @SerialName("uuid") val uuid: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("vehicle_mileage") val vehicleMileage: Double? = null,
    @SerialName("value") val value: Double? = null,
    @SerialName("liters") val liters: Double? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("vehicle_id") val vehicleId: String? = null,
) {
    val isValid: Boolean
        get() {
            return date.isNullOrEmpty().not() && value != null && type != null
        }
}