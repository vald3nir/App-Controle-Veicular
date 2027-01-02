package com.vald3nir.controleveicular.presentation.features.reports.export

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.controleveicular.domain.dtos.MaintenanceDTO
import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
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
import javax.inject.Inject

internal data class ReportExportEntry(
    val feature: FeaturesEnum,
    val date: String?,
    val description: String,
    val amount: Double,
    val isIncome: Boolean = false,
)

internal data class ReportExportUiModel(
    val vehicle: VehicleDTO? = null,
    val entries: List<ReportExportEntry> = emptyList(),
)

@HiltViewModel
internal class ReportExportViewModel @Inject constructor(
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

    val uiModel: StateFlow<ReportExportUiModel> = selectedVehicleIdFlow
        .flatMapLatest { vehicleId ->
            if (vehicleId.isNullOrBlank()) {
                flowOf(ReportExportUiModel())
            } else {
                loadEntries(vehicleId).onStart { notifyState(BaseUiState.LoadingState) }
            }
        }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReportExportUiModel(),
        )

    private fun loadEntries(vehicleId: String): Flow<ReportExportUiModel> {
        val mainSources = combine(
            vehicleUseCase.loadByIdFlow(vehicleId),
            accessoriesUseCase.loadItemsStateFlow(vehicleId),
            fuelSupplyUseCase.loadItemsStateFlow(vehicleId),
            maintenanceUseCase.loadItemsStateFlow(vehicleId),
        ) { vehicle, accessories, fuelSupplies, maintenance ->
            MainSources(vehicle, accessories.orEmpty(), fuelSupplies.orEmpty(), maintenance.orEmpty())
        }
        val otherSources = combine(
            taxesUseCase.loadItemsStateFlow(vehicleId),
            trafficViolationUseCase.loadItemsStateFlow(vehicleId),
            insuranceUseCase.loadItemsStateFlow(vehicleId),
            purchaseAndSalesUseCase.loadItemsStateFlow(vehicleId),
        ) { taxes, violations, insurances, purchases ->
            OtherSources(taxes.orEmpty(), violations.orEmpty(), insurances.orEmpty(), purchases.orEmpty())
        }
        return combine(mainSources, otherSources) { main, other ->
            val entries = buildList {
                main.fuelSupplies.forEach {
                    add(ReportExportEntry(FeaturesEnum.FUEL_SUPPLY, it.date, it.type.orEmpty(), it.value.orZero()))
                }
                main.accessories.forEach {
                    add(ReportExportEntry(FeaturesEnum.ACCESSORIES, it.date, it.description.orEmpty(), it.value.orZero()))
                }
                main.maintenance.forEach {
                    val feature = if (it.isRecurring == true) {
                        FeaturesEnum.PREVENTIVE_MAINTENANCE
                    } else {
                        FeaturesEnum.MAINTENANCE
                    }
                    add(ReportExportEntry(feature, it.date, it.description.orEmpty(), it.value.orZero()))
                }
                other.taxes.forEach {
                    add(ReportExportEntry(FeaturesEnum.TAXES, it.date, it.type.orEmpty(), it.value.orZero()))
                }
                other.violations.forEach {
                    add(ReportExportEntry(FeaturesEnum.TRAFFIC_VIOLATIONS, it.date, it.type.orEmpty(), it.value.orZero()))
                }
                other.insurances.forEach {
                    add(
                        ReportExportEntry(
                            FeaturesEnum.INSURANCE,
                            it.date,
                            listOfNotNull(it.description?.takeIf(String::isNotBlank), it.status?.takeIf(String::isNotBlank))
                                .joinToString(" • "),
                            it.value.orZero(),
                        ),
                    )
                }
                other.purchases.forEach {
                    val isSale = it.type.equals(TransactionEnum.SALES.value, ignoreCase = true)
                    add(
                        ReportExportEntry(
                            FeaturesEnum.PURCHASE_AND_SALE,
                            it.date,
                            it.description?.takeIf(String::isNotBlank) ?: it.type.orEmpty(),
                            it.value.orZero(),
                            isIncome = isSale,
                        ),
                    )
                }
            }
            ReportExportUiModel(vehicle = main.vehicle, entries = entries)
        }
    }
}

private data class MainSources(
    val vehicle: VehicleDTO?,
    val accessories: List<AccessoriesDTO>,
    val fuelSupplies: List<FuelSupplyDTO>,
    val maintenance: List<MaintenanceDTO>,
)

private data class OtherSources(
    val taxes: List<TaxesDTO>,
    val violations: List<TrafficViolationDTO>,
    val insurances: List<InsuranceDTO>,
    val purchases: List<PurchaseAndSalesDTO>,
)

private fun Double?.orZero(): Double = this ?: 0.0
