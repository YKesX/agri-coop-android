package com.yagizhan.agricoop.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.yagizhan.agricoop.data.api.models.Farmer
import com.yagizhan.agricoop.data.api.models.SensorReading
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoistureChart(
    farmers: List<Farmer>,
    selectedFarmer: Farmer?,
    onFarmerSelected: (Farmer) -> Unit,
    readings: List<SensorReading>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val primaryColor = MaterialTheme.colorScheme.primary

    // Manage chart model data source
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(readings) {
        if (readings.isNotEmpty()) {
            val yValues = readings.map { it.soilMoisture?.toFloat() ?: 0f }
            modelProducer.runTransaction {
                lineSeries {
                    series(yValues)
                }
            }
        }
    }

    // Configure the X-axis hour labels
    val bottomAxisValueFormatter = remember(readings) {
        CartesianValueFormatter { x, _, _ ->
            val index = x.toInt()
            if (index in readings.indices && index % 4 == 0) {
                val isoString = readings[index].timestamp
                try {
                    val instant = java.time.Instant.parse(isoString ?: "")
                    val formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                        .withZone(java.time.ZoneId.systemDefault())
                    formatter.format(instant)
                } catch (e: Exception) {
                    "${index}h"
                }
            } else {
                ""
            }
        }
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Farm Dropdown Selection Selector
            Text(
                text = "Select Farm",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedFarmer?.name ?: "No Farm Selected",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    if (farmers.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No farms available") },
                            onClick = { dropdownExpanded = false }
                        )
                    } else {
                        farmers.forEach { farmer ->
                            DropdownMenuItem(
                                text = { Text(farmer.name ?: "Unnamed Farm") },
                                onClick = {
                                    onFarmerSelected(farmer)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart / Content Display
            when {
                isLoading -> {
                    SkeletonLoader(
                        height = 200.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                readings.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No readings for this farm in the last 24 hours",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                else -> {
                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(),
                            startAxis = rememberStartAxis(
                                valueFormatter = remember { CartesianValueFormatter { y, _, _ -> String.format(Locale.US, "%.0f%%", y) } }
                            ),
                            bottomAxis = rememberBottomAxis(
                                valueFormatter = bottomAxisValueFormatter
                            )
                        ),
                        modelProducer = modelProducer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
            }
        }
    }
}
