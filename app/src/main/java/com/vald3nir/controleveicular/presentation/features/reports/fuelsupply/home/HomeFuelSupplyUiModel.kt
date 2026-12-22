package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.domain.enums.FuelSupplyTypeEnum
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class HomeFuelSupplyUiModel(
    val items: List<FuelSupplyDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)

internal class HomeFuelSupplyProvider : PreviewParameterProvider<HomeFuelSupplyUiModel> {
    override val values: Sequence<HomeFuelSupplyUiModel> = sequenceOf(
        HomeFuelSupplyUiModel(
            items = listOf(
                FuelSupplyDTO(
                    uuid = generateUUID(),
                    date = "01/05/2026",
                    value = 120.00,
                    liters = 10.0,
                    vehicleMileage = 15264.0,
                    type = FuelSupplyTypeEnum.GASOLINA.type
                ),
                FuelSupplyDTO(
                    uuid = generateUUID(),
                    date = "02/05/2026",
                    value = 500.00,
                    liters = 10.0,
                    vehicleMileage = 15264.0,
                    type = FuelSupplyTypeEnum.ELETRICO.type
                ),
            )
        )
    )
}