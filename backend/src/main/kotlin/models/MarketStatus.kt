package models

import kotlinx.serialization.Serializable

@Serializable
data class MarketStatus(
    val market: String,
    val opensInMinutes: Long,
    val generatedAt: String
)