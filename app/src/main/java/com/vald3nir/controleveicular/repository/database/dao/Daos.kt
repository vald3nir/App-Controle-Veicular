package com.vald3nir.controleveicular.repository.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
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

@Dao
internal interface VeiculoDao {
    @Insert
    suspend fun inserir(entity: VeiculoEntity): Long

    @Query("DELETE FROM veiculos WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM veiculos ORDER BY nome COLLATE NOCASE")
    fun observarTodos(): Flow<List<VeiculoEntity>>

    @Query("SELECT * FROM veiculos WHERE id = :id")
    fun observar(id: Long): Flow<VeiculoEntity?>

    @Query("SELECT * FROM veiculos WHERE id = :id")
    suspend fun buscar(id: Long): VeiculoEntity?
}

@Dao
internal interface AbastecimentoDao {
    @Insert
    suspend fun inserir(entity: AbastecimentoEntity): Long

    @Query("DELETE FROM abastecimentos WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM abastecimentos WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<AbastecimentoEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM abastecimentos WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface ConsertoDao {
    @Insert
    suspend fun inserir(entity: ConsertoEntity): Long

    @Query("DELETE FROM consertos WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM consertos WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<ConsertoEntity>>

    @Query("SELECT COALESCE(SUM(valorPecas + valorMaoDeObra), 0.0) FROM consertos WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface PreventivaDao {
    @Insert
    suspend fun inserir(entity: PreventivaEntity): Long

    @Query("DELETE FROM manutencoes_preventivas WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM manutencoes_preventivas WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<PreventivaEntity>>

    @Query("SELECT COALESCE(SUM(custoProdutos + custoMaoDeObra), 0.0) FROM manutencoes_preventivas WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface ImpostoDao {
    @Insert
    suspend fun inserir(entity: ImpostoEntity): Long

    @Query("DELETE FROM impostos_taxas WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM impostos_taxas WHERE id = :id")
    suspend fun buscar(id: Long): ImpostoEntity?

    @Query("UPDATE impostos_taxas SET pago = :pago WHERE id = :id")
    suspend fun atualizarPago(id: Long, pago: Boolean)

    @Query("SELECT * FROM impostos_taxas WHERE veiculoId = :veiculoId ORDER BY pago ASC, vencimento ASC")
    fun observar(veiculoId: Long): Flow<List<ImpostoEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM impostos_taxas WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface MultaDao {
    @Insert
    suspend fun inserir(entity: MultaEntity): Long

    @Query("DELETE FROM multas WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM multas WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<MultaEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM multas WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface FinanciamentoDao {
    @Insert
    suspend fun inserir(entity: FinanciamentoEntity): Long

    @Query("DELETE FROM financiamentos WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM financiamentos WHERE id = :id")
    suspend fun buscar(id: Long): FinanciamentoEntity?

    @Query("UPDATE financiamentos SET parcelasPagas = :parcelasPagas WHERE id = :id")
    suspend fun atualizarParcelasPagas(id: Long, parcelasPagas: Int)

    @Query("SELECT * FROM financiamentos WHERE veiculoId = :veiculoId ORDER BY primeiroVencimento DESC")
    fun observar(veiculoId: Long): Flow<List<FinanciamentoEntity>>

    @Query("SELECT COALESCE(SUM(parcelasPagas * valorParcela), 0.0) FROM financiamentos WHERE veiculoId = :veiculoId")
    fun totalPago(veiculoId: Long): Flow<Double>
}

@Dao
internal interface PecaDao {
    @Insert
    suspend fun inserir(entity: PecaEntity): Long

    @Query("DELETE FROM pecas_acessorios WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM pecas_acessorios WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<PecaEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM pecas_acessorios WHERE veiculoId = :veiculoId")
    fun total(veiculoId: Long): Flow<Double>
}

@Dao
internal interface NegociacaoDao {
    @Insert
    suspend fun inserir(entity: NegociacaoEntity): Long

    @Query("DELETE FROM negociacoes WHERE id = :id")
    suspend fun excluir(id: Long)

    @Query("SELECT * FROM negociacoes WHERE veiculoId = :veiculoId ORDER BY data DESC, id DESC")
    fun observar(veiculoId: Long): Flow<List<NegociacaoEntity>>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM negociacoes WHERE veiculoId = :veiculoId AND tipo = :tipo")
    fun total(veiculoId: Long, tipo: String): Flow<Double>
}
