package com.example.data.news

import com.example.data.local.NewsArticleEntity
import com.example.data.local.NewsDao
import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.NewsContentType
import com.example.data.model.NewsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NewsRepository(
    private val newsDao: NewsDao,
    private val providers: Map<String, NewsProvider>
) {
    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Idle)
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    companion object {
        private const val CACHE_VALIDITY_DURATION_MS = 15 * 60 * 1000L // 15 minutes
    }

    suspend fun getNews(
        category: NewsCategory,
        selectedProviderId: String,
        customApiKey: String? = null,
        forceRefresh: Boolean = false
    ) {
        val lastCachedTime = newsDao.getLastCacheTimeForCategory(category.id) ?: 0L
        val isCacheFresh = (System.currentTimeMillis() - lastCachedTime) < CACHE_VALIDITY_DURATION_MS

        if (!forceRefresh && isCacheFresh) {
            val cachedEntities = newsDao.getArticlesByCategory(category.id)
            if (cachedEntities.isNotEmpty()) {
                _uiState.value = NewsUiState.Success(
                    articles = cachedEntities.map { it.toDomain(isCached = false) },
                    isOfflineFallback = false
                )
                return
            }
        }

        // Needs network fetch
        _isRefreshing.value = true
        if (_uiState.value !is NewsUiState.Success) {
            _uiState.value = NewsUiState.Loading
        }

        val primaryProvider = providers[selectedProviderId] ?: providers["GOOGLE_NEWS"] ?: run {
            _isRefreshing.value = false
            _uiState.value = NewsUiState.Error("No valid news provider found.")
            return
        }

        var result = primaryProvider.fetchNews(category, customApiKey)

        // If primary provider fails or returns no articles (e.g. GDELT downtime), transparently try GOOGLE_NEWS
        if ((result is NewsResult.Error || (result is NewsResult.Success && result.articles.isEmpty())) && selectedProviderId != "GOOGLE_NEWS") {
            val fallbackProvider = providers["GOOGLE_NEWS"]
            if (fallbackProvider != null) {
                val fallbackResult = fallbackProvider.fetchNews(category, customApiKey)
                if (fallbackResult is NewsResult.Success && fallbackResult.articles.isNotEmpty()) {
                    result = fallbackResult
                }
            }
        }

        when (result) {
            is NewsResult.Success -> {
                if (result.articles.isNotEmpty()) {
                    // Cache in Room
                    val entities = result.articles.map { it.toEntity(category) }
                    newsDao.deleteArticlesByCategory(category.id)
                    newsDao.insertArticles(entities)
                    _uiState.value = NewsUiState.Success(
                        articles = result.articles,
                        isOfflineFallback = false
                    )
                } else {
                    // Check if local cache has anything
                    val cachedEntities = newsDao.getArticlesByCategory(category.id)
                    if (cachedEntities.isNotEmpty()) {
                        _uiState.value = NewsUiState.Success(
                            articles = cachedEntities.map { it.toDomain(isCached = true) },
                            isOfflineFallback = true
                        )
                    } else {
                        _uiState.value = NewsUiState.Empty("No articles found for this topic right now.")
                    }
                }
            }
            is NewsResult.Error -> {
                // Fallback to Room cached articles
                val cachedEntities = newsDao.getArticlesByCategory(category.id)
                if (cachedEntities.isNotEmpty()) {
                    val cachedArticles = cachedEntities.map { it.toDomain(isCached = true) }
                    _uiState.value = NewsUiState.Error(
                        errorMessage = result.message,
                        cachedArticles = cachedArticles
                    )
                } else {
                    _uiState.value = NewsUiState.Error(
                        errorMessage = result.message,
                        cachedArticles = null
                    )
                }
            }
        }

        _isRefreshing.value = false
    }

    private fun NewsArticle.toEntity(cat: NewsCategory): NewsArticleEntity {
        return NewsArticleEntity(
            url = url,
            title = title,
            sourceDomain = sourceDomain,
            sourceName = sourceName,
            publishedTimeMillis = publishedTimeMillis,
            publishedDateFormatted = publishedDateFormatted,
            description = description,
            imageUrl = imageUrl,
            categoryId = cat.id,
            contentType = contentType.name,
            providerId = providerId,
            cachedAtMillis = System.currentTimeMillis()
        )
    }

    private fun NewsArticleEntity.toDomain(isCached: Boolean): NewsArticle {
        val cat = NewsCategory.values().find { it.id == categoryId } ?: NewsCategory.LATEST
        val type = try {
            NewsContentType.valueOf(contentType)
        } catch (_: Exception) {
            NewsContentType.NEWS_REPORTING
        }
        return NewsArticle(
            url = url,
            title = title,
            sourceDomain = sourceDomain,
            sourceName = sourceName,
            publishedTimeMillis = publishedTimeMillis,
            publishedDateFormatted = publishedDateFormatted,
            description = description,
            imageUrl = imageUrl,
            category = cat,
            contentType = type,
            isCached = isCached,
            providerId = providerId
        )
    }
}
