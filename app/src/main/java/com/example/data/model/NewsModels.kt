package com.example.data.model

import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class NewsCategory(val id: String, val title: String, val queryKeywords: String) {
    LATEST("latest", "Latest Gold News", "gold price OR bullion OR precious metals"),
    FORECASTS("forecasts", "Gold Price Forecasts & Analysis", "gold price forecast OR gold technical analysis OR XAU/USD target"),
    CENTRAL_BANKS("central_banks", "Central Banks & Gold Reserves", "central bank gold reserves OR central bank bullion purchase"),
    MACRO("macro", "Inflation, Rates & USD", "gold inflation OR gold Federal Reserve interest rates OR gold US dollar"),
    MINING("mining", "Gold Mining & Global Demand", "gold mining OR gold jewelry demand OR World Gold Council demand"),
    BREAKING("breaking", "Breaking Gold Market News", "breaking gold price OR gold market rally OR precious metals alert")
}

enum class NewsContentType {
    NEWS_REPORTING,
    MARKET_ANALYSIS,
    CENTRAL_BANK,
    MINING_INDUSTRY
}

data class NewsArticle(
    val url: String,
    val title: String,
    val sourceDomain: String,
    val sourceName: String,
    val publishedTimeMillis: Long,
    val publishedDateFormatted: String,
    val description: String,
    val imageUrl: String? = null,
    val category: NewsCategory,
    val contentType: NewsContentType = NewsContentType.NEWS_REPORTING,
    val isCached: Boolean = false,
    val providerId: String = "GDELT"
)

sealed class NewsUiState {
    object Idle : NewsUiState()
    object Loading : NewsUiState()
    data class Success(val articles: List<NewsArticle>, val isOfflineFallback: Boolean = false) : NewsUiState()
    data class Empty(val message: String) : NewsUiState()
    data class Error(val errorMessage: String, val cachedArticles: List<NewsArticle>? = null) : NewsUiState()
}

object NewsUtils {
    fun parseDate(rawDateStr: String?): Pair<Long, String> {
        if (rawDateStr.isNullOrBlank()) {
            val now = System.currentTimeMillis()
            return Pair(now, formatRelativeTime(now))
        }

        val formats = listOf(
            "yyyyMMdd'T'HHmmss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "EEE, dd MMM yyyy HH:mm:ss Z"
        )

        for (fmtStr in formats) {
            try {
                val fmt = SimpleDateFormat(fmtStr, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val d = fmt.parse(rawDateStr)
                if (d != null) {
                    return Pair(d.time, formatRelativeTime(d.time))
                }
            } catch (_: Exception) {}
        }

        val fallback = System.currentTimeMillis()
        return Pair(fallback, formatRelativeTime(fallback))
    }

    fun formatRelativeTime(timeMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = (now - timeMillis).coerceAtLeast(0)
        val minutes = diff / (1000 * 60)
        val hours = minutes / 60
        val days = hours / 24

        return when {
            minutes < 2 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> {
                val sdf = SimpleDateFormat("MMM d, yyyy", Locale.US)
                sdf.format(Date(timeMillis))
            }
        }
    }

    fun extractDomain(rawUrl: String): String {
        return try {
            val uri = URI(rawUrl)
            val host = uri.host ?: return "Web"
            host.removePrefix("www.")
        } catch (_: Exception) {
            "Web"
        }
    }

    fun detectContentType(title: String, description: String): NewsContentType {
        val text = "$title $description".lowercase(Locale.US)
        return when {
            text.contains("forecast") || text.contains("technical analysis") || text.contains("target") || text.contains("outlook") || text.contains("resistance") || text.contains("support") -> NewsContentType.MARKET_ANALYSIS
            text.contains("central bank") || text.contains("reserves") || text.contains("pboc") || text.contains("rbi") || text.contains("bullion purchase") -> NewsContentType.CENTRAL_BANK
            text.contains("mining") || text.contains("mine") || text.contains("ounces produced") || text.contains("barrick") || text.contains("newmont") || text.contains("jewellery demand") -> NewsContentType.MINING_INDUSTRY
            else -> NewsContentType.NEWS_REPORTING
        }
    }

    fun normalizeTitle(title: String): String {
        return title.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9 ]"), "")
    }
}
