package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object RetrofitClientFactory {

    private const val GOLD_API_BASE_URL = "https://www.goldapi.io/"
    private const val GOLD_API_COM_BASE_URL = "https://api.gold-api.com/"
    private const val METALS_DEV_BASE_URL = "https://api.metals.dev/"
    private const val OPEN_EXCHANGE_BASE_URL = "https://open.er-api.com/"
    private const val GDELT_BASE_URL = "https://api.gdeltproject.org/"
    private const val GNEWS_BASE_URL = "https://gnews.io/"
    private const val RSS2JSON_BASE_URL = "https://api.rss2json.com/"

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    fun createGoldApiService(): GoldApiService {
        return createRetrofit(GOLD_API_BASE_URL).create(GoldApiService::class.java)
    }

    fun createGoldApiComService(): GoldApiComService {
        return createRetrofit(GOLD_API_COM_BASE_URL).create(GoldApiComService::class.java)
    }

    fun createMetalsDevApiService(): MetalsDevApiService {
        return createRetrofit(METALS_DEV_BASE_URL).create(MetalsDevApiService::class.java)
    }

    fun createOpenExchangeApiService(): OpenExchangeApiService {
        return createRetrofit(OPEN_EXCHANGE_BASE_URL).create(OpenExchangeApiService::class.java)
    }

    fun createGdeltApiService(): GdeltApiService {
        return createRetrofit(GDELT_BASE_URL).create(GdeltApiService::class.java)
    }

    fun createGNewsApiService(): GNewsApiService {
        return createRetrofit(GNEWS_BASE_URL).create(GNewsApiService::class.java)
    }

    fun createGoogleNewsRssApiService(): GoogleNewsRssApiService {
        return createRetrofit(RSS2JSON_BASE_URL).create(GoogleNewsRssApiService::class.java)
    }
}
