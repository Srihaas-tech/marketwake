package com.srihaas.marketwake.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random

data class StockPick(
    val ticker: String,
    val company: String,
    val reason: String,
    val risk: String
)

data class MorningBrief(
    val marketStatus: String,
    val opensIn: String,
    val summary: String,
    val picks: List<StockPick>
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var brief by remember { mutableStateOf(generateBrief()) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "🌅 Good Morning",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "MarketWake",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Wake up smarter.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                StatusCard(
                    marketStatus = brief.marketStatus,
                    opensIn = brief.opensIn,
                    onRefresh = { brief = generateBrief() }
                )
            }

            item {
                BriefCard(brief = brief)
            }

            item {
                Text(
                    text = "Top stocks to watch",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(brief.picks) { pick ->
                StockPickCard(pick = pick)
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatusCard(
    marketStatus: String,
    opensIn: String,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "📈 Market Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = marketStatus,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = opensIn,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onRefresh) {
                Text("Refresh Brief")
            }
        }
    }
}

@Composable
private fun BriefCard(brief: MorningBrief) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Today's Brief",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = brief.summary,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun StockPickCard(pick: StockPick) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "${pick.ticker}  ·  ${pick.company}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Why watch: ${pick.reason}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Risk: ${pick.risk}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun generateBrief(): MorningBrief {
    val marketStatusOptions = listOf(
        "🟢 Pre-Market",
        "🟡 Mixed",
        "🔴 Weak Open"
    )

    val opensInOptions = listOf(
        "Opens in 2h 14m",
        "Opens in 1h 48m",
        "Opens in 3h 02m"
    )

    val summaries = listOf(
        "News flow is active this morning. Semiconductors and mega caps are showing the strongest setup.",
        "Pre-market volume is concentrating in a few names after overnight earnings and sector headlines.",
        "Broad market is quiet, but a handful of stocks are moving on real catalysts and unusual volume."
    )

    val allPicks = listOf(
        StockPick("NVDA", "Nvidia", "AI demand and sector momentum are still strong.", "High expectations can cause a fade after the open."),
        StockPick("AAPL", "Apple", "Mega-cap stability and steady news flow keep it on watch.", "Less explosive than more volatile names."),
        StockPick("AMD", "AMD", "Semiconductor strength and pre-market interest are supporting it.", "Can move fast in both directions."),
        StockPick("TSLA", "Tesla", "Sentiment and headline-driven moves can make it active early.", "Very reactive to news and market mood."),
        StockPick("MSFT", "Microsoft", "Institutional attention stays high on AI and cloud themes.", "Often slower-moving than smaller names."),
        StockPick("AMZN", "Amazon", "Retail and cloud momentum can create a clean morning setup.", "Needs volume to really move."),
        StockPick("META", "Meta", "Ad-tech and AI narrative keep it in the conversation.", "Can reverse quickly if the market turns.")
    )

    val picks = allPicks.shuffled().take(5)

    return MorningBrief(
        marketStatus = marketStatusOptions.random(),
        opensIn = opensInOptions.random(),
        summary = summaries.random(),
        picks = picks
    )
}