package com.vald3nir.controleveicular.presentation.features.reports.summary

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.controleveicular.domain.dtos.MaintenanceDTO
import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
import com.vald3nir.controleveicular.domain.dtos.ReportsTopicDTO
import com.vald3nir.controleveicular.domain.dtos.TaxesDTO
import com.vald3nir.controleveicular.domain.dtos.TrafficViolationDTO
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import com.vald3nir.controleveicular.domain.enums.TransactionEnum
import com.vald3nir.controleveicular.repository.usecases.AccessoriesUseCase
import com.vald3nir.controleveicular.repository.usecases.FuelSupplyUseCase
import com.vald3nir.controleveicular.repository.usecases.InsuranceUseCase
import com.vald3nir.controleveicular.repository.usecases.MaintenanceUseCase
import com.vald3nir.controleveicular.repository.usecases.PurchaseAndSalesUseCase
import com.vald3nir.controleveicular.repository.usecases.TaxesUseCase
import com.vald3nir.controleveicular.repository.usecases.TrafficViolationUseCase
import com.vald3nir.controleveicular.repository.usecases.VehicleUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class ReportsSummaryViewModel @Inject constructor(
    private val vehicleUseCase: VehicleUseCase,
    private val accessoriesUseCase: AccessoriesUseCase,
    private val fuelSupplyUseCase: FuelSupplyUseCase,
    private val maintenanceUseCase: MaintenanceUseCase,
    private val taxesUseCase: TaxesUseCase,
    private val trafficViolationUseCase: TrafficViolationUseCase,
    private val insuranceUseCase: InsuranceUseCase,
    private val purchaseAndSalesUseCase: PurchaseAndSalesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<ReportsSummaryUiModel> = selectedVehicleIdFlow
        .flatMapLatest { vehicleId ->
            if (vehicleId.isNullOrBlank()) {
                flowOf(ReportsSummaryUiModel())
            } else {
                loadReport(vehicleId).onStart {
                    notifyState(BaseUiState.LoadingState)
                }
            }
        }
        .let { reportFlow ->
            combine(reportFlow, isRefreshing) { report, refreshing ->
                report.copy(isRefreshing = refreshing)
            }
        }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportsSummaryUiModel(),
        )

    private fun loadReport(vehicleId: String): Flow<ReportsSummaryUiModel> {
        val vehicleAndOperatingCosts = combine(
            vehicleUseCase.loadByIdFlow(vehicleId),
            accessoriesUseCase.loadItemsStateFlow(vehicleId),
            fuelSupplyUseCase.loadItemsStateFlow(vehicleId),
            maintenanceUseCase.loadItemsStateFlow(vehicleId),
        ) { vehicle, accessories, fuelSupplies, maintenance ->
            VehicleReportSources(
                vehicle = vehicle,
                accessories = accessories.orEmpty(),
                fuelSupplies = fuelSupplies.orEmpty(),
                maintenance = maintenance.orEmpty(),
            )
        }

        val otherCosts = combine(
            taxesUseCase.loadItemsStateFlow(vehicleId),
            trafficViolationUseCase.loadItemsStateFlow(vehicleId),
            insuranceUseCase.loadItemsStateFlow(vehicleId),
            purchaseAndSalesUseCase.loadItemsStateFlow(vehicleId),
        ) { taxes, trafficViolations, insurances, purchasesAndSales ->
            OtherReportSources(
                taxes = taxes.orEmpty(),
                trafficViolations = trafficViolations.orEmpty(),
                insurances = insurances.orEmpty(),
                purchasesAndSales = purchasesAndSales.orEmpty(),
            )
        }

        return combine(vehicleAndOperatingCosts, otherCosts) { vehicleSources, otherSources ->
            val purchases = otherSources.purchasesAndSales
            val sales = purchases
                .filter { it.type.equals(TransactionEnum.SALES.value, ignoreCase = true) }
                .sumOf { it.value.orZero() }
            val purchaseExpenses = purchases
                .filterNot { it.type.equals(TransactionEnum.SALES.value, ignoreCase = true) }
                .sumOf { it.value.orZero() }

            val topicsByFeature = listOf(
                ReportsTopicDTO(
                    feature = FeaturesEnum.FUEL_SUPPLY,
                    expenses = vehicleSources.fuelSupplies.sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.ACCESSORIES,
                    expenses = vehicleSources.accessories.sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.MAINTENANCE,
                    expenses = vehicleSources.maintenance
                        .filterNot { it.isRecurring == true }
                        .sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.PREVENTIVE_MAINTENANCE,
                    expenses = vehicleSources.maintenance
                        .filter { it.isRecurring == true }
                        .sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.TAXES,
                    expenses = otherSources.taxes.sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.TRAFFIC_VIOLATIONS,
                    expenses = otherSources.trafficViolations.sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.INSURANCE,
                    expenses = otherSources.insurances.sumOf { it.value.orZero() },
                ),
                ReportsTopicDTO(
                    feature = FeaturesEnum.PURCHASE_AND_SALE,
                    expenses = purchaseExpenses,
                    sales = sales,
                ),
            ).associateBy { it.feature }

            val topics = FeaturesEnum.entries
                .filterNot { it == FeaturesEnum.REPORT }
                .mapNotNull { topicsByFeature[it] }

            ReportsSummaryUiModel(
                vehicle = vehicleSources.vehicle,
                topics = topics,
                totalExpenses = topics.sumOf { it.expenses },
                totalSales = sales,
            )
        }
    }

    fun onRefresh() {
        val vehicleId = selectedVehicleIdFlow.value ?: return
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                coroutineScope {
                    launch { vehicleUseCase.updateStateFlow() }
                    launch { accessoriesUseCase.updateStateFlow(vehicleId) }
                    launch { fuelSupplyUseCase.updateStateFlow(vehicleId) }
                    launch { maintenanceUseCase.updateStateFlow(vehicleId) }
                    launch { taxesUseCase.updateStateFlow(vehicleId) }
                    launch { trafficViolationUseCase.updateStateFlow(vehicleId) }
                    launch { insuranceUseCase.updateStateFlow(vehicleId) }
                    launch { purchaseAndSalesUseCase.updateStateFlow(vehicleId) }
                }
            } finally {
                isRefreshing.value = false
            }
        }
    }
}

private data class VehicleReportSources(
    val vehicle: VehicleDTO?,
    val accessories: List<AccessoriesDTO>,
    val fuelSupplies: List<FuelSupplyDTO>,
    val maintenance: List<MaintenanceDTO>,
)

private data class OtherReportSources(
    val taxes: List<TaxesDTO>,
    val trafficViolations: List<TrafficViolationDTO>,
    val insurances: List<InsuranceDTO>,
    val purchasesAndSales: List<PurchaseAndSalesDTO>,
)

private fun Double?.orZero(): Double = this ?: 0.0
