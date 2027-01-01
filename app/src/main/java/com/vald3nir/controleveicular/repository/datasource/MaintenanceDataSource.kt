package com.vald3nir.controleveicular.repository.datasource

import com.vald3nir.controleveicular.domain.dtos.MaintenanceDTO
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import javax.inject.Inject

internal class MaintenanceDataSource @Inject constructor(private val supabase: SupabaseClient) {

    suspend fun loadAll(vehicleId: String): List<MaintenanceDTO> = supabase.from(TABLE_NAME).select {
        filter { eq(TABLE_FOREIGN_KEY, vehicleId) }
    }.decodeList<MaintenanceDTO>()

    suspend fun loadById(id: String): MaintenanceDTO? = supabase.from(TABLE_NAME).select {
        filter { eq(TABLE_PRIMARY_KEY, id) }
    }.decodeList<MaintenanceDTO>().firstOrNull()

    suspend fun delete(id: String) = supabase.from(TABLE_NAME).delete {
        filter { eq(TABLE_PRIMARY_KEY, id) }
    }

    suspend fun insert(entity: MaintenanceDTO) {
        supabase.from(TABLE_NAME).insert(entity)
    }

    suspend fun update(entity: MaintenanceDTO) {
        supabase.from(TABLE_NAME).update(entity) {
            filter {
                eq(TABLE_PRIMARY_KEY, entity.uuid.orEmpty())
            }
        }
    }

    companion object {
        private const val TABLE_NAME = "maintenance"
        private const val TABLE_PRIMARY_KEY = "uuid"
        private const val TABLE_FOREIGN_KEY = "vehicle_id"
    }
}
