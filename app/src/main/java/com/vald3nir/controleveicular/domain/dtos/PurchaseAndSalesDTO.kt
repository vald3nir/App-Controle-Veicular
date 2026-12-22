package com.vald3nir.controleveicular.domain.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PurchaseAndSalesDTO(
    @SerialName("uuid") val uuid: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("value") val value: Double? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("vehicle_id") val vehicleId: String? = null
)