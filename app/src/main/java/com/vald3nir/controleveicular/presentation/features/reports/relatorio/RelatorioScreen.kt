@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.reports.relatorio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.domain.models.CategoriaRelatorio
import com.vald3nir.controleveicular.domain.utils.emReais
import com.vald3nir.controleveicular.presentation.components.TelaBase

@Composable
internal fun RelatorioScreen(
    viewModel: RelatorioViewModel = hiltViewModel(),
    onVoltar: () -> Unit,
) {
    val relatorio by viewModel.relatorio.collectAsState()
    val veiculo by viewModel.veiculo.collectAsState()
    val totalGastos = relatorio.totalGastos

    TelaBase(titulo = "Relatório de gastos", onVoltar = onVoltar) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                veiculo?.let {
                    Text("${it.nome} • ${it.placa}", style = MaterialTheme.typography.titleMedium)
                }
            }
            items(CategoriaRelatorio.entries.toList()) { categoria ->
                val valor = relatorio.total(categoria)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(categoria.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(valor.emReais(), style = MaterialTheme.typography.titleMedium)
                        }
                        // A venda é receita, então só os gastos entram na proporção.
                        if (categoria != CategoriaRelatorio.VENDA && totalGastos > 0) {
                            LinearProgressIndicator(
                                progress = { (valor / totalGastos).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Total de gastos", style = MaterialTheme.typography.titleSmall)
                        Text(totalGastos.emReais(), style = MaterialTheme.typography.headlineSmall)
                        if (relatorio.total(CategoriaRelatorio.VENDA) > 0) {
                            Text(
                                text = "Resultado (venda − gastos): ${relatorio.resultado.emReais()}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
