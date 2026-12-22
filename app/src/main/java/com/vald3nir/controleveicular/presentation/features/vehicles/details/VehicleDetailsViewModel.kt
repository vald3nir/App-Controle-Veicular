package com.vald3nir.controleveicular.presentation.features.vehicles.details

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.repository.usecases.VehicleUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class VehicleDetailsViewModel @Inject constructor(
    private val vehicleUseCase: VehicleUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)

    val uiModel: StateFlow<VehicleDetailsUiModel> = selectedVehicleIdFlow.flatMapLatest { vehicleId ->
        if (vehicleId.isNullOrBlank()) {
            flowOf(VehicleDetailsUiModel(vehicle = null))
        } else {
            vehicleUseCase.vehicleByIdFlow(vehicleId).map { vehicle ->
                VehicleDetailsUiModel(vehicle = vehicle)
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VehicleDetailsUiModel()
        )

    fun updateVehicle(vehicle: VehicleDTO) {
        runTaskUiState {
            vehicleUseCase.updateVehicle(vehicle)
        }
    }
}
