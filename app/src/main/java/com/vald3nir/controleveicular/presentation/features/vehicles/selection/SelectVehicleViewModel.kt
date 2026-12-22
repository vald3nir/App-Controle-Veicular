package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.presentation.features.auth.startAuthActivity
import com.vald3nir.controleveicular.repository.usecases.AccessoriesUseCase
import com.vald3nir.controleveicular.repository.usecases.FuelSupplyUseCase
import com.vald3nir.controleveicular.repository.usecases.VehicleUseCase
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator.observeUserLogged
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SelectVehicleViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val vehicleUseCase: VehicleUseCase,
    private val accessoriesUseCase: AccessoriesUseCase,
    private val fuelSupplyUseCase: FuelSupplyUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<SelectVehicleUiModel> by lazy {
        combine(
            vehicleUseCase.vehiclesStateFlow(),
            observeUserLogged(),
            isRefreshing,
        ) { vehicles, user, refreshing ->
            SelectVehicleUiModel(
                user = user,
                items = vehicles.orEmpty(),
                isRefreshing = refreshing,
            )
        }.onStart { notifyState(BaseUiState.LoadingState) }
            .catch { emit(SelectVehicleUiModel()) }
            .onEach {
                if (it.items.isEmpty()) {
                    notifyState(BaseUiState.EmptyState)
                    return@onEach
                }
                notifyState(BaseUiState.ShowState())
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SelectVehicleUiModel()
            )
    }

    fun insertVehicle(vehicle: VehicleDTO) {
        runTaskUiState {
            vehicleUseCase.insertVehicle(vehicle)
        }
    }

    fun deleteVehicle(id: String) {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                vehicleUseCase.deleteVehicle(id)
                clearCache()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                vehicleUseCase.updateStateFlow()
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun logout() {
        runTaskUiState {
            vehicleUseCase.clearStateFlow()
            clearCache()
            FirebaseAuthenticator.disconnect()
            context.startAuthActivity()
        }
    }

    private fun clearCache() {
        accessoriesUseCase.clearStateFlow()
        fuelSupplyUseCase.clearStateFlow()
    }
}