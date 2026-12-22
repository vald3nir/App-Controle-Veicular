package com.vald3nir.controleveicular.presentation.features.reports.lancamentos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.domain.models.ItemLancamento
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.presentation.features.app.AppRoutes
import com.vald3nir.controleveicular.repository.ControleVeicularRepository
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class LancamentosViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorio: ControleVeicularRepository,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val veiculoId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoutes.VEHICLE_ID))
    val categoria: CategoriaLancamento =
        CategoriaLancamento.valueOf(checkNotNull(savedStateHandle.get<String>(AppRoutes.ARG_CATEGORIA)))

    val veiculo: StateFlow<Veiculo?> = repositorio.observarVeiculo(veiculoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val itens: StateFlow<List<ItemLancamento>> = repositorio.observarLancamentos(categoria, veiculoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun excluir(id: Long) {
        viewModelScope.launch { repositorio.excluirLancamento(categoria, id) }
    }

    fun executarAcao(id: Long) {
        viewModelScope.launch { repositorio.executarAcao(categoria, id) }
    }
}
