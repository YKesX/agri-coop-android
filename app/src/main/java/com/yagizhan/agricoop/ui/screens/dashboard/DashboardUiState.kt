package com.yagizhan.agricoop.ui.screens.dashboard

import com.yagizhan.agricoop.data.api.models.*

sealed interface DashboardUiState {
    data object NoBaseUrl : DashboardUiState
    data object Loading : DashboardUiState
    data class Success(
        val farmers: List<Farmer>,
        val cultivatedHectares: Double,
        val activeAlertsCount: Int,
        val avgSoilMoisture: Double,
        val crops: List<Crop>,
        val villages: List<Village>,
        val alerts: List<Alert>,
        
        // Moisture Chart specific states
        val selectedChartFarmer: Farmer? = null,
        val chartReadings: List<SensorReading> = emptyList(),
        val isChartLoading: Boolean = false,
        
        // Inline errors/actions
        val errorBannerMessage: String? = null,
        val resolvingAlertIds: Set<Int> = emptySet(),
        val isRefreshing: Boolean = false
    ) : DashboardUiState
    
    data class Error(val message: String) : DashboardUiState
}
