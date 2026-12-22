package com.vald3nir.controleveicular.repository.database.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import com.vald3nir.controleveicular.repository.database.entities.VeiculoEntity
import kotlinx.coroutines.flow.Flow


@Entity(tableName = "vehicle")
internal data class VehicleEntity(
    @PrimaryKey val uuid: String,
    @ColumnInfo("updated_at") val updatedAt: String,
    @ColumnInfo("plate") val plate: String,
    @ColumnInfo("type") val type: String,
    @ColumnInfo("description") val description: String,
    @ColumnInfo("owner") val owner: String,
)

@Dao
internal interface VehicleDao {

}
