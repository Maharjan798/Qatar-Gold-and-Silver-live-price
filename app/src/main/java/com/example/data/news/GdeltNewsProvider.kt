package com.example.data.news

import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.NewsUtils
import com.example.data.remote.GdeltApiService
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class GdeltNewsProvider(
    private val gdeltApi: GdeltApiService
) : NewsProvider {

    override val providerId: String = "GDELT"
    override val providerDisplayName: String = "GDELT Worldwide (Zero-Cost Live)"
    override val requiresApiKey: Boolean = false

    companion object {
        private val mutex = Mutex()
        private var lastRequestTimeMillis: Long = 0L
        private const val MIN_REQUEST_INTERVAL_MS = 5500L
    }

    override suspend fun fetchNews(category: NewsCategory, apiKey: String?): NewsResult {
        return mutex.withLock {
            val now = System.currentTimeMillis()
            val timeSinceLast = now - lastRequestTimeMillis
            if (timeSinceLast < MIN_REQUEST_INTERVAL_MS) {
                delay(MIN_REQUEST_INTERVAL_MS - timeSinceLast)
            }
            lastRequestTimeMillis = System.currentTimeMillis()

            try {
                val response = gdeltApi.searchNews(
                    query = category.queryKeywords,
                    mode = "artlist",
                    format = "json",
                    maxRecords = 30,
                    sort = "DateDesc"
                )

                if (!response.isSuccessful) {
                    val code = response.code()
                    return if (code == 429) {
                        NewsResult.Error("GDELT rate limit reached. Please wait a few seconds before refreshing.", isRateLimit = true)
                    } else {
                        NewsResult.Error("GDELT API error: HTTP $code")
                    }
                }

                val dtos = response.body()?.articles ?: emptyList()
                if (dtos.isEmpty()) {
                    return NewsResult.Success(emptyList())
                }

                val seenUrls = mutableSetOf<String>()
                val seenTitles = mutableSetOf<String>()
                val articles = mutableListOf<NewsArticle>()

                for (dto in dtos) {
                    val rawUrl = dto.url ?: dto.urlMobile ?: continue
                    val cleanUrl = rawUrl.trim()
                    if (cleanUrl.isBlank() || seenUrls.contains(cleanUrl)) continue

                    val rawTitle = dto.title ?: continue
                    val cleanTitle = rawTitle.trim()
                    if (cleanTitle.length < 5) continue

                    val normTitle = NewsUtils.normalizeTitle(cleanTitle)
                    if (seenTitles.contains(normTitle)) continue

                    val (timeMillis, dateFormatted) = NewsUtils.parseDate(dto.seendate)
                    val domain = if (!dto.domain.isNullOrBlank()) dto.domain else NewsUtils.extractDomain(cleanUrl)
                    val contentType = NewsUtils.detectContentType(cleanTitle, "")

                    seenUrls.add(cleanUrl)
                    seenTitles.add(normTitle)

                    articles.add(
                        NewsArticle(
                            url = cleanUrl,
                            title = cleanTitle,
                            sourceDomain = domain,
                            sourceName = domain.capitalizeWords(),
                            publishedTimeMillis = timeMillis,
                            publishedDateFormatted = dateFormatted,
                            description = "Coverage from $domain regarding precious metals, markets, and macroeconomic factors.",
                            imageUrl = dto.socialimage?.takeIf { it.isNotBlank() && it.startsWith("http") },
                            category = category,
                            contentType = contentType,
                            isCached = false,
                            providerId = providerId
                        )
                    )
                }

                articles.sortByDescending { it.publishedTimeMillis }
                NewsResult.Success(articles)
            } catch (e: Exception) {
                NewsResult.Error(e.message ?: "Failed to reach GDELT news service")
            }
        }
    }

    private fun String.capitalizeWords(): String {
        return split(".", "-", " ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
    }
}
