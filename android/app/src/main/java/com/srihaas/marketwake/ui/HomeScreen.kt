package com.srihaas.marketwake.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BACKEND_URL = "http://127.0.0.1:8080/morning-brief"

data class WatchItem(
    val ticker: String,
    val company: String,
    val reason: String
)

data class BriefUiState(
    val market: String = "Loading...",
    val opensInMinutes: Long = 0,
    val generatedAt: String = "",
    val watchlist: List<WatchItem> = emptyList()
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var uiState by remember { mutableStateOf(BriefUiState()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching { fetchMorningBrief() }
            .onSuccess { uiState = it }
            .onFailure { errorText = it.message ?: "Unknown error" }
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "🌅 Good Morning",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "MarketWake",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Wake up smarter.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📈 Market Status",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText ?: "Market: ${uiState.market}\nOpens in: ${uiState.opensInMinutes} min",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (uiState.generatedAt.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Generated at: ${uiState.generatedAt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Stocks to Watch",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            uiState.watchlist.forEach { stock ->
                WatchCard(stock)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WatchCard(stock: WatchItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${stock.ticker} · ${stock.company}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stock.reason,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private suspend fun fetchMorningBrief(): BriefUiState = withContext(Dispatchers.IO) {
    val connection = (URL(BACKEND_URL).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 5_000
        readTimeout = 5_000
        setRequestProperty("Accept", "application/json")
    }

    try {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = BufferedReader(InputStreamReader(stream)).use { it.readText() }

        if (code !in 200..299) {
            return@withContext BriefUiState(
                market = "Error",
                opensInMinutes = 0,
                generatedAt = "",
                watchlist = emptyList()
            )
        }

        val root = JSONObject(body)
        val marketStatus = root.getJSONObject("marketStatus")
        val watchlistArray = root.getJSONArray("watchlist")

        val stocks = buildList {
            for (i in 0 until watchlistArray.length()) {
                val item = watchlistArray.getJSONObject(i)
                add(
                    WatchItem(
                        ticker = item.getString("ticker"),
                        company = item.getString("company"),
                        reason = item.getString("reason")
                    )
                )
            }
        }

        BriefUiState(
            market = marketStatus.getString("market"),
            opensInMinutes = marketStatus.getLong("opensInMinutes"),
            generatedAt = marketStatus.getString("generatedAt"),
            watchlist = stocks
        )
    } finally {
        connection.disconnect()
    }
}