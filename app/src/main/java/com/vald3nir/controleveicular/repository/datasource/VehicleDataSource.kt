package com.vald3nir.controleveicular.repository.datasource

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import javax.inject.Inject

internal class VehicleDataSource @Inject constructor(private val supabase: SupabaseClient) {

    suspend fun loadAll(email: String): List<VehicleDTO> = supabase.from(TABLE_NAME).select {
        filter { eq(TABLE_FOREIGN_KEY, email) }
    }.decodeList<VehicleDTO>()

    suspend fun loadById(id: String): VehicleDTO? = supabase.from(TABLE_NAME).select {
        filter { eq(TABLE_PRIMARY_KEY, id) }
    }.decodeList<VehicleDTO>().firstOrNull()

    suspend fun delete(id: String) = supabase.from(TABLE_NAME).delete {
        filter { eq(TABLE_PRIMARY_KEY, id) }
    }

    suspend fun insert(entity: VehicleDTO) = supabase.from(TABLE_NAME).insert(entity)

    suspend fun update(entity: VehicleDTO) = supabase.from(TABLE_NAME).update(entity) {
        filter {
            eq(TABLE_PRIMARY_KEY, entity.uuid.orEmpty())
        }
    }

    companion object {
        private const val TABLE_NAME = "vehicle"
        private const val TABLE_PRIMARY_KEY = "uuid"
        private const val TABLE_FOREIGN_KEY = "owner"
    }
}