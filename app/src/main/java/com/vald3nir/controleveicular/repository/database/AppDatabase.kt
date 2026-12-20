package com.vald3nir.controleveicular.repository.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vald3nir.controleveicular.BuildConfig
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

@Database(
    version = BuildConfig.DB_VERSION,
    exportSchema = false,
    entities = [
        VeiculoEntity::class,
        AbastecimentoEntity::class,
        ConsertoEntity::class,
        PreventivaEntity::class,
        ImpostoEntity::class,
        MultaEntity::class,
        FinanciamentoEntity::class,
        PecaEntity::class,
        NegociacaoEntity::class,
    ],
)
@TypeConverters(DatabaseConverters::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun getVeiculoDao(): VeiculoDao
    abstract fun getAbastecimentoDao(): AbastecimentoDao
    abstract fun getConsertoDao(): ConsertoDao
    abstract fun getPreventivaDao(): PreventivaDao
    abstract fun getImpostoDao(): ImpostoDao
    abstract fun getMultaDao(): MultaDao
    abstract fun getFinanciamentoDao(): FinanciamentoDao
    abstract fun getPecaDao(): PecaDao
    abstract fun getNegociacaoDao(): NegociacaoDao
}
