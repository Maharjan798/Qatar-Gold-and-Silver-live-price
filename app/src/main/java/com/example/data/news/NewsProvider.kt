package com.example.data.news

import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory

sealed class NewsResult {
    data class Success(val articles: List<NewsArticle>) : NewsResult()
    data class Error(val message: String, val isRateLimit: Boolean = false) : NewsResult()
}

interface NewsProvider {
    val providerId: String
    val providerDisplayName: String
    val requiresApiKey: Boolean

    suspend fun fetchNews(category: NewsCategory, apiKey: String? = null): NewsResult
}
