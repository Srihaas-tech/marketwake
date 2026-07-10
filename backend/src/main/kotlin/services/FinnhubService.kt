package services

import java.net.HttpURLConnection
import java.net.URL

class FinnhubService(
    private val apiKey: String = System.getenv("FINNHUB_API_KEY")
        ?: error("FINNHUB_API_KEY is not set")
) {
    fun fetchMarketStatusRaw(exchange: String = "US"): String {
        val url = URL("https://finnhub.io/api/v1/stock/market-status?exchange=$exchange&token=$apiKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
        }

        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }

            if (code !in 200..299) {
                error("Finnhub HTTP $code: $body")
            }

            return body
        } finally {
            connection.disconnect()
        }
    }
}