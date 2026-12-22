package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.edit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.domain.enums.FuelSupplyTypeEnum
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class EditFuelSupplyUiModel(
    val item: FuelSupplyDTO = FuelSupplyDTO(),
)

internal class EditFuelSupplyProvider : PreviewParameterProvider<EditFuelSupplyUiModel> {
    override val values: Sequence<EditFuelSupplyUiModel> = sequenceOf(
        EditFuelSupplyUiModel(
            item = FuelSupplyDTO(
                uuid = generateUUID(),
                date = "01/05/2026",
                value = 120.00,
                liters = 10.0,
                vehicleMileage = 15264.0,
                type = FuelSupplyTypeEnum.GASOLINA.type
            )
        )
    )
}