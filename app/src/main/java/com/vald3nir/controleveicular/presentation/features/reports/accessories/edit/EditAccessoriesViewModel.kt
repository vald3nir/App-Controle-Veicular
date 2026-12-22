package com.vald3nir.controleveicular.presentation.features.reports.accessories.edit

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.repository.usecases.AccessoriesUseCase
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
import javax.inject.Inject

@HiltViewModel
internal class EditAccessoriesViewModel @Inject constructor(
    private val useCase: AccessoriesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val itemIdFlow = MutableStateFlow<String?>(null)
    var vehicleId: String? = null

    val uiModel: StateFlow<EditAccessoriesUiModel> = itemIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) {
            flowOf(EditAccessoriesUiModel())
        } else {
            useCase.loadByIdFlow(id).map { item ->
                EditAccessoriesUiModel(item ?: AccessoriesDTO(vehicleId = vehicleId, date = getShortDate().encodeAppDate()))
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(EditAccessoriesUiModel()) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EditAccessoriesUiModel()
        )

    fun updateItem(item: AccessoriesDTO?) {
        runTaskUiState {
            useCase.updateItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}