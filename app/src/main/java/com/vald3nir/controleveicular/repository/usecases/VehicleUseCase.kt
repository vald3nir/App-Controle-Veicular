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

    fun loadItemsStateFlow(): Flow<List<VehicleDTO>?> = stateFlow.onStart {
        if (stateFlow.value == null) {
            log("vehiclesStateFlow -> cache empty, triggering load")
            updateStateFlow()
        }
    }

    fun loadByIdFlow(uuid: String): Flow<VehicleDTO?> = loadItemsStateFlow()
        .map { vehicles -> vehicles?.firstOrNull { it.uuid == uuid } }
        .distinctUntilChanged()

    suspend fun insertItem(item: VehicleDTO) {
        val newItem = item.copy(
            uuid = generateUUID(),
            owner = userEmail(),
            updatedAt = getISODate(),
        )
        log("insert item -> ${newItem.toJson()}")
        dataSource.insert(newItem)
        updateStateFlow()
    }

    suspend fun updateItem(item: VehicleDTO) {
        log("update item -> ${item.toJson()}")
        dataSource.update(item)
        updateStateFlow()
    }

    suspend fun deleteItem(vehicleId: String) {
        log("delete item -> uuid=$vehicleId")
        dataSource.delete(vehicleId)
        updateStateFlow()
    }
}