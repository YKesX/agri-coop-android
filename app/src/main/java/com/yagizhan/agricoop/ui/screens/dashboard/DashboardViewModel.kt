package com.yagizhan.agricoop.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yagizhan.agricoop.data.api.ApiResult
import com.yagizhan.agricoop.data.api.models.*
import com.yagizhan.agricoop.data.prefs.SettingsStore
import com.yagizhan.agricoop.data.repository.AgriRepository
import com.yagizhan.agricoop.util.Logger
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: AgriRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Observe backend URL changes to load data reactively
        viewModelScope.launch {
            settingsStore.backendUrlFlow.collectLatest { url ->
                if (url.isBlank()) {
                    _uiState.value = DashboardUiState.NoBaseUrl
                } else {
                    loadAllData(isInitial = true)
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            loadAllData(isInitial = false)
        }
    }

    private suspend fun loadAllData(isInitial: Boolean) {
        if (isInitial) {
            _uiState.value = DashboardUiState.Loading
        } else {
            val currentState = _uiState.value
            if (currentState is DashboardUiState.Success) {
                _uiState.value = currentState.copy(isRefreshing = true, errorBannerMessage = null)
            }
        }

        val url = settingsStore.backendUrlFlow.first()
        if (url.isBlank()) {
            _uiState.value = DashboardUiState.NoBaseUrl
            return
        }

        val farmersDeferred = viewModelScope.async { repository.getFarmers() }
        val villagesDeferred = viewModelScope.async { repository.getVillages() }
        val cropsDeferred = viewModelScope.async { repository.getCropPrices() }
        val alertsDeferred = viewModelScope.async { repository.getAlerts(resolved = false) }
        val avgMoistureDeferred = viewModelScope.async { repository.getAvgSoilMoisture(hours = 168) }
        val yieldStatsDeferred = viewModelScope.async { repository.getYieldByVillage() }

        val farmersRes = farmersDeferred.await()
        val villagesRes = villagesDeferred.await()
        val cropsRes = cropsDeferred.await()
        val alertsRes = alertsDeferred.await()
        val avgMoistureRes = avgMoistureDeferred.await()
        val yieldStatsRes = yieldStatsDeferred.await()

        // Check if any critical API calls failed to show a network banner
        var errorMsg: String? = null
        fun checkResult(res: ApiResult<*>, name: String) {
            if (res !is ApiResult.Success) {
                val reason = when (res) {
                    is ApiResult.ServerError -> "Server error ${res.code}"
                    is ApiResult.NetworkError -> "Can't reach backend"
                    is ApiResult.ParseError -> "Data parsing error for $name"
                    is ApiResult.NoBaseUrl -> "Backend URL not set"
                    else -> "Unknown error"
                }
                errorMsg = "Can't reach backend. Pull to retry, or check Settings. ($reason)"
            }
        }

        checkResult(farmersRes, "farmers")
        checkResult(villagesRes, "villages")
        checkResult(cropsRes, "crop prices")
        checkResult(alertsRes, "alerts")
        checkResult(yieldStatsRes, "yield stats")

        val farmers = (farmersRes as? ApiResult.Success)?.data ?: emptyList()
        val villages = (villagesRes as? ApiResult.Success)?.data ?: emptyList()
        val crops = (cropsRes as? ApiResult.Success)?.data ?: emptyList()
        val alerts = (alertsRes as? ApiResult.Success)?.data ?: emptyList()
        val avgMoistureList = (avgMoistureRes as? ApiResult.Success)?.data ?: emptyList()
        val yieldStatsList = (yieldStatsRes as? ApiResult.Success)?.data ?: emptyList()

        // Calculate derived statistics
        val cultivatedHectares = yieldStatsList.sumOf { it.totalHectares ?: 0.0 }
        val avgSoilMoisture = if (avgMoistureList.isNotEmpty()) {
            avgMoistureList.mapNotNull { it.avgMoisture }.average().takeIf { !it.isNaN() } ?: 0.0
        } else {
            0.0
        }

        // Enrich villages list with total hectares from yield stats
        val enrichedVillages = villages.map { v ->
            val stat = yieldStatsList.find { it.village == v.name }
            v.copy(cultivatedHectares = stat?.totalHectares)
        }

        val currentState = _uiState.value
        val previousChartFarmer = (currentState as? DashboardUiState.Success)?.selectedChartFarmer
        val selectedChartFarmer = previousChartFarmer ?: farmers.firstOrNull()

        val successState = DashboardUiState.Success(
            farmers = farmers,
            cultivatedHectares = cultivatedHectares,
            activeAlertsCount = alerts.size,
            avgSoilMoisture = avgSoilMoisture,
            crops = crops,
            villages = enrichedVillages,
            alerts = alerts,
            selectedChartFarmer = selectedChartFarmer,
            errorBannerMessage = errorMsg,
            isRefreshing = false
        )

        _uiState.value = successState

        // Trigger loading sensor readings for the selected farmer if any
        if (selectedChartFarmer != null) {
            loadChartReadings(selectedChartFarmer)
        }
    }

    fun selectChartFarmer(farmer: Farmer) {
        val currentState = _uiState.value
        if (currentState is DashboardUiState.Success) {
            _uiState.value = currentState.copy(selectedChartFarmer = farmer)
            viewModelScope.launch {
                loadChartReadings(farmer)
            }
        }
    }

    private suspend fun loadChartReadings(farmer: Farmer) {
        val currentState = _uiState.value
        if (currentState is DashboardUiState.Success) {
            _uiState.value = currentState.copy(isChartLoading = true)
            val farmIntId = farmer.id.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 1
            when (val readingsRes = repository.getSensorReadings(farmIntId, limit = 24)) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        if (state is DashboardUiState.Success) {
                            state.copy(
                                chartReadings = readingsRes.data,
                                isChartLoading = false
                            )
                        } else state
                    }
                }
                else -> {
                    _uiState.update { state ->
                        if (state is DashboardUiState.Success) {
                            state.copy(
                                chartReadings = emptyList(),
                                isChartLoading = false
                            )
                        } else state
                    }
                }
            }
        }
    }

    fun resolveAlert(alertId: Int, onComplete: (Boolean) -> Unit) {
        val currentState = _uiState.value
        if (currentState is DashboardUiState.Success) {
            // Update UI resolving list
            _uiState.value = currentState.copy(
                resolvingAlertIds = currentState.resolvingAlertIds + alertId
            )
            viewModelScope.launch {
                val result = repository.resolveAlert(alertId)
                val success = result is ApiResult.Success
                if (success) {
                    // Refetch alerts
                    val alertsRes = repository.getAlerts(resolved = false)
                    val newAlerts = (alertsRes as? ApiResult.Success)?.data ?: emptyList()
                    _uiState.update { state ->
                        if (state is DashboardUiState.Success) {
                            state.copy(
                                alerts = newAlerts,
                                activeAlertsCount = newAlerts.size,
                                resolvingAlertIds = state.resolvingAlertIds - alertId
                            )
                        } else state
                    }
                } else {
                    _uiState.update { state ->
                        if (state is DashboardUiState.Success) {
                            state.copy(resolvingAlertIds = state.resolvingAlertIds - alertId)
                        } else state
                    }
                }
                onComplete(success)
            }
        }
    }
}
