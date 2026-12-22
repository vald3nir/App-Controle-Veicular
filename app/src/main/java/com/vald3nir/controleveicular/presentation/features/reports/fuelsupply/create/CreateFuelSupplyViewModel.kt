package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.create

import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.repository.usecases.FuelSupplyUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateFuelSupplyViewModel @Inject constructor(
    private val useCase: FuelSupplyUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: FuelSupplyDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}