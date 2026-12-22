package com.vald3nir.controleveicular.presentation.features.vehicles.details

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class VehicleDetailsUiModel(
    val vehicle: VehicleDTO? = null
)

internal class VehicleDetailsProvider : PreviewParameterProvider<VehicleDetailsUiModel> {
    override val values: Sequence<VehicleDetailsUiModel> = sequenceOf(
        VehicleDetailsUiModel(
            vehicle = VehicleDTO(uuid = generateUUID(), plate = "HTF001", type = VehicleTypeEnum.CAR.value, description = "Fiat Uno 2015")
        )
    )
}