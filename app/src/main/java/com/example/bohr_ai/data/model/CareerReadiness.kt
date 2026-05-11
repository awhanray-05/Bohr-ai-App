package com.example.bohr_ai.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CareerReadiness(
    val score: Int,
    val components: List<ReadinessComponent> = emptyList()
)

@Serializable
data class ReadinessComponent(
    @SerialName("name") val name: String,
    @SerialName("score") val score: Int
)

