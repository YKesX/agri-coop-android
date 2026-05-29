package com.yagizhan.agricoop.ui.screens.dashboard

import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yagizhan.agricoop.di.ServiceLocator
import com.yagizhan.agricoop.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: DashboardViewModel = viewModel {
        DashboardViewModel(
            ServiceLocator.repository,
            ServiceLocator.settingsStore
        )
    }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pullToRefreshState = rememberPullToRefreshState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agri-Coop", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings gear icon"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        when (val state = uiState) {
            is DashboardUiState.NoBaseUrl -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Backend URL Not Configured",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please set your backend URL in Settings to load cooperative agricultural data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onNavigateToSettings,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Configure Settings")
                        }
                    }
                }
            }

            is DashboardUiState.Loading -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Stats Card Skeletons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonLoader(height = 96.dp, modifier = Modifier.weight(1f))
                            SkeletonLoader(height = 96.dp, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonLoader(height = 96.dp, modifier = Modifier.weight(1f))
                            SkeletonLoader(height = 96.dp, modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        SectionHeader("Crop prices")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonLoader(height = 110.dp, modifier = Modifier.width(160.dp))
                            SkeletonLoader(height = 110.dp, modifier = Modifier.width(160.dp))
                        }
                    }
                    item {
                        SectionHeader("Soil moisture trend")
                        SkeletonLoader(
                            height = 280.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            is DashboardUiState.Success -> {
                val isRefreshing = state.isRefreshing
                PullToRefreshBox(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshData() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // Dynamic error banner at the top if network failed
                        state.errorBannerMessage?.let { error ->
                            item {
                                ErrorBanner(
                                    message = error,
                                    onActionClick = { onNavigateToSettings() },
                                    actionLabel = "Configure Settings"
                                )
                            }
                        }

                        // 1. Stats Grid (2 rows of 2 columns)
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StatsCard(
                                        value = "${state.farmers.size}",
                                        label = "Total Farmers",
                                        icon = Icons.Outlined.Group,
                                        delayMillis = 0,
                                        animate = !isRefreshing,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatsCard(
                                        value = String.format(Locale.US, "%.1f ha", state.cultivatedHectares),
                                        label = "Cultivated Land",
                                        icon = Icons.Outlined.Crop,
                                        delayMillis = 80,
                                        animate = !isRefreshing,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StatsCard(
                                        value = "${state.activeAlertsCount}",
                                        label = "Active Alerts",
                                        icon = Icons.Outlined.Notifications,
                                        delayMillis = 160,
                                        animate = !isRefreshing,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatsCard(
                                        value = String.format(Locale.US, "%.1f%%", state.avgSoilMoisture),
                                        label = "Avg Moisture",
                                        icon = Icons.Outlined.WaterDrop,
                                        delayMillis = 240,
                                        animate = !isRefreshing,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // 2. Crop Prices Section
                        item { SectionHeader("Crop prices") }
                        item {
                            if (state.crops.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No crop prices available",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            } else {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.crops) { crop ->
                                        CropPriceCard(crop = crop)
                                    }
                                }
                            }
                        }

                        // 3. Soil Moisture trend Vico Chart card
                        item { SectionHeader("Soil moisture trend") }
                        item {
                            MoistureChart(
                                farmers = state.farmers,
                                selectedFarmer = state.selectedChartFarmer,
                                onFarmerSelected = { viewModel.selectChartFarmer(it) },
                                readings = state.chartReadings,
                                isLoading = state.isChartLoading
                            )
                        }

                        // 4. Villages List
                        item { SectionHeader("Villages") }
                        if (state.villages.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No villages data found",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        } else {
                            items(state.villages) { village ->
                                VillageRow(village = village)
                            }
                        }

                        // 5. Active Alerts List
                        item { SectionHeader("Active alerts") }
                        if (state.alerts.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "Success check circle",
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No active alerts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        } else {
                            items(state.alerts) { alert ->
                                val isResolving = state.resolvingAlertIds.contains(alert.id)
                                AlertCard(
                                    alert = alert,
                                    isResolving = isResolving,
                                    onResolveClick = {
                                        viewModel.resolveAlert(alert.id) { success ->
                                            if (!success) {
                                                // Handled in viewmodel
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            is DashboardUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error Loading Data",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refreshData() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}
