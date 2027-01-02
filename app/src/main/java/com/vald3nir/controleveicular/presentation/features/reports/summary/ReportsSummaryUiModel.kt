package com.vald3nir.controleveicular.presentation.features.reports.summary

import com.vald3nir.controleveicular.domain.dtos.ReportsTopicDTO
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO

internal data class ReportsSummaryUiModel(
    val vehicle: VehicleDTO? = null,
    val topics: List<ReportsTopicDTO> = emptyList(),
    val totalExpenses: Double = 0.0,
    val totalSales: Double = 0.0,
    val isRefreshing: Boolean = false,
)