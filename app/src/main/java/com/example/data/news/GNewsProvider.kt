package com.example.data.news

import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.NewsUtils
import com.example.data.remote.GNewsApiService

class GNewsProvider(
    private val gnewsApi: GNewsApiService
) : NewsProvider {

    override val providerId: String = "GNEWS"
    override val providerDisplayName: String = "GNews.io (Licensed Commercial)"
    override val requiresApiKey: Boolean = true

    override suspend fun fetchNews(category: NewsCategory, apiKey: String?): NewsResult {
        if (apiKey.isNullOrBlank()) {
            return NewsResult.Error("GNews API token is required. Please enter your API token in Settings or switch to GDELT zero-cost provider.")
        }

        try {
            val response = gnewsApi.searchArticles(
                query = category.queryKeywords,
                lang = "en",
                max = 20,
                apiKey = apiKey
            )

            if (!response.isSuccessful) {
                val code = response.code()
                return if (code == 429) {
                    NewsResult.Error("GNews plan request quota exceeded. Showing cached articles.", isRateLimit = true)
                } else if (code == 401 || code == 403) {
                    NewsResult.Error("Invalid GNews API token. Please verify your token in Settings.")
                } else {
                    NewsResult.Error("GNews API error: HTTP $code")
                }
            }

            val body = response.body()
            val dtos = body?.articles ?: emptyList()
            if (dtos.isEmpty()) {
                return NewsResult.Success(emptyList())
            }

            val seenUrls = mutableSetOf<String>()
            val seenTitles = mutableSetOf<String>()
            val articles = mutableListOf<NewsArticle>()

            for (dto in dtos) {
                val rawUrl = dto.url ?: continue
                val cleanUrl = rawUrl.trim()
                if (cleanUrl.isBlank() || seenUrls.contains(cleanUrl)) continue

                val rawTitle = dto.title ?: continue
                val cleanTitle = rawTitle.trim()
                if (cleanTitle.length < 5) continue

                val normTitle = NewsUtils.normalizeTitle(cleanTitle)
                if (seenTitles.contains(normTitle)) continue

                val (timeMillis, dateFormatted) = NewsUtils.parseDate(dto.publishedAt)
                val domain = NewsUtils.extractDomain(cleanUrl)
                val sourceName = dto.source?.name?.takeIf { it.isNotBlank() } ?: domain
                val description = dto.description?.takeIf { it.isNotBlank() } ?: "Read original reporting at $sourceName"
                val contentType = NewsUtils.detectContentType(cleanTitle, description)

                seenUrls.add(cleanUrl)
                seenTitles.add(normTitle)

                articles.add(
                    NewsArticle(
                        url = cleanUrl,
                        title = cleanTitle,
                        sourceDomain = domain,
                        sourceName = sourceName,
                        publishedTimeMillis = timeMillis,
                        publishedDateFormatted = dateFormatted,
                        description = description,
                        imageUrl = dto.image?.takeIf { it.isNotBlank() && it.startsWith("http") },
                        category = category,
                        contentType = contentType,
                        isCached = false,
                        providerId = providerId
                    )
                )
            }

            articles.sortByDescending { it.publishedTimeMillis }
            return NewsResult.Success(articles)
        } catch (e: Exception) {
            return NewsResult.Error(e.message ?: "Failed to reach GNews service")
        }
    }
}
