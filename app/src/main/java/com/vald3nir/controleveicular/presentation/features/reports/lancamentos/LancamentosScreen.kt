@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.reports.lancamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.domain.models.ItemLancamento
import com.vald3nir.controleveicular.domain.utils.emReais
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.controleveicular.presentation.components.DialogoConfirmacao
import com.vald3nir.controleveicular.presentation.components.EstadoVazio
import com.vald3nir.controleveicular.presentation.components.TelaBase
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
internal fun LancamentosScreen(
    viewModel: LancamentosViewModel = hiltViewModel(),
    onVoltar: () -> Unit = {},
    onNovoLancamento: () -> Unit = {},
) {
    val itens by viewModel.itens.collectAsState()
    val veiculo by viewModel.veiculo.collectAsState()
    var itemParaExcluir by remember { mutableStateOf<ItemLancamento?>(null) }

    TelaBase(
        titulo = viewModel.categoria.titulo,
        onVoltar = onVoltar,
        floatingActionButton = {
            FloatingActionButton(onClick = onNovoLancamento) {
                Icon(Icons.Default.Add, contentDescription = viewModel.categoria.tituloNovo)
            }
        },
    ) { padding ->
        if (itens.isEmpty()) {
            EstadoVazio(
                mensagem = "Nenhum lançamento ainda.\nToque em + para registrar.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    veiculo?.let {
                        Text(
                            text = "${it.nome} • ${it.placa}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
                items(itens, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.titulo, style = MaterialTheme.typography.titleMedium)
                                    Text(item.detalhe, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = item.valor.emReais(),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                                IconButton(onClick = { itemParaExcluir = item }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir")
                                }
                            }
                            item.acaoLabel?.let { rotulo ->
                                TextButton(onClick = { viewModel.executarAcao(item.id) }) { Text(rotulo) }
                            }
                        }
                    }
                }
            }
        }
    }

    itemParaExcluir?.let { item ->
        DialogoConfirmacao(
            titulo = "Excluir lançamento",
            mensagem = "Deseja excluir \"${item.titulo}\"? Os lembretes agendados também serão cancelados.",
            onConfirmar = {
                viewModel.excluir(item.id)
                itemParaExcluir = null
            },
            onCancelar = { itemParaExcluir = null },
        )
    }
}


@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        LancamentosScreen()
    }
}