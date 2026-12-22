package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.edit

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.repository.usecases.FuelSupplyUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.encodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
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
import okio.ByteString.Companion.encode
import javax.inject.Inject

@HiltViewModel
internal class EditFuelSupplyViewModel @Inject constructor(
    private val useCase: FuelSupplyUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val itemIdFlow = MutableStateFlow<String?>(null)
    var vehicleId: String? = null

    val uiModel: StateFlow<EditFuelSupplyUiModel> = itemIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) {
            flowOf(EditFuelSupplyUiModel())
        } else {
            useCase.loadByIdFlow(id).map { item ->
                EditFuelSupplyUiModel(item ?: FuelSupplyDTO(vehicleId = vehicleId, date = getShortDate().encodeAppDate()))
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(EditFuelSupplyUiModel()) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EditFuelSupplyUiModel()
        )

    fun updateItem(item: FuelSupplyDTO?) {
        runTaskUiState {
            useCase.updateItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}