package com.vald3nir.controleveicular.presentation.navigation

import com.vald3nir.controleveicular.domain.models.CategoriaLancamento

internal object Rotas {
    const val ARG_VEICULO = "veiculoId"
    const val ARG_CATEGORIA = "categoria"

    const val VEICULOS = "veiculos"
    const val VEICULO = "veiculo/{$ARG_VEICULO}"
    const val LANCAMENTOS = "lancamentos/{$ARG_VEICULO}/{$ARG_CATEGORIA}"
    const val FORMULARIO = "formulario/{$ARG_VEICULO}/{$ARG_CATEGORIA}"
    const val RELATORIO = "relatorio/{$ARG_VEICULO}"

    fun veiculo(veiculoId: Long) = "veiculo/$veiculoId"
    fun lancamentos(veiculoId: Long, categoria: CategoriaLancamento) = "lancamentos/$veiculoId/${categoria.name}"
    fun formulario(veiculoId: Long, categoria: CategoriaLancamento) = "formulario/$veiculoId/${categoria.name}"
    fun relatorio(veiculoId: Long) = "relatorio/$veiculoId"
}
