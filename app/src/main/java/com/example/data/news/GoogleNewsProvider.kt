package com.example.data.news

import com.example.data.model.NewsArticle
import com.example.data.model.NewsCategory
import com.example.data.model.NewsUtils
import com.example.data.remote.GoogleNewsRssApiService
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class GoogleNewsProvider(
    private val rssApi: GoogleNewsRssApiService
) : NewsProvider {

    override val providerId: String = "GOOGLE_NEWS"
    override val providerDisplayName: String = "Google News Live (Worldwide)"
    override val requiresApiKey: Boolean = false

    override suspend fun fetchNews(category: NewsCategory, apiKey: String?): NewsResult {
        return try {
            val queryParam = when (category) {
                NewsCategory.LATEST -> "gold price OR bullion OR precious metals when:7d"
                NewsCategory.FORECASTS -> "gold price forecast OR gold technical analysis OR XAU/USD target when:7d"
                NewsCategory.CENTRAL_BANKS -> "central bank gold reserves OR central bank bullion purchase when:14d"
                NewsCategory.MACRO -> "gold inflation OR gold Federal Reserve interest rates OR gold US dollar when:7d"
                NewsCategory.MINING -> "gold mining OR gold jewelry demand OR World Gold Council demand when:14d"
                NewsCategory.BREAKING -> "breaking gold price OR gold market rally OR precious metals alert when:3d"
            }

            val encodedQuery = URLEncoder.encode(queryParam, StandardCharsets.UTF_8.name())
            val targetRssUrl = "https://news.google.com/rss/search?q=$encodedQuery&hl=en-US&gl=US&ceid=US:en"

            val response = rssApi.getRssFeed(targetRssUrl)
            if (!response.isSuccessful) {
                return NewsResult.Error("News service HTTP ${response.code()}")
            }

            val body = response.body()
            val items = body?.items ?: emptyList()
            if (items.isEmpty()) {
                return NewsResult.Success(emptyList())
            }

            val seenUrls = mutableSetOf<String>()
            val seenTitles = mutableSetOf<String>()
            val articles = mutableListOf<NewsArticle>()

            for (item in items) {
                val rawLink = item.link ?: continue
                val cleanUrl = rawLink.trim()
                if (cleanUrl.isBlank() || seenUrls.contains(cleanUrl)) continue

                val rawTitle = item.title ?: continue
                val cleanTitle = cleanHtml(rawTitle).trim()
                if (cleanTitle.length < 5) continue

                val normTitle = NewsUtils.normalizeTitle(cleanTitle)
                if (seenTitles.contains(normTitle)) continue

                // Extract source name from title (e.g., "Gold is soaring - thenational.co.za" -> "thenational.co.za")
                val sourceFromTitle = if (cleanTitle.contains(" - ")) {
                    cleanTitle.substringAfterLast(" - ").trim()
                } else {
                    item.author?.takeIf { it.isNotBlank() } ?: "Financial News"
                }

                val titleWithoutSource = if (cleanTitle.contains(" - ")) {
                    cleanTitle.substringBeforeLast(" - ").trim()
                } else {
                    cleanTitle
                }

                val (timeMillis, dateFormatted) = NewsUtils.parseDate(item.pubDate)
                val domain = NewsUtils.extractDomain(cleanUrl).ifBlank { sourceFromTitle }
                val contentType = NewsUtils.detectContentType(cleanTitle, item.description ?: "")

                val cleanDescription = cleanHtml(item.description ?: item.content ?: "")

                seenUrls.add(cleanUrl)
                seenTitles.add(normTitle)

                articles.add(
                    NewsArticle(
                        url = cleanUrl,
                        title = titleWithoutSource,
                        sourceDomain = domain,
                        sourceName = sourceFromTitle,
                        publishedTimeMillis = timeMillis,
                        publishedDateFormatted = dateFormatted,
                        description = cleanDescription.ifBlank { "Real-time coverage from $sourceFromTitle on gold markets and precious metals." },
                        imageUrl = item.thumbnail?.takeIf { it.isNotBlank() && it.startsWith("http") },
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
            NewsResult.Error(e.message ?: "Failed to fetch Google News")
        }
    }

    private fun cleanHtml(text: String): String {
        return text
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
