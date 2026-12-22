package com.vald3nir.controleveicular.presentation.features.reports.accessories.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class HomeAccessoriesUiModel(
    val items: List<AccessoriesDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)

internal class HomeAccessoriesProvider : PreviewParameterProvider<HomeAccessoriesUiModel> {
    override val values: Sequence<HomeAccessoriesUiModel> = sequenceOf(
        HomeAccessoriesUiModel(
            items = listOf(
                AccessoriesDTO(uuid = generateUUID(), date = "01/05/2026", value = 120.00, description = "Farol cromado"),
                AccessoriesDTO(uuid = generateUUID(), date = "02/05/2026", value = 500.00, description = "Kit de transmissão"),
            )
        )
    )
}