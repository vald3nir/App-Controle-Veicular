package com.vald3nir.controleveicular.presentation.features.reports.relatorio

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum

internal data class RelatorioUiModel(
    val vehicle: VehicleDTO? = null,
    val topics: List<RelatorioTopicUiModel> = emptyList(),
    val totalExpenses: Double = 0.0,
    val totalSales: Double = 0.0,
    val isRefreshing: Boolean = false,
)

internal data class RelatorioTopicUiModel(
    val feature: FeaturesEnum,
    val expenses: Double,
    val sales: Double = 0.0,
)
