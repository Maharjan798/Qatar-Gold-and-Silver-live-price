package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes_cache")
data class QuoteEntity(
    @PrimaryKey val metalSymbol: String,
    val priceUsdPerOunce: Double,
    val changeUsd: Double,
    val changePercent: Double,
    val highUsd: Double,
    val lowUsd: Double,
    val openUsd: Double,
    val timestampSeconds: Long,
    val sourceName: String
)

@Entity(tableName = "price_history")
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metalSymbol: String,
    val timestampSeconds: Long,
    val priceUsd: Double,
    val priceQar: Double
)

@Entity(tableName = "user_alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metalSymbol: String,
    val targetPrice: Double,
    val currency: String,
    val isAbove: Boolean,
    val isTriggered: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val selectedCurrency: String = "QAR",
    val selectedUnit: String = "gram",
    val customGoldApiKey: String = "",
    val activeApiProvider: String = "AUTO",
    val usdToQarFixedRate: Double = 3.64,
    val refreshIntervalSeconds: Int = 30,
    val themeMode: String = "DARK",
    val selectedNewsProvider: String = "GOOGLE_NEWS",
    val customGNewsApiKey: String = ""
)

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey val url: String,
    val title: String,
    val sourceDomain: String,
    val sourceName: String,
    val publishedTimeMillis: Long,
    val publishedDateFormatted: String,
    val description: String,
    val imageUrl: String?,
    val categoryId: String,
    val contentType: String,
    val providerId: String,
    val cachedAtMillis: Long = System.currentTimeMillis()
)
