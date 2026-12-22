package com.vald3nir.controleveicular.domain.dtos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VehicleDTO(
    @SerialName("uuid") val uuid: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("plate") val plate: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("owner") val owner: String? = null,
)