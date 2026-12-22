package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class SelectVehicleUiModel(
    val user: AuthenticatedUserDTO? = null,
    val items: List<VehicleDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)

internal class SelectVehicleProvider : PreviewParameterProvider<SelectVehicleUiModel> {
    override val values: Sequence<SelectVehicleUiModel> = sequenceOf(
        SelectVehicleUiModel(
            user = AuthenticatedUserDTO(name = "John Doe", email = "john.doe@example.com"),
            items = listOf(
                VehicleDTO(uuid = generateUUID(), plate = "HTF001", type = VehicleTypeEnum.CAR.value, description = "Fiat Uno 2015"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF002", type = VehicleTypeEnum.MOTORCYCLE.value, description = "Motocicleta Honda 2016"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF003", type = VehicleTypeEnum.TRUCK.value, description = "Caminhão Ford Vermelho 2010"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF004", type = VehicleTypeEnum.BUS.value, description = "Ônibus Scania Azul 2012"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF005", type = VehicleTypeEnum.VAN.value, description = "Van Toyota 2018"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF006", type = VehicleTypeEnum.PICKUP.value, description = "Pickup Chevrolet 2015"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF007", type = VehicleTypeEnum.SUV.value, description = "SUV Honda 2016"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF008", type = VehicleTypeEnum.TRACTOR.value, description = "Trator John Deere 2010"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF009", type = VehicleTypeEnum.BICYCLE.value, description = "Bicicleta Preta 2018"),
                VehicleDTO(uuid = generateUUID(), plate = "HTF010", type = VehicleTypeEnum.OTHER.value, description = "Outro")
            )
        )
    )
}