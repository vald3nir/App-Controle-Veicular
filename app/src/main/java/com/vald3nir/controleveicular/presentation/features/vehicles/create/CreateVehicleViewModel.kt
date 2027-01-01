package com.vald3nir.controleveicular.presentation.features.vehicles.create

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.repository.usecases.VehicleUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateVehicleViewModel @Inject constructor(
    private val useCase: VehicleUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertVehicle(vehicle: VehicleDTO) {
        runTaskUiState {
            useCase.insertItem(vehicle)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
