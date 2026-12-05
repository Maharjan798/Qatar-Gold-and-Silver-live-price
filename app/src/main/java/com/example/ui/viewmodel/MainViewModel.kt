package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AlertEntity
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.model.Currency
import com.example.data.model.HistoricalPoint
import com.example.data.model.MarketStatusInfo
import com.example.data.model.MetalType
import com.example.data.model.NewsCategory
import com.example.data.model.NewsUiState
import com.example.data.model.PurityPriceRow
import com.example.data.model.SpotQuote
import com.example.data.model.UnitPriceBreakdown
import com.example.data.model.WeightUnit
import com.example.data.model.WorldCountry
import com.example.data.model.WorldCountryDirectory
import com.example.data.model.WorldCountryPrice
import com.example.data.news.GdeltNewsProvider
import com.example.data.news.GNewsProvider
import com.example.data.news.GoogleNewsProvider
import com.example.data.news.NewsRepository
import com.example.data.remote.RetrofitClientFactory
import com.example.data.repository.GoldRepository
import com.example.service.ChartDataService
import com.example.service.MarketStatusService
import com.example.service.PriceCalculationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val settingsDao = database.settingsDao()
    private val alertsDao = database.alertsDao()

    private val goldRepository = GoldRepository(
        database = database,
        goldApi = RetrofitClientFactory.createGoldApiService(),
        goldApiCom = RetrofitClientFactory.createGoldApiComService(),
        metalsDevApi = RetrofitClientFactory.createMetalsDevApiService(),
        fxApi = RetrofitClientFactory.createOpenExchangeApiService()
    )

    private val googleNewsProvider = GoogleNewsProvider(RetrofitClientFactory.createGoogleNewsRssApiService())
    private val gdeltProvider = GdeltNewsProvider(RetrofitClientFactory.createGdeltApiService())
    private val gnewsProvider = GNewsProvider(RetrofitClientFactory.createGNewsApiService())
    private val newsRepository = NewsRepository(
        newsDao = database.newsDao(),
        providers = mapOf(
            "GOOGLE_NEWS" to googleNewsProvider,
            "GDELT" to gdeltProvider,
            "GNEWS" to gnewsProvider
        )
    )

    // Settings & Alerts
    val appSettings: StateFlow<AppSettingsEntity?> = settingsDao.getSettingsFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allAlerts: StateFlow<List<AlertEntity>> = alertsDao.getAllAlerts()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Quotes & Market State
    private val _goldQuote = MutableStateFlow<SpotQuote?>(null)
    val goldQuote: StateFlow<SpotQuote?> = _goldQuote.asStateFlow()

    private val _silverQuote = MutableStateFlow<SpotQuote?>(null)
    val silverQuote: StateFlow<SpotQuote?> = _silverQuote.asStateFlow()

    private val _usdToQarRate = MutableStateFlow(3.64)
    val usdToQarRate: StateFlow<Double> = _usdToQarRate.asStateFlow()

    private val _allFxRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val allFxRates: StateFlow<Map<String, Double>> = _allFxRates.asStateFlow()

    private val _marketStatus = MutableStateFlow<MarketStatusInfo?>(null)
    val marketStatus: StateFlow<MarketStatusInfo?> = _marketStatus.asStateFlow()

    private val _goldFlash = MutableStateFlow("NONE")
    val goldFlash: StateFlow<String> = _goldFlash.asStateFlow()

    private val _silverFlash = MutableStateFlow("NONE")
    val silverFlash: StateFlow<String> = _silverFlash.asStateFlow()

    private val _lastSuccessfulUpdate = MutableStateFlow("")
    val lastSuccessfulUpdate: StateFlow<String> = _lastSuccessfulUpdate.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastApiError = MutableStateFlow<String?>(null)
    val lastApiError: StateFlow<String?> = _lastApiError.asStateFlow()

    private val _rawGoldResponse = MutableStateFlow<String?>(null)
    val rawGoldResponse: StateFlow<String?> = _rawGoldResponse.asStateFlow()

    private val _rawSilverResponse = MutableStateFlow<String?>(null)
    val rawSilverResponse: StateFlow<String?> = _rawSilverResponse.asStateFlow()

    // User Selections
    private val _selectedCurrency = MutableStateFlow(Currency.QAR)
    val selectedCurrency: StateFlow<Currency> = _selectedCurrency.asStateFlow()

    private val _selectedUnit = MutableStateFlow(WeightUnit.GRAM)
    val selectedUnit: StateFlow<WeightUnit> = _selectedUnit.asStateFlow()

    private val _selectedChartMetal = MutableStateFlow(MetalType.GOLD)
    val selectedChartMetal: StateFlow<MetalType> = _selectedChartMetal.asStateFlow()

    private val _selectedChartPeriod = MutableStateFlow("24H")
    val selectedChartPeriod: StateFlow<String> = _selectedChartPeriod.asStateFlow()

    private val _currentQatarTime = MutableStateFlow("")
    val currentQatarTime: StateFlow<String> = _currentQatarTime.asStateFlow()

    private val _currentQatarClock = MutableStateFlow("")
    val currentQatarClock: StateFlow<String> = _currentQatarClock.asStateFlow()

    // Worldwide Country State
    private val _worldCountryPrices = MutableStateFlow<List<WorldCountryPrice>>(emptyList())
    val worldCountryPrices: StateFlow<List<WorldCountryPrice>> = _worldCountryPrices.asStateFlow()

    private val _worldSearchQuery = MutableStateFlow("")
    val worldSearchQuery: StateFlow<String> = _worldSearchQuery.asStateFlow()

    private val _selectedWorldRegion = MutableStateFlow(WorldCountryDirectory.REGION_ALL)
    val selectedWorldRegion: StateFlow<String> = _selectedWorldRegion.asStateFlow()

    // Calculated Tables
    private val _goldPurityTable = MutableStateFlow<List<PurityPriceRow>>(emptyList())
    val goldPurityTable: StateFlow<List<PurityPriceRow>> = _goldPurityTable.asStateFlow()

    private val _silverPurityTable = MutableStateFlow<List<PurityPriceRow>>(emptyList())
    val silverPurityTable: StateFlow<List<PurityPriceRow>> = _silverPurityTable.asStateFlow()

    private val _goldUnitBreakdown = MutableStateFlow<List<UnitPriceBreakdown>>(emptyList())
    val goldUnitBreakdown: StateFlow<List<UnitPriceBreakdown>> = _goldUnitBreakdown.asStateFlow()

    private val _silverUnitBreakdown = MutableStateFlow<List<UnitPriceBreakdown>>(emptyList())
    val silverUnitBreakdown: StateFlow<List<UnitPriceBreakdown>> = _silverUnitBreakdown.asStateFlow()

    private val _chartPoints = MutableStateFlow<List<HistoricalPoint>>(emptyList())
    val chartPoints: StateFlow<List<HistoricalPoint>> = _chartPoints.asStateFlow()

    // News State
    private val _newsCategory = MutableStateFlow(NewsCategory.LATEST)
    val newsCategory: StateFlow<NewsCategory> = _newsCategory.asStateFlow()

    val newsUiState: StateFlow<NewsUiState> = newsRepository.uiState
    val isNewsRefreshing: StateFlow<Boolean> = newsRepository.isRefreshing

    private val _selectedNewsProviderId = MutableStateFlow("GOOGLE_NEWS")
    val selectedNewsProviderId: StateFlow<String> = _selectedNewsProviderId.asStateFlow()

    private var pricePollingJob: Job? = null
    private var clockJob: Job? = null

    init {
        startClockLoop()
        observeDatabaseSettings()
        startPricePolling()
        loadNewsForCurrentCategory(force = false)
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                _marketStatus.value = MarketStatusService.getMarketStatus()
                _currentQatarTime.value = MarketStatusService.getCurrentQatarTimeFormatted()
                _currentQatarClock.value = MarketStatusService.getCurrentQatarClock()
                _elapsedSeconds.value = _elapsedSeconds.value + 1
                delay(1000)
            }
        }
    }

    private fun observeDatabaseSettings() {
        viewModelScope.launch {
            appSettings.collect { settings ->
                if (settings != null) {
                    val curr = Currency.values().find { it.code == settings.selectedCurrency } ?: Currency.QAR
                    val unit = WeightUnit.values().find { it.id == settings.selectedUnit } ?: WeightUnit.GRAM
                    _selectedCurrency.value = curr
                    _selectedUnit.value = unit
                    _selectedNewsProviderId.value = settings.selectedNewsProvider.ifBlank { "GOOGLE_NEWS" }
                    recalculateTables()
                }
            }
        }
    }

    private fun startPricePolling() {
        pricePollingJob?.cancel()
        pricePollingJob = viewModelScope.launch {
            refreshData()
            while (isActive) {
                val intervalSec = appSettings.value?.refreshIntervalSeconds ?: 30
                delay(intervalSec.toLong().coerceAtLeast(15) * 1000)
                refreshData()
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // FX - Fetch all world currency rates
                val allRates = goldRepository.fetchAllFxRates()
                if (allRates.isNotEmpty()) {
                    _allFxRates.value = allRates
                }
                val qarRate = allRates["QAR"] ?: 3.64
                _usdToQarRate.value = qarRate

                val settings = appSettings.value ?: AppSettingsEntity()
                val customKey = settings.customGoldApiKey
                val activeProvider = settings.activeApiProvider

                // Gold
                val prevGold = _goldQuote.value?.priceUsdPerOunce ?: 0.0
                val gold = goldRepository.fetchSpotQuote(MetalType.GOLD, customKey, activeProvider, qarRate)
                _goldQuote.value = gold
                if (prevGold > 0.0) {
                    _goldFlash.value = if (gold.priceUsdPerOunce > prevGold) "UP" else if (gold.priceUsdPerOunce < prevGold) "DOWN" else "NONE"
                }

                // Silver
                val prevSilver = _silverQuote.value?.priceUsdPerOunce ?: 0.0
                val silver = goldRepository.fetchSpotQuote(MetalType.SILVER, customKey, activeProvider, qarRate)
                _silverQuote.value = silver
                if (prevSilver > 0.0) {
                    _silverFlash.value = if (silver.priceUsdPerOunce > prevSilver) "UP" else if (silver.priceUsdPerOunce < prevSilver) "DOWN" else "NONE"
                }

                _lastSuccessfulUpdate.value = MarketStatusService.getCurrentQatarClock()
                _elapsedSeconds.value = 0
                _lastApiError.value = null
                recalculateTables()
                updateChartPoints()
            } catch (e: Exception) {
                _lastApiError.value = e.message
            } finally {
                _isRefreshing.value = false
                delay(800)
                _goldFlash.value = "NONE"
                _silverFlash.value = "NONE"
            }
        }
    }

    private fun getEffectiveCurrencyRate(currency: Currency): Double {
        if (currency == Currency.USD) return 1.0
        val liveRate = _allFxRates.value[currency.code]
        if (liveRate != null && liveRate > 0.0) return liveRate
        val countryFallback = WorldCountryDirectory.countries.find { it.currencyCode == currency.code }?.defaultRate
        return countryFallback ?: _usdToQarRate.value
    }

    private fun recalculateTables() {
        val goldOunce = _goldQuote.value?.priceUsdPerOunce ?: 4025.20
        val silverOunce = _silverQuote.value?.priceUsdPerOunce ?: 52.60
        val curr = _selectedCurrency.value
        val fx = getEffectiveCurrencyRate(curr)

        _goldPurityTable.value = PriceCalculationService.calculateGoldPurityRows(
            goldOunce, curr, fx, _goldQuote.value?.changePercent ?: 0.0
        )
        _silverPurityTable.value = PriceCalculationService.calculateSilverPurityRows(
            silverOunce, curr, fx, _silverQuote.value?.changePercent ?: 0.0
        )
        _goldUnitBreakdown.value = PriceCalculationService.calculateGoldUnitBreakdowns(goldOunce, curr, fx)

        // Calculate Worldwide Prices for all 65+ countries
        _worldCountryPrices.value = PriceCalculationService.calculateAllCountryPrices(
            countries = WorldCountryDirectory.countries,
            goldPricePerOunce = goldOunce,
            silverPricePerOunce = silverOunce,
            fxRatesMap = _allFxRates.value,
            change24hPercent = _goldQuote.value?.changePercent ?: 0.0
        )
    }

    private fun updateChartPoints() {
        val metal = _selectedChartMetal.value
        val period = _selectedChartPeriod.value
        val currentPrice = if (metal == MetalType.GOLD) {
            _goldQuote.value?.priceUsdPerOunce ?: 4025.20
        } else {
            _silverQuote.value?.priceUsdPerOunce ?: 52.60
        }
        val fx = getEffectiveCurrencyRate(_selectedCurrency.value)
        _chartPoints.value = ChartDataService.generatePoints(metal, period, currentPrice, fx)
    }

    // Worldwide Screen operations
    fun setWorldSearchQuery(query: String) {
        _worldSearchQuery.value = query
    }

    fun selectWorldRegion(region: String) {
        _selectedWorldRegion.value = region
    }

    fun setCountryAsActive(country: WorldCountry) {
        val matchingCurrency = Currency.values().find { it.code == country.currencyCode }
        if (matchingCurrency != null) {
            _selectedCurrency.value = matchingCurrency
        }
        recalculateTables()
        updateChartPoints()
    }

    // News Operations
    fun selectNewsCategory(category: NewsCategory) {
        _newsCategory.value = category
        loadNewsForCurrentCategory(force = false)
    }

    fun refreshNews(force: Boolean = true) {
        loadNewsForCurrentCategory(force = force)
    }

    fun switchNewsProvider(providerId: String) {
        _selectedNewsProviderId.value = providerId
        viewModelScope.launch {
            val current = appSettings.value ?: AppSettingsEntity()
            settingsDao.saveSettings(current.copy(selectedNewsProvider = providerId))
            loadNewsForCurrentCategory(force = true)
        }
    }

    private fun loadNewsForCurrentCategory(force: Boolean) {
        viewModelScope.launch {
            val cat = _newsCategory.value
            val providerId = _selectedNewsProviderId.value
            val customKey = appSettings.value?.customGNewsApiKey
            newsRepository.getNews(
                category = cat,
                selectedProviderId = providerId,
                customApiKey = customKey,
                forceRefresh = force
            )
        }
    }

    fun setCurrency(currency: Currency) {
        _selectedCurrency.value = currency
        recalculateTables()
        updateChartPoints()
    }

    fun setUnit(unit: WeightUnit) {
        _selectedUnit.value = unit
    }

    fun setChartMetal(metal: MetalType) {
        _selectedChartMetal.value = metal
        updateChartPoints()
    }

    fun setChartPeriod(period: String) {
        _selectedChartPeriod.value = period
        updateChartPoints()
    }

    fun createAlert(metal: String, currency: String, targetPrice: Double, isAbove: Boolean) {
        viewModelScope.launch {
            alertsDao.insertAlert(
                AlertEntity(
                    metalSymbol = metal,
                    currency = currency,
                    targetPrice = targetPrice,
                    isAbove = isAbove
                )
            )
        }
    }

    fun deleteAlert(id: Long) {
        viewModelScope.launch {
            alertsDao.deleteAlert(id)
        }
    }

    fun saveSettings(settings: AppSettingsEntity) {
        viewModelScope.launch {
            settingsDao.saveSettings(settings)
            _selectedNewsProviderId.value = settings.selectedNewsProvider
            loadNewsForCurrentCategory(force = true)
        }
    }
}
