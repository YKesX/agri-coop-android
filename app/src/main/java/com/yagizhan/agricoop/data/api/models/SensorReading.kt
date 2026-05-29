package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SensorReading(
    @SerialName("id") val id: Int? = null,
    @SerialName("farm_id") val farmId: Int? = null,
    @SerialName("reading_time") val timestamp: String? = null,
    @SerialName("soil_moisture_pct") val soilMoisture: Double? = null,
    @SerialName("temperature_c") val temperatureC: Double? = null,
    @SerialName("humidity_pct") val humidityPct: Double? = null
)
