package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.presentation.features.auth.startAuthActivity
import com.vald3nir.controleveicular.repository.usecases.VehicleUseCase
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator.observeUserLogged
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SelectVehicleViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val vehicleUseCase: VehicleUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val uiModel: StateFlow<SelectVehicleUiModel> by lazy {
        combine(
            vehicleUseCase.vehiclesStateFlow(),
            observeUserLogged()
        ) { vehicles, user ->
            SelectVehicleUiModel(
                user = user,
                items = vehicles.orEmpty()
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

    fun insertVehicle(plate: String, description: String, type: String) {
        runTaskUiState {
            vehicleUseCase.insertVehicle(plate = plate, description = description, type = type)
        }
    }

    fun deleteVehicle(id: String) {
        runTaskUiState {
            vehicleUseCase.deleteVehicle(id)
        }
    }

    fun logout() {
        runTaskUiState {
            FirebaseAuthenticator.disconnect()
            context.startAuthActivity()
        }
    }
}
