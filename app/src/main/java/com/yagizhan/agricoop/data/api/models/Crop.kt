package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Crop(
    @SerialName("crop") val name: String? = null,
    @SerialName("price_usd_per_kg") val price: Double? = null,
    @SerialName("id") val id: Int? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
