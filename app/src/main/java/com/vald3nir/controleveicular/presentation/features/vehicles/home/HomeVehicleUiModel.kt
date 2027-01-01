package com.vald3nir.controleveicular.presentation.features.vehicles.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.core.utils.extensions.orFalse
import com.vald3nir.toolkit.core.utils.security.generateUUID
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog

internal data class HomeVehicleUiModel(
    val user: AuthenticatedUserDTO? = null,
    val items: List<VehicleDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)

internal class HomeVehicleProvider : PreviewParameterProvider<HomeVehicleUiModel> {
    override val values: Sequence<HomeVehicleUiModel> = sequenceOf(
        HomeVehicleUiModel(
            user = AuthenticatedUserDTO(name = "John Doe", email = "john.doe@example.com"),
            items = listOf(
                VehicleDTO(uuid = generateUUID(), plate = "HTF001", type = VehicleTypeEnum.CAR.value, description = "Fiat Uno 2015", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF002", type = VehicleTypeEnum.MOTORCYCLE.value, description = "Motocicleta Honda 2016", markedAsSold = true),
                VehicleDTO(uuid = generateUUID(), plate = "HTF003", type = VehicleTypeEnum.TRUCK.value, description = "Caminhão Ford Vermelho 2010", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF004", type = VehicleTypeEnum.BUS.value, description = "Ônibus Scania Azul 2012", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF005", type = VehicleTypeEnum.VAN.value, description = "Van Toyota 2018", markedAsSold = true),
                VehicleDTO(uuid = generateUUID(), plate = "HTF006", type = VehicleTypeEnum.PICKUP.value, description = "Pickup Chevrolet 2015", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF007", type = VehicleTypeEnum.SUV.value, description = "SUV Honda 2016", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF008", type = VehicleTypeEnum.TRACTOR.value, description = "Trator John Deere 2010", markedAsSold = true),
                VehicleDTO(uuid = generateUUID(), plate = "HTF009", type = VehicleTypeEnum.BICYCLE.value, description = "Bicicleta Preta 2018", markedAsSold = false),
                VehicleDTO(uuid = generateUUID(), plate = "HTF010", type = VehicleTypeEnum.OTHER.value, description = "Outro", markedAsSold = true)
            ).sorteItems()
        )
    )
}

internal fun VehicleDTO.icon() = if (markedAsSold.orFalse()) ToolkitIconCatalog.CarTag else ToolkitIconCatalog.DirectionsCar
internal fun VehicleDTO.iconColor() = if (markedAsSold.orFalse()) Color(0xFFFF0000) else Color(0xFF4CAF50)
internal fun List<VehicleDTO>?.sorteItems(): List<VehicleDTO> = this?.sortedWith(compareBy({ it.markedAsSold.orFalse() }, { it.createdAt })) ?: emptyList()