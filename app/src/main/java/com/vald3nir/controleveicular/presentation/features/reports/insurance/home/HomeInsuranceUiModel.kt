package com.vald3nir.controleveicular.presentation.features.reports.insurance.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class HomeInsuranceUiModel(
    val items: List<InsuranceDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)

internal class HomeInsuranceProvider : PreviewParameterProvider<HomeInsuranceUiModel> {
    override val values: Sequence<HomeInsuranceUiModel> = sequenceOf(
        HomeInsuranceUiModel(
            items = listOf(
                InsuranceDTO(
                    uuid = generateUUID(),
                    date = "01/05/2026",
                    value = 1200.00,
                    description = "Seguro anual",
                    status = "Ativo",
                ),
                InsuranceDTO(
                    uuid = generateUUID(),
                    date = "01/05/2026",
                    value = 850.00,
                    description = "Proteção veicular",
                    status = "Ativo",
                ),
            )
        )
    )
}
