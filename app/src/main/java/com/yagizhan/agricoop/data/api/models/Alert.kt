package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Alert(
    @SerialName("id") val id: Int,
    @SerialName("farm_id") val farmId: Int? = null,
    @SerialName("type") val alertType: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("severity") val severity: String? = null, // critical, warning, high, medium, low
    @SerialName("resolved") val resolved: Boolean? = null,
    @SerialName("created_at") val timestamp: String? = null
)
