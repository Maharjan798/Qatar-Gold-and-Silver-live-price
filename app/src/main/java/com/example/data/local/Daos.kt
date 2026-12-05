package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuotesDao {
    @Query("SELECT * FROM quotes_cache WHERE metalSymbol = :symbol LIMIT 1")
    suspend fun getQuote(symbol: String): QuoteEntity?

    @Query("SELECT * FROM quotes_cache")
    fun getAllQuotesFlow(): Flow<List<QuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteEntity)
}

@Dao
interface PriceHistoryDao {
    @Query("SELECT * FROM price_history WHERE metalSymbol = :symbol ORDER BY timestampSeconds ASC")
    fun getHistoryForMetal(symbol: String): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoint(point: PriceHistoryEntity)

    @Query("DELETE FROM price_history WHERE metalSymbol = :symbol AND timestampSeconds < :thresholdSeconds")
    suspend fun trimOldHistory(symbol: String, thresholdSeconds: Long)
}

@Dao
interface AlertsDao {
    @Query("SELECT * FROM user_alerts ORDER BY createdAtMillis DESC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    @Query("DELETE FROM user_alerts WHERE id = :id")
    suspend fun deleteAlert(id: Long)

    @Query("UPDATE user_alerts SET isTriggered = 1 WHERE id = :id")
    suspend fun markTriggered(id: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_articles WHERE categoryId = :categoryId ORDER BY publishedTimeMillis DESC")
    suspend fun getArticlesByCategory(categoryId: String): List<NewsArticleEntity>

    @Query("SELECT * FROM news_articles ORDER BY publishedTimeMillis DESC")
    suspend fun getAllArticles(): List<NewsArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<NewsArticleEntity>)

    @Query("DELETE FROM news_articles WHERE categoryId = :categoryId")
    suspend fun deleteArticlesByCategory(categoryId: String)

    @Query("DELETE FROM news_articles WHERE cachedAtMillis < :thresholdMillis")
    suspend fun pruneOldArticles(thresholdMillis: Long)

    @Query("SELECT MAX(cachedAtMillis) FROM news_articles WHERE categoryId = :categoryId")
    suspend fun getLastCacheTimeForCategory(categoryId: String): Long?
}
