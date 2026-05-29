package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VillageStat(
    @SerialName("village") val villageName: String? = null,
    @SerialName("avg_soil_moisture_pct") val avgMoisture: Double? = null
)
