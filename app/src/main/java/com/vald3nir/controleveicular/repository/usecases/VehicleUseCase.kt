package com.vald3nir.controleveicular.repository.usecases

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.repository.datasource.VehicleDataSource
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.getISODate
import com.vald3nir.toolkit.core.utils.extensions.lettersUppercase
import com.vald3nir.toolkit.core.utils.security.generateUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class VehicleUseCase @Inject constructor(
    private val analytics: AnalyticsHelper,
    private val dataSource: VehicleDataSource,
) {

    private fun userEmail() = FirebaseAuthenticator.getFirebaseUser()?.email.orEmpty()

    private val stateFlow = MutableStateFlow<List<VehicleDTO>?>(null)

    private suspend fun updateStateFlow() {
        analytics.onLog("Vehicles - updateStateFlow")
        stateFlow.value = dataSource.loadVehicles(userEmail())
    }

    fun clearStateFlow() {
        analytics.onLog("Vehicles - clearStateFlow")
        stateFlow.value = null
    }

    fun vehiclesStateFlow(): Flow<List<VehicleDTO>?> = stateFlow.onStart {
        if (stateFlow.value == null) updateStateFlow()
    }

    suspend fun insertVehicle(plate: String, description: String, type: String) {
        dataSource.insertVehicle(
            VehicleDTO(
                uuid = generateUUID(),
                plate = plate.lettersUppercase(),
                type = type,
                description = description,
                owner = userEmail(),
                updatedAt = getISODate(),
            )
        )
        updateStateFlow()
    }

    suspend fun updateVehicle(vehicle: VehicleDTO) {
        analytics.onLog("Vehicles - updateVehicle")
        dataSource.updateVehicle(vehicle)
        updateStateFlow()
    }

    fun getVehicleById(vehicleId: String) = flow {
        analytics.onLog("Vehicles - getVehicleById: $vehicleId")
        emit(
            value = dataSource.loadVehicleById(
                email = userEmail(),
                vehicleId = vehicleId
            )
        )
    }

    suspend fun deleteVehicle(vehicleId: String) {
        analytics.onLog("Vehicles - deleteVehicle: $vehicleId")
        dataSource.delete(vehicleId)
        updateStateFlow()
    }
}