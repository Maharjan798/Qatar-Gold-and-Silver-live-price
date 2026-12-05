package com.example.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface GoldApiService {
    @GET("api/{symbol}/{currency}")
    suspend fun getSpotPrice(
        @Path("symbol") symbol: String,
        @Path("currency") currency: String,
        @Header("x-access-token") apiKey: String
    ): Response<GoldApiResponseDto>
}

interface GoldApiComService {
    @GET("price/{symbol}")
    suspend fun getPrice(
        @Path("symbol") symbol: String
    ): Response<GoldApiComQuoteDto>
}

interface MetalsDevApiService {
    @GET("v1/latest")
    suspend fun getLatestMetals(
        @Query("api_key") apiKey: String,
        @Query("currency") currency: String = "USD",
        @Query("unit") unit: String = "toz"
    ): Response<MetalsDevResponseDto>
}

interface OpenExchangeApiService {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(
        @Path("base") base: String = "USD"
    ): Response<FxExchangeResponseDto>
}

interface GdeltApiService {
    @GET("api/v2/doc/doc")
    suspend fun searchNews(
        @Query("query") query: String,
        @Query("mode") mode: String = "artlist",
        @Query("format") format: String = "json",
        @Query("maxrecords") maxRecords: Int = 30,
        @Query("sort") sort: String = "DateDesc"
    ): Response<GdeltResponseDto>
}

interface GNewsApiService {
    @GET("api/v4/search")
    suspend fun searchArticles(
        @Query("q") query: String,
        @Query("lang") lang: String = "en",
        @Query("max") max: Int = 20,
        @Query("token") apiKey: String
    ): Response<GNewsResponseDto>
}

interface GoogleNewsRssApiService {
    @GET("v1/api.json")
    suspend fun getRssFeed(
        @Query("rss_url") rssUrl: String
    ): Response<GoogleNewsRssResponseDto>
}
