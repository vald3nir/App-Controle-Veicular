package com.vald3nir.controleveicular.domain.dtos

import com.vald3nir.controleveicular.domain.enums.FeaturesEnum

internal data class ReportsTopicDTO(
    val feature: FeaturesEnum,
    val expenses: Double,
    val sales: Double = 0.0,
)