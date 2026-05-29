package com.yagizhan.agricoop.data.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Farmer(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String? = null,
    @SerialName("village") val village: String? = null,
    @SerialName("farm_size_hectares") val farmSizeHectares: Double? = null,
    @SerialName("contact_number") val contactNumber: String? = null
)
