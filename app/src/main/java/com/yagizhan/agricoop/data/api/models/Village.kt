package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Village(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String? = null,
    @SerialName("farmer_count") val farmersCount: Int? = null,
    @SerialName("cultivated_hectares") val cultivatedHectares: Double? = null,
    @SerialName("dominant_crop") val dominantCrop: String? = null
)
