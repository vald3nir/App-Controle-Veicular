package com.vald3nir.controleveicular.presentation.features.reports.trafficviolation.create

import com.vald3nir.controleveicular.domain.dtos.TrafficViolationDTO
import com.vald3nir.controleveicular.repository.usecases.TrafficViolationUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateTrafficViolationViewModel @Inject constructor(
    private val useCase: TrafficViolationUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: TrafficViolationDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
