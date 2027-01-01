package com.vald3nir.controleveicular.presentation.features.reports.maintenance.home

import com.vald3nir.controleveicular.domain.dtos.MaintenanceDTO

internal data class HomeMaintenanceUiModel(
    val items: List<MaintenanceDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)
