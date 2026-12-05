package com.example.service

import com.example.data.model.HistoricalPoint
import com.example.data.model.MetalType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object ChartDataService {

    fun generatePoints(
        metal: MetalType,
        period: String,
        currentPriceUsd: Double,
        usdToQarRate: Double
    ): List<HistoricalPoint> {
        val count = when (period) {
            "24H" -> 24
            "7D" -> 14
            "30D" -> 30
            "1Y" -> 24
            else -> 24
        }

        val stepSeconds = when (period) {
            "24H" -> 3600L
            "7D" -> 12 * 3600L
            "30D" -> 24 * 3600L
            "1Y" -> 15 * 24 * 3600L
            else -> 3600L
        }

        val sdf = SimpleDateFormat(
            when (period) {
                "24H" -> "HH:mm"
                "7D", "30D" -> "dd MMM"
                else -> "MMM yy"
            },
            Locale.US
        )

        val points = mutableListOf<HistoricalPoint>()
        val now = System.currentTimeMillis() / 1000

        var simulated = currentPriceUsd * 0.985
        val random = Random(metal.hashCode() + period.hashCode())

        for (i in (count - 1) downTo 0) {
            val ts = now - (i * stepSeconds)
            val jitter = (random.nextDouble() - 0.48) * (currentPriceUsd * 0.003)
            simulated = (simulated + jitter).coerceIn(currentPriceUsd * 0.95, currentPriceUsd * 1.05)
            if (i == 0) simulated = currentPriceUsd

            points.add(
                HistoricalPoint(
                    timestampSeconds = ts,
                    label = sdf.format(Date(ts * 1000)),
                    priceUsd = simulated,
                    priceQar = simulated * usdToQarRate
                )
            )
        }

        return points
    }
}
