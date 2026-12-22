package com.vald3nir.controleveicular.presentation.features.reports.lancamentos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.domain.models.campos
import com.vald3nir.controleveicular.domain.models.validar
import com.vald3nir.controleveicular.domain.models.valoresIniciais
import com.vald3nir.controleveicular.presentation.features.app.AppRoutes
import com.vald3nir.controleveicular.repository.ControleVeicularRepository
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class FormularioViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorio: ControleVeicularRepository,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val veiculoId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoutes.VEHICLE_ID))
    val categoria: CategoriaLancamento =
        CategoriaLancamento.valueOf(checkNotNull(savedStateHandle.get<String>(AppRoutes.ARG_CATEGORIA)))
    val campos = categoria.campos()

    private val _valores = MutableStateFlow(campos.valoresIniciais())
    val valores: StateFlow<Map<String, String>> = _valores.asStateFlow()

    val veiculo: StateFlow<Veiculo?> = repositorio.observarVeiculo(veiculoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun alterar(chave: String, valor: String) {
        _valores.update { it + (chave to valor) }
    }

    fun salvar() {
        val erro = categoria.validar(_valores.value)
        if (erro != null) {
            notifyUiMessage(erro)
            return
        }
        viewModelScope.launch {
            runCatching { repositorio.salvarLancamento(categoria, veiculoId, _valores.value) }
                .onSuccess {
                    notifyUiMessage("Lançamento salvo.")
                    navigateBack()
                }
                .onFailure { notifyUiMessage("Não foi possível salvar: ${it.message}") }
        }
    }
}
