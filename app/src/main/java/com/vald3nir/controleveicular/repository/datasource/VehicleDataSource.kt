package com.vald3nir.controleveicular.repository.datasource

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import javax.inject.Inject

internal class VehicleDataSource @Inject constructor(private val supabase: SupabaseClient) {

    suspend fun loadVehicles(email: String): List<VehicleDTO> = supabase.from(TABLE_NAME).select {
        filter { eq(GROUP_KEY, email) }
    }.decodeList<VehicleDTO>()

    suspend fun loadVehicleById(email: String, vehicleId: String): VehicleDTO? = supabase.from(TABLE_NAME).select {
        filter {
            eq(TABLE_KEY, vehicleId)
            eq(GROUP_KEY, email)
        }
    }.decodeList<VehicleDTO>().firstOrNull()

    suspend fun delete(vehicleId: String) = supabase.from(TABLE_NAME).delete {
        filter {
            eq(TABLE_KEY, vehicleId)
        }
    }

    suspend fun insertVehicle(vehicle: VehicleDTO) {
        supabase.from(TABLE_NAME).insert(vehicle)
    }

    suspend fun updateVehicle(vehicle: VehicleDTO) {
        vehicle.owner?.let { owner ->
            supabase.from(TABLE_NAME).update(vehicle) {
                filter {
                    eq(TABLE_KEY, vehicle.uuid.orEmpty())
                    eq(GROUP_KEY, owner)
                }
            }
        }
    }

    companion object {
        private const val TABLE_NAME = "vehicle"
        private const val TABLE_KEY = "uuid"
        private const val GROUP_KEY = "owner"
    }
}