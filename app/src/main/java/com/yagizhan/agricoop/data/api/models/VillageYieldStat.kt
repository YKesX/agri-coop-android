package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VillageYieldStat(
    @SerialName("village") val village: String? = null,
    @SerialName("total_yield_kg") val totalYieldKg: Double? = null,
    @SerialName("total_hectares") val totalHectares: Double? = null
)
