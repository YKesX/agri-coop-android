package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthStatus(
    @SerialName("status") val status: String? = null,
    @SerialName("version") val version: String? = null
)
