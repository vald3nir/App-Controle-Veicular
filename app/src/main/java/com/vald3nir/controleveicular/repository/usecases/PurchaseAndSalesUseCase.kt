package com.vald3nir.controleveicular.repository.usecases

import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
import com.vald3nir.controleveicular.repository.datasource.PurchaseAndSalesDataSource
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
internal class PurchaseAndSalesUseCase @Inject constructor(
    private val analytics: AnalyticsHelper,
    private val dataSource: PurchaseAndSalesDataSource,
) {
    private companion object {
        const val TAG = "PurchaseAndSalesUseCase"
    }

    private val stateFlow = MutableStateFlow<List<PurchaseAndSalesDTO>?>(null)
    private var currentVehicleId: String? = null

    private fun log(message: String) {
        analytics.onLog("[$TAG] $message")
    }

    suspend fun updateStateFlow(vehicleId: String?) {
        this.currentVehicleId = vehicleId
        if (vehicleId == null) return
        val items = dataSource.loadAll(vehicleId)
        stateFlow.value = items
        log("updateStateFlow -> loaded=${items.size}")
    }

    fun clearStateFlow() {
        log("clearStateFlow")
        stateFlow.value = null
    }

    fun loadItemsStateFlow(vehicleId: String): Flow<List<PurchaseAndSalesDTO>?> = stateFlow.onStart {
        if (stateFlow.value == null || currentVehicleId != vehicleId) {
            log("vehiclesStateFlow -> cache empty, triggering load")
            updateStateFlow(vehicleId)
        }
    }

    fun loadByIdFlow(uuid: String): Flow<PurchaseAndSalesDTO?> = stateFlow
        .map { items -> items?.firstOrNull { it.uuid == uuid } }
        .distinctUntilChanged()

    suspend fun insertItem(item: PurchaseAndSalesDTO) {
        val newItem = item.copy(uuid = generateUUID(), updatedAt = getISODate())
        log("insert item -> ${newItem.toJson()}")
        dataSource.insert(newItem)
        updateStateFlow(item.vehicleId.orEmpty())
    }

    suspend fun updateItem(item: PurchaseAndSalesDTO?) {
        log("update item -> ${item?.toJson()}")
        if (item == null) return
        dataSource.update(item)
        updateStateFlow(item.vehicleId.orEmpty())
    }

    suspend fun deleteItem(item: PurchaseAndSalesDTO) {
        log("delete item -> ${item.toJson()}")
        dataSource.delete(item.uuid.orEmpty())
        updateStateFlow(item.vehicleId.orEmpty())
    }
}
