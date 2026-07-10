package models

import kotlinx.serialization.Serializable

@Serializable
data class NewsArticle(
    val headline: String,
    val source: String,
    val url: String
)