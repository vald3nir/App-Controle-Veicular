package com.vald3nir.controleveicular.repository.usecases

import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.repository.datasource.VehicleDataSource
import com.vald3nir.toolkit.auth.repository.FirebaseAuthenticator
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.getISODate
import com.vald3nir.toolkit.core.utils.extensions.toJson
import com.vald3nir.toolkit.core.utils.security.generateUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class VehicleUseCase @Inject constructor(
    private val analytics: AnalyticsHelper,
    private val dataSource: VehicleDataSource,
) {

    private companion object {
        const val TAG = "VehicleUseCase"
    }

    private fun userEmail() = FirebaseAuthenticator.getFirebaseUser()?.email.orEmpty()

    private val stateFlow = MutableStateFlow<List<VehicleDTO>?>(null)

    private fun log(message: String) {
        analytics.onLog("[$TAG] $message")
    }

    suspend fun updateStateFlow() {
        val items = dataSource.loadAll(userEmail())
        stateFlow.value = items
        log("updateStateFlow -> loaded=${items.size}")
    }

    fun clearStateFlow() {
        log("clearStateFlow")
        stateFlow.value = null
    }

    fun vehiclesStateFlow(): Flow<List<VehicleDTO>?> = stateFlow.onStart {
        if (stateFlow.value == null) {
            log("vehiclesStateFlow -> cache empty, triggering load")
            updateStateFlow()
        }
    }

    fun vehicleByIdFlow(uuid: String): Flow<VehicleDTO?> = vehiclesStateFlow()
        .map { vehicles -> vehicles?.firstOrNull { it.uuid == uuid } }
        .distinctUntilChanged()

    suspend fun insertVehicle(vehicle: VehicleDTO) {
        val newItem = vehicle.copy(
            uuid = generateUUID(),
            owner = userEmail(),
            updatedAt = getISODate(),
        )
        log("insertVehicle -> ${vehicle.toJson()}")
        dataSource.insert(newItem)
        updateStateFlow()
    }

    suspend fun updateVehicle(vehicle: VehicleDTO) {
        log("updateVehicle -> ${vehicle.toJson()}")
        dataSource.update(vehicle)
        updateStateFlow()
    }

    fun getVehicleById(vehicleId: String) = flow {
        log("getVehicleById -> uuid=$vehicleId")
        val vehicle = dataSource.loadById(vehicleId)
        log("getVehicleById -> ${vehicle?.toJson()}")
        emit(vehicle)
    }

    suspend fun deleteVehicle(vehicleId: String) {
        log("deleteVehicle -> uuid=$vehicleId")
        dataSource.delete(vehicleId)
        updateStateFlow()
    }
}