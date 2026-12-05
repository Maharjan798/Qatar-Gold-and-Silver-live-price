package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GoldApiResponseDto(
    @field:Json(name = "timestamp") val timestamp: Long? = null,
    @field:Json(name = "metal") val metal: String? = null,
    @field:Json(name = "currency") val currency: String? = null,
    @field:Json(name = "price") val price: Double? = null,
    @field:Json(name = "prev_close_price") val prevClosePrice: Double? = null,
    @field:Json(name = "open_price") val openPrice: Double? = null,
    @field:Json(name = "low_price") val lowPrice: Double? = null,
    @field:Json(name = "high_price") val highPrice: Double? = null,
    @field:Json(name = "ch") val ch: Double? = null,
    @field:Json(name = "chp") val chp: Double? = null,
    @field:Json(name = "price_gram_24k") val priceGram24k: Double? = null,
    @field:Json(name = "price_gram_22k") val priceGram22k: Double? = null,
    @field:Json(name = "price_gram_21k") val priceGram21k: Double? = null,
    @field:Json(name = "price_gram_18k") val priceGram18k: Double? = null
)

@JsonClass(generateAdapter = true)
data class GoldApiComQuoteDto(
    @field:Json(name = "name") val name: String? = null,
    @field:Json(name = "price") val price: Double? = null,
    @field:Json(name = "symbol") val symbol: String? = null,
    @field:Json(name = "currency") val currency: String? = null,
    @field:Json(name = "updatedAt") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class MetalsDevResponseDto(
    @field:Json(name = "status") val status: String? = null,
    @field:Json(name = "currency") val currency: String? = null,
    @field:Json(name = "unit") val unit: String? = null,
    @field:Json(name = "metals") val metals: Map<String, Double>? = null,
    @field:Json(name = "timestamps") val timestamps: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class FxExchangeResponseDto(
    @field:Json(name = "result") val result: String? = null,
    @field:Json(name = "base_code") val baseCode: String? = null,
    @field:Json(name = "rates") val rates: Map<String, Double>? = null
)

@JsonClass(generateAdapter = true)
data class GdeltResponseDto(
    @field:Json(name = "articles") val articles: List<GdeltArticleDto>? = null
)

@JsonClass(generateAdapter = true)
data class GdeltArticleDto(
    @field:Json(name = "url") val url: String? = null,
    @field:Json(name = "url_mobile") val urlMobile: String? = null,
    @field:Json(name = "title") val title: String? = null,
    @field:Json(name = "seendate") val seendate: String? = null,
    @field:Json(name = "socialimage") val socialimage: String? = null,
    @field:Json(name = "domain") val domain: String? = null,
    @field:Json(name = "language") val language: String? = null,
    @field:Json(name = "sourcecountry") val sourcecountry: String? = null
)

@JsonClass(generateAdapter = true)
data class GNewsResponseDto(
    @field:Json(name = "totalArticles") val totalArticles: Int? = null,
    @field:Json(name = "articles") val articles: List<GNewsArticleDto>? = null
)

@JsonClass(generateAdapter = true)
data class GNewsArticleDto(
    @field:Json(name = "title") val title: String? = null,
    @field:Json(name = "description") val description: String? = null,
    @field:Json(name = "content") val content: String? = null,
    @field:Json(name = "url") val url: String? = null,
    @field:Json(name = "image") val image: String? = null,
    @field:Json(name = "publishedAt") val publishedAt: String? = null,
    @field:Json(name = "source") val source: GNewsSourceDto? = null
)

@JsonClass(generateAdapter = true)
data class GNewsSourceDto(
    @field:Json(name = "name") val name: String? = null,
    @field:Json(name = "url") val url: String? = null
)

@JsonClass(generateAdapter = true)
data class GoogleNewsRssResponseDto(
    @field:Json(name = "status") val status: String? = null,
    @field:Json(name = "items") val items: List<GoogleNewsRssItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class GoogleNewsRssItemDto(
    @field:Json(name = "title") val title: String? = null,
    @field:Json(name = "pubDate") val pubDate: String? = null,
    @field:Json(name = "link") val link: String? = null,
    @field:Json(name = "guid") val guid: String? = null,
    @field:Json(name = "author") val author: String? = null,
    @field:Json(name = "thumbnail") val thumbnail: String? = null,
    @field:Json(name = "description") val description: String? = null,
    @field:Json(name = "content") val content: String? = null
)
