package com.vald3nir.controleveicular.presentation.features.vehicles.services

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class VehicleServicesUiModel(
    val vehicle: VehicleDTO? = null
)

internal class VehicleServicesProvider : PreviewParameterProvider<VehicleServicesUiModel> {
    override val values: Sequence<VehicleServicesUiModel> = sequenceOf(
        VehicleServicesUiModel(
            vehicle = VehicleDTO(
                uuid = generateUUID(),
                plate = "HTF001", type = VehicleTypeEnum.CAR.value,
                description = "Fiat Uno 2015"
            )
        )
    )
}