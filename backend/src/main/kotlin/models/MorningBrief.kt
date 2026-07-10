package models

import kotlinx.serialization.Serializable

@Serializable
data class MorningBrief(
    val marketStatus: MarketStatus,
    val watchlist: List<Stock>,
    val topNews: List<NewsArticle> = emptyList()
)