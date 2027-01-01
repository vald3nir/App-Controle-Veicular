package com.vald3nir.controleveicular.presentation.features.reports.trafficviolation.home

import com.vald3nir.controleveicular.domain.dtos.TrafficViolationDTO

internal data class HomeTrafficViolationUiModel(
    val items: List<TrafficViolationDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)
