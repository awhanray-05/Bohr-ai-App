package com.example.bohr_ai.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class XpEvent(
    @SerialName("user_id") val userId: String,
    val amount: Int,
    val activity: String,
    @SerialName("created_at") val createdAt: String
)

