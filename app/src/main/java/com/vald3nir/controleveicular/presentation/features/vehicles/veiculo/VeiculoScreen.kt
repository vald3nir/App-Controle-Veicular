@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.vehicles.veiculo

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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.presentation.components.TelaBase
import com.vald3nir.controleveicular.presentation.features.veiculo.VeiculoViewModel

private fun CategoriaLancamento.icone(): ImageVector = when (this) {
    CategoriaLancamento.ABASTECIMENTO -> Icons.Default.LocalGasStation
    CategoriaLancamento.CONSERTO -> Icons.Default.Build
    CategoriaLancamento.PREVENTIVA -> Icons.Default.EventRepeat
    CategoriaLancamento.IMPOSTO -> Icons.Default.Receipt
    CategoriaLancamento.MULTA -> Icons.Default.Warning
    CategoriaLancamento.FINANCIAMENTO -> Icons.Default.AccountBalance
    CategoriaLancamento.PECA -> Icons.Default.ShoppingCart
    CategoriaLancamento.NEGOCIACAO -> Icons.Default.SwapHoriz
}

@Composable
internal fun VeiculoScreen(
    viewModel: VeiculoViewModel = hiltViewModel(),
    onVoltar: () -> Unit,
    onAbrirCategoria: (CategoriaLancamento) -> Unit,
    onAbrirRelatorio: () -> Unit,
) {
    val veiculo by viewModel.veiculo.collectAsState()

    TelaBase(
        titulo = veiculo?.nome ?: "Veículo",
        onVoltar = onVoltar,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                veiculo?.let {
                    Text(
                        text = "Placa ${it.placa}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            item {
                Card(
                    onClick = onAbrirRelatorio,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LinhaDeMenu(
                        icone = Icons.Default.BarChart,
                        titulo = "Relatório de gastos",
                        descricao = "Total por categoria deste veículo",
                    )
                }
            }
            items(CategoriaLancamento.entries.toList()) { categoria ->
                Card(onClick = { onAbrirCategoria(categoria) }, modifier = Modifier.fillMaxWidth()) {
                    LinhaDeMenu(
                        icone = categoria.icone(),
                        titulo = categoria.titulo,
                        descricao = categoria.descricao,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinhaDeMenu(icone: ImageVector, titulo: String, descricao: String) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icone, contentDescription = null)
        Column {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text(descricao, style = MaterialTheme.typography.bodySmall)
        }
    }
}
