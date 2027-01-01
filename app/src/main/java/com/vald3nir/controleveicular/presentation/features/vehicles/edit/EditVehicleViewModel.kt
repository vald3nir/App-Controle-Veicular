package com.vald3nir.controleveicular.presentation.features.vehicles.edit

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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class EditVehicleViewModel @Inject constructor(
    private val useCase: VehicleUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val vehicleIdFlow = MutableStateFlow<String?>(null)

    val uiModel: StateFlow<VehicleDTO> = vehicleIdFlow.flatMapLatest { vehicleId ->
        if (vehicleId.isNullOrBlank()) {
            flowOf(VehicleDTO())
        } else {
            useCase.loadByIdFlow(vehicleId).map { vehicle -> vehicle ?: VehicleDTO() }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(VehicleDTO()) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VehicleDTO(),
        )

    fun updateVehicle(vehicle: VehicleDTO) {
        runTaskUiState {
            useCase.updateItem(vehicle)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
