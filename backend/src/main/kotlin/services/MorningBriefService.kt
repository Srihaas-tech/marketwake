package services

import models.MarketStatus
import models.MorningBrief
import models.Stock
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class MorningBriefService {
    fun generate(): MorningBrief {
        val now = ZonedDateTime.now(ZoneId.of("America/New_York"))

        return MorningBrief(
            marketStatus = MarketStatus(
                market = getMarketStatus(now),
                opensInMinutes = getMinutesUntilNextOpen(now),
                generatedAt = now.toString()
            ),
            watchlist = listOf(
                Stock("NVDA", "NVIDIA", "Placeholder until Finnhub integration"),
                Stock("AMD", "AMD", "Placeholder until Finnhub integration"),
                Stock("MSFT", "Microsoft", "Placeholder until Finnhub integration")
            )
        )
    }

    private fun getMarketStatus(now: ZonedDateTime): String {
        val isWeekend = now.dayOfWeek == DayOfWeek.SATURDAY || now.dayOfWeek == DayOfWeek.SUNDAY
        if (isWeekend) return "CLOSED"

        val minutesNow = now.hour * 60 + now.minute
        return when {
            minutesNow < 9 * 60 + 30 -> "PRE_MARKET"
            minutesNow < 16 * 60 -> "OPEN"
            else -> "AFTER_HOURS"
        }
    }

    private fun getMinutesUntilNextOpen(now: ZonedDateTime): Long {
        val marketOpenToday = now.withHour(9).withMinute(30).withSecond(0).withNano(0)
        val minutesNow = now.hour * 60 + now.minute
        val openMinutes = 9 * 60 + 30
        val isWeekend = now.dayOfWeek == DayOfWeek.SATURDAY || now.dayOfWeek == DayOfWeek.SUNDAY

        return when {
            !isWeekend && minutesNow < openMinutes ->
                java.time.Duration.between(now, marketOpenToday).toMinutes()

            !isWeekend && minutesNow < 16 * 60 ->
                0

            else -> {
                var nextOpen = marketOpenToday.plusDays(1)
                while (nextOpen.dayOfWeek == DayOfWeek.SATURDAY || nextOpen.dayOfWeek == DayOfWeek.SUNDAY) {
                    nextOpen = nextOpen.plusDays(1)
                }
                java.time.Duration.between(now, nextOpen).toMinutes()
            }
        }
    }
}