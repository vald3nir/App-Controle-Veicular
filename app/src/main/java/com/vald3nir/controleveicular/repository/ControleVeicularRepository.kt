package com.vald3nir.controleveicular.repository

import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.domain.models.CategoriaRelatorio
import com.vald3nir.controleveicular.domain.models.Chave
import com.vald3nir.controleveicular.domain.models.ItemLancamento
import com.vald3nir.controleveicular.domain.models.RelatorioVeiculo
import com.vald3nir.controleveicular.domain.models.TipoNegociacao
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.domain.utils.comDecimais
import com.vald3nir.controleveicular.domain.utils.comMilhar
import com.vald3nir.controleveicular.domain.utils.comoData
import com.vald3nir.controleveicular.domain.utils.emReais
import com.vald3nir.controleveicular.domain.utils.formatada
import com.vald3nir.controleveicular.domain.utils.paraDecimal
import com.vald3nir.controleveicular.domain.workers.LembreteScheduler
import com.vald3nir.controleveicular.repository.database.dao.AbastecimentoDao
import com.vald3nir.controleveicular.repository.database.dao.ConsertoDao
import com.vald3nir.controleveicular.repository.database.dao.FinanciamentoDao
import com.vald3nir.controleveicular.repository.database.dao.ImpostoDao
import com.vald3nir.controleveicular.repository.database.dao.MultaDao
import com.vald3nir.controleveicular.repository.database.dao.NegociacaoDao
import com.vald3nir.controleveicular.repository.database.dao.PecaDao
import com.vald3nir.controleveicular.repository.database.dao.PreventivaDao
import com.vald3nir.controleveicular.repository.database.dao.VeiculoDao
import com.vald3nir.controleveicular.repository.database.entities.AbastecimentoEntity
import com.vald3nir.controleveicular.repository.database.entities.ConsertoEntity
import com.vald3nir.controleveicular.repository.database.entities.FinanciamentoEntity
import com.vald3nir.controleveicular.repository.database.entities.ImpostoEntity
import com.vald3nir.controleveicular.repository.database.entities.MultaEntity
import com.vald3nir.controleveicular.repository.database.entities.NegociacaoEntity
import com.vald3nir.controleveicular.repository.database.entities.PecaEntity
import com.vald3nir.controleveicular.repository.database.entities.PreventivaEntity
import com.vald3nir.controleveicular.repository.database.entities.VeiculoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ControleVeicularRepository @Inject constructor(
    private val veiculoDao: VeiculoDao,
    private val abastecimentoDao: AbastecimentoDao,
    private val consertoDao: ConsertoDao,
    private val preventivaDao: PreventivaDao,
    private val impostoDao: ImpostoDao,
    private val multaDao: MultaDao,
    private val financiamentoDao: FinanciamentoDao,
    private val pecaDao: PecaDao,
    private val negociacaoDao: NegociacaoDao,
    private val lembretes: LembreteScheduler,
) {

    // ------------------------------------------------------------------ veículos

    fun observarVeiculos(): Flow<List<Veiculo>> =
        veiculoDao.observarTodos().map { lista -> lista.map { it.paraModelo() } }

    fun observarVeiculo(id: Long): Flow<Veiculo?> =
        veiculoDao.observar(id).map { it?.paraModelo() }

    suspend fun salvarVeiculo(nome: String, placa: String) {
        veiculoDao.inserir(VeiculoEntity(nome = nome, placa = placa))
    }

    suspend fun excluirVeiculo(id: Long) {
        lembretes.cancelarPorTag(LembreteScheduler.tagVeiculo(id))
        veiculoDao.excluir(id) // os lançamentos são apagados em cascata
    }

    // ------------------------------------------------------------------ lançamentos

    fun observarLancamentos(categoria: CategoriaLancamento, veiculoId: Long): Flow<List<ItemLancamento>> =
        when (categoria) {
            CategoriaLancamento.ABASTECIMENTO -> abastecimentoDao.observar(veiculoId).map { lista ->
                lista.map {
                    val precoLitro = if (it.litros > 0) " • ${(it.valor / it.litros).emReais()}/L" else ""
                    ItemLancamento(
                        id = it.id,
                        titulo = "${it.combustivel} • ${it.litros.comDecimais()} L",
                        detalhe = it.data.comoData().formatada() + precoLitro,
                        valor = it.valor,
                    )
                }
            }

            CategoriaLancamento.CONSERTO -> consertoDao.observar(veiculoId).map { lista ->
                lista.map {
                    val pecas = if (it.pecas.isNotBlank()) "\nPeças: ${it.pecas}" else ""
                    ItemLancamento(
                        id = it.id,
                        titulo = it.tipoReparo,
                        detalhe = "${it.data.comoData().formatada()}$pecas\n" +
                            "Peças ${it.valorPecas.emReais()} + mão de obra ${it.valorMaoDeObra.emReais()}",
                        valor = it.valorPecas + it.valorMaoDeObra,
                    )
                }
            }

            CategoriaLancamento.PREVENTIVA -> preventivaDao.observar(veiculoId).map { lista ->
                lista.map {
                    ItemLancamento(
                        id = it.id,
                        titulo = it.servico,
                        detalhe = "${it.data.comoData().formatada()} • ${it.periodicidade()}\n${it.proximaRealizacao()}",
                        valor = it.custoProdutos + it.custoMaoDeObra,
                    )
                }
            }

            CategoriaLancamento.IMPOSTO -> impostoDao.observar(veiculoId).map { lista ->
                lista.map {
                    ItemLancamento(
                        id = it.id,
                        titulo = it.tipo,
                        detalhe = if (it.pago) "Pago • venceu em ${it.vencimento.comoData().formatada()}"
                        else "Vence em ${it.vencimento.comoData().formatada()}",
                        valor = it.valor,
                        acaoLabel = if (it.pago) "Marcar como pendente" else "Marcar como pago",
                    )
                }
            }

            CategoriaLancamento.MULTA -> multaDao.observar(veiculoId).map { lista ->
                lista.map {
                    ItemLancamento(it.id, it.descricao, it.data.comoData().formatada(), it.valor)
                }
            }

            CategoriaLancamento.FINANCIAMENTO -> financiamentoDao.observar(veiculoId).map { lista ->
                lista.map {
                    val quitado = it.parcelasPagas >= it.totalParcelas
                    val proxima = if (quitado) "Quitado"
                    else "Próxima parcela: ${it.vencimentoDaParcela(it.parcelasPagas + 1).formatada()}"
                    ItemLancamento(
                        id = it.id,
                        titulo = "${it.totalParcelas}x de ${it.valorParcela.emReais()}",
                        detalhe = "${it.parcelasPagas} de ${it.totalParcelas} parcelas pagas\n$proxima",
                        valor = it.valorParcela * it.totalParcelas,
                        acaoLabel = if (quitado) null else "Registrar parcela paga",
                    )
                }
            }

            CategoriaLancamento.PECA -> pecaDao.observar(veiculoId).map { lista ->
                lista.map {
                    ItemLancamento(it.id, it.descricao, it.data.comoData().formatada(), it.valor)
                }
            }

            CategoriaLancamento.NEGOCIACAO -> negociacaoDao.observar(veiculoId).map { lista ->
                lista.map {
                    val observacao = if (it.observacao.isNotBlank()) "\n${it.observacao}" else ""
                    ItemLancamento(it.id, it.tipo, it.data.comoData().formatada() + observacao, it.valor)
                }
            }
        }

    suspend fun salvarLancamento(categoria: CategoriaLancamento, veiculoId: Long, v: Map<String, String>) {
        val veiculo = veiculoDao.buscar(veiculoId)
        val nomeVeiculo = veiculo?.let { "${it.nome} (${it.placa})" } ?: "Veículo"
        val tagVeiculo = LembreteScheduler.tagVeiculo(veiculoId)

        when (categoria) {
            CategoriaLancamento.ABASTECIMENTO -> abastecimentoDao.inserir(
                AbastecimentoEntity(
                    veiculoId = veiculoId,
                    combustivel = v.texto(Chave.COMBUSTIVEL),
                    litros = v.decimal(Chave.LITROS),
                    valor = v.decimal(Chave.VALOR),
                    data = v.dia(Chave.DATA),
                ),
            )

            CategoriaLancamento.CONSERTO -> consertoDao.inserir(
                ConsertoEntity(
                    veiculoId = veiculoId,
                    tipoReparo = v.texto(Chave.TIPO_REPARO),
                    pecas = v.texto(Chave.PECAS),
                    valorPecas = v.decimal(Chave.VALOR_PECAS),
                    valorMaoDeObra = v.decimal(Chave.VALOR_MAO_DE_OBRA),
                    data = v.dia(Chave.DATA),
                ),
            )

            CategoriaLancamento.PREVENTIVA -> {
                val entidade = PreventivaEntity(
                    veiculoId = veiculoId,
                    servico = v.texto(Chave.SERVICO),
                    data = v.dia(Chave.DATA),
                    custoProdutos = v.decimal(Chave.CUSTO_PRODUTOS),
                    custoMaoDeObra = v.decimal(Chave.CUSTO_MAO_DE_OBRA),
                    intervaloMeses = v.inteiro(Chave.INTERVALO_MESES)?.takeIf { it > 0 },
                    intervaloKm = v.inteiro(Chave.INTERVALO_KM)?.takeIf { it > 0 },
                    kmRealizado = v.inteiro(Chave.KM_ATUAL),
                )
                val id = preventivaDao.inserir(entidade)
                // Lembrete por tempo (o intervalo por km é apenas exibido na lista).
                entidade.intervaloMeses?.let { meses ->
                    val proxima = entidade.data.comoData().plusMonths(meses.toLong())
                    lembretes.agendarVencimento(
                        nomeUnico = "preventiva_$id",
                        tags = listOf(tagVeiculo, "preventiva_$id"),
                        titulo = "Manutenção preventiva: ${entidade.servico}",
                        texto = "$nomeVeiculo — próxima realização prevista para ${proxima.formatada()}.",
                        vencimento = proxima,
                    )
                }
            }

            CategoriaLancamento.IMPOSTO -> {
                val entidade = ImpostoEntity(
                    veiculoId = veiculoId,
                    tipo = v.texto(Chave.TIPO_IMPOSTO),
                    valor = v.decimal(Chave.VALOR),
                    vencimento = v.dia(Chave.VENCIMENTO),
                )
                val id = impostoDao.inserir(entidade)
                agendarImposto(id, entidade, nomeVeiculo)
            }

            CategoriaLancamento.MULTA -> multaDao.inserir(
                MultaEntity(
                    veiculoId = veiculoId,
                    descricao = v.texto(Chave.DESCRICAO),
                    valor = v.decimal(Chave.VALOR),
                    data = v.dia(Chave.DATA),
                ),
            )

            CategoriaLancamento.FINANCIAMENTO -> {
                val entidade = FinanciamentoEntity(
                    veiculoId = veiculoId,
                    totalParcelas = v.inteiro(Chave.TOTAL_PARCELAS) ?: 0,
                    valorParcela = v.decimal(Chave.VALOR_PARCELA),
                    primeiroVencimento = v.dia(Chave.PRIMEIRO_VENCIMENTO),
                )
                val id = financiamentoDao.inserir(entidade)
                (1..entidade.totalParcelas).forEach { numero ->
                    agendarParcela(id, numero, entidade, nomeVeiculo)
                }
            }

            CategoriaLancamento.PECA -> pecaDao.inserir(
                PecaEntity(
                    veiculoId = veiculoId,
                    descricao = v.texto(Chave.DESCRICAO),
                    valor = v.decimal(Chave.VALOR),
                    data = v.dia(Chave.DATA),
                ),
            )

            CategoriaLancamento.NEGOCIACAO -> negociacaoDao.inserir(
                NegociacaoEntity(
                    veiculoId = veiculoId,
                    tipo = v.texto(Chave.TIPO_NEGOCIACAO),
                    valor = v.decimal(Chave.VALOR),
                    data = v.dia(Chave.DATA),
                    observacao = v.texto(Chave.OBSERVACAO),
                ),
            )
        }
    }

    suspend fun excluirLancamento(categoria: CategoriaLancamento, id: Long) {
        when (categoria) {
            CategoriaLancamento.ABASTECIMENTO -> abastecimentoDao.excluir(id)
            CategoriaLancamento.CONSERTO -> consertoDao.excluir(id)
            CategoriaLancamento.PREVENTIVA -> {
                preventivaDao.excluir(id)
                lembretes.cancelarPorTag("preventiva_$id")
            }

            CategoriaLancamento.IMPOSTO -> {
                impostoDao.excluir(id)
                lembretes.cancelarPorTag("imposto_$id")
            }

            CategoriaLancamento.MULTA -> multaDao.excluir(id)
            CategoriaLancamento.FINANCIAMENTO -> {
                financiamentoDao.excluir(id)
                lembretes.cancelarPorTag("financiamento_$id")
            }

            CategoriaLancamento.PECA -> pecaDao.excluir(id)
            CategoriaLancamento.NEGOCIACAO -> negociacaoDao.excluir(id)
        }
    }

    /**
     * Ação secundária de um item: alterna "pago" de um imposto ou
     * registra o pagamento da próxima parcela de um financiamento.
     */
    suspend fun executarAcao(categoria: CategoriaLancamento, id: Long) {
        when (categoria) {
            CategoriaLancamento.IMPOSTO -> {
                val imposto = impostoDao.buscar(id) ?: return
                val pago = !imposto.pago
                impostoDao.atualizarPago(id, pago)
                if (pago) {
                    lembretes.cancelarPorTag("imposto_$id")
                } else {
                    val veiculo = veiculoDao.buscar(imposto.veiculoId)
                    agendarImposto(id, imposto, veiculo.descricao())
                }
            }

            CategoriaLancamento.FINANCIAMENTO -> {
                val financiamento = financiamentoDao.buscar(id) ?: return
                if (financiamento.parcelasPagas >= financiamento.totalParcelas) return
                val numeroPago = financiamento.parcelasPagas + 1
                financiamentoDao.atualizarParcelasPagas(id, numeroPago)
                lembretes.cancelarPorNome("parcela_${id}_$numeroPago")
            }

            else -> Unit
        }
    }

    // ------------------------------------------------------------------ relatório

    fun observarRelatorio(veiculoId: Long): Flow<RelatorioVeiculo> {
        val fluxos: List<Flow<Double>> = listOf(
            abastecimentoDao.total(veiculoId), // 0
            preventivaDao.total(veiculoId), // 1
            pecaDao.total(veiculoId), // 2
            consertoDao.total(veiculoId), // 3
            impostoDao.total(veiculoId), // 4
            multaDao.total(veiculoId), // 5
            negociacaoDao.total(veiculoId, TipoNegociacao.COMPRA.rotulo), // 6
            financiamentoDao.totalPago(veiculoId), // 7
            negociacaoDao.total(veiculoId, TipoNegociacao.VENDA.rotulo), // 8
        )
        return combine(fluxos) { t ->
            RelatorioVeiculo(
                totais = mapOf(
                    CategoriaRelatorio.COMBUSTIVEL to t[0],
                    CategoriaRelatorio.MANUTENCAO to t[1] + t[2],
                    CategoriaRelatorio.CONSERTOS to t[3],
                    CategoriaRelatorio.TAXAS_E_MULTAS to t[4] + t[5],
                    // parcelas de financiamento já pagas compõem o custo de compra
                    CategoriaRelatorio.COMPRA to t[6] + t[7],
                    CategoriaRelatorio.VENDA to t[8],
                ),
            )
        }
    }

    // ------------------------------------------------------------------ lembretes

    private fun agendarImposto(id: Long, imposto: ImpostoEntity, nomeVeiculo: String) {
        val vencimento = imposto.vencimento.comoData()
        lembretes.agendarVencimento(
            nomeUnico = "imposto_$id",
            tags = listOf(LembreteScheduler.tagVeiculo(imposto.veiculoId), "imposto_$id"),
            titulo = "${imposto.tipo} vence amanhã",
            texto = "$nomeVeiculo — ${imposto.valor.emReais()} com vencimento em ${vencimento.formatada()}.",
            vencimento = vencimento,
        )
    }

    private fun agendarParcela(financiamentoId: Long, numero: Int, financiamento: FinanciamentoEntity, nomeVeiculo: String) {
        val vencimento = financiamento.vencimentoDaParcela(numero)
        lembretes.agendarVencimento(
            nomeUnico = "parcela_${financiamentoId}_$numero",
            tags = listOf(
                LembreteScheduler.tagVeiculo(financiamento.veiculoId),
                "financiamento_$financiamentoId",
            ),
            titulo = "Parcela do financiamento vence amanhã",
            texto = "$nomeVeiculo — parcela $numero/${financiamento.totalParcelas} de " +
                "${financiamento.valorParcela.emReais()} vence em ${vencimento.formatada()}.",
            vencimento = vencimento,
        )
    }
}

// ---------------------------------------------------------------------- auxiliares

private fun VeiculoEntity.paraModelo() = Veiculo(id = id, nome = nome, placa = placa)

private fun VeiculoEntity?.descricao(): String = this?.let { "$nome ($placa)" } ?: "Veículo"

private fun FinanciamentoEntity.vencimentoDaParcela(numero: Int): LocalDate =
    primeiroVencimento.comoData().plusMonths((numero - 1).toLong())

private fun PreventivaEntity.periodicidade(): String {
    val partes = mutableListOf<String>()
    intervaloMeses?.let { partes += "a cada $it ${if (it == 1) "mês" else "meses"}" }
    intervaloKm?.let { partes += "a cada ${it.comMilhar()} km" }
    return partes.joinToString(" ou ")
}

private fun PreventivaEntity.proximaRealizacao(): String {
    val meses = intervaloMeses
    val km = intervaloKm
    val atual = kmRealizado
    val partes = mutableListOf<String>()
    if (meses != null) partes += "em ${data.comoData().plusMonths(meses.toLong()).formatada()}"
    if (km != null && atual != null) partes += "aos ${(atual + km).comMilhar()} km"
    return if (partes.isEmpty()) "" else "Próxima: ${partes.joinToString(" ou ")}"
}

private fun Map<String, String>.texto(chave: String): String = this[chave].orEmpty().trim()

private fun Map<String, String>.decimal(chave: String): Double = texto(chave).paraDecimal() ?: 0.0

private fun Map<String, String>.inteiro(chave: String): Int? = texto(chave).toIntOrNull()

private fun Map<String, String>.dia(chave: String): Long = LocalDate.parse(texto(chave)).toEpochDay()
