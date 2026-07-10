package models

import kotlinx.serialization.Serializable

@Serializable
data class Stock(
    val ticker: String,
    val company: String,
    val reason: String
)