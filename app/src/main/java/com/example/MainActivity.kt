package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MetalType
import com.example.ui.components.MarketHeader
import com.example.ui.screens.GlobalNewsScreen
import com.example.ui.screens.GoldDashboardScreen
import com.example.ui.screens.LiveChartsScreen
import com.example.ui.screens.PriceAlertsScreen
import com.example.ui.screens.SilverDashboardScreen
import com.example.ui.screens.WorldwideScreen
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.QatarGoldTheme
import com.example.ui.theme.QatarMaroon
import com.example.ui.theme.SilverPrimary
import com.example.ui.viewmodel.MainViewModel

enum class AppNavDestination(val label: String, val testTag: String) {
    GOLD("Gold", "nav_gold"),
    SILVER("Silver", "nav_silver"),
    WORLD("World", "nav_world"),
    NEWS("News", "nav_news"),
    CHARTS("Charts", "nav_charts"),
    ALERTS("Alerts", "nav_alerts")
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (appSettings?.themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> true // default to sleek financial dark mode
            }

            QatarGoldTheme(darkTheme = isDarkTheme) {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf(AppNavDestination.GOLD) }

    // State Collection
    val goldQuote by viewModel.goldQuote.collectAsStateWithLifecycle()
    val silverQuote by viewModel.silverQuote.collectAsStateWithLifecycle()
    val usdToQarRate by viewModel.usdToQarRate.collectAsStateWithLifecycle()
    val marketStatus by viewModel.marketStatus.collectAsStateWithLifecycle()
    val goldFlash by viewModel.goldFlash.collectAsStateWithLifecycle()
    val silverFlash by viewModel.silverFlash.collectAsStateWithLifecycle()
    val lastSuccessfulUpdate by viewModel.lastSuccessfulUpdate.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val selectedCurrency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    val selectedUnit by viewModel.selectedUnit.collectAsStateWithLifecycle()
    val selectedChartMetal by viewModel.selectedChartMetal.collectAsStateWithLifecycle()
    val selectedChartPeriod by viewModel.selectedChartPeriod.collectAsStateWithLifecycle()
    val currentQatarTime by viewModel.currentQatarTime.collectAsStateWithLifecycle()
    val currentQatarClock by viewModel.currentQatarClock.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()

    val goldPurityTable by viewModel.goldPurityTable.collectAsStateWithLifecycle()
    val silverPurityTable by viewModel.silverPurityTable.collectAsStateWithLifecycle()
    val goldUnitBreakdown by viewModel.goldUnitBreakdown.collectAsStateWithLifecycle()
    val silverUnitBreakdown by viewModel.silverUnitBreakdown.collectAsStateWithLifecycle()
    val chartPoints by viewModel.chartPoints.collectAsStateWithLifecycle()
    val allAlerts by viewModel.allAlerts.collectAsStateWithLifecycle()

    // Worldwide State
    val worldCountryPrices by viewModel.worldCountryPrices.collectAsStateWithLifecycle()
    val worldSearchQuery by viewModel.worldSearchQuery.collectAsStateWithLifecycle()
    val selectedWorldRegion by viewModel.selectedWorldRegion.collectAsStateWithLifecycle()

    // News State
    val newsCategory by viewModel.newsCategory.collectAsStateWithLifecycle()
    val newsUiState by viewModel.newsUiState.collectAsStateWithLifecycle()
    val isNewsRefreshing by viewModel.isNewsRefreshing.collectAsStateWithLifecycle()

    // Back handling
    BackHandler(enabled = currentScreen != AppNavDestination.GOLD) {
        currentScreen = AppNavDestination.GOLD
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16)),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF070E1E),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottom_nav_bar")
            ) {
                val navItems = listOf(
                    Triple(AppNavDestination.GOLD, Icons.Default.MonetizationOn, "Gold"),
                    Triple(AppNavDestination.SILVER, Icons.Default.Circle, "Silver"),
                    Triple(AppNavDestination.WORLD, Icons.Default.Public, "World"),
                    Triple(AppNavDestination.NEWS, Icons.Default.Newspaper, "News"),
                    Triple(AppNavDestination.CHARTS, Icons.AutoMirrored.Filled.ShowChart, "Charts"),
                    Triple(AppNavDestination.ALERTS, Icons.Default.Notifications, "Alerts")
                )

                navItems.forEach { (destination, icon, label) ->
                    val isSelected = currentScreen == destination
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = destination },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (destination == AppNavDestination.SILVER) SilverPrimary else GoldPrimary,
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = Color(0xFF16203B)
                        ),
                        modifier = Modifier.testTag(destination.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF090D16))
        ) {
            if (currentScreen != AppNavDestination.NEWS && currentScreen != AppNavDestination.WORLD) {
                MarketHeader(
                    marketStatus = marketStatus,
                    selectedCurrency = selectedCurrency,
                    lastSuccessfulUpdate = lastSuccessfulUpdate,
                    elapsedSeconds = elapsedSeconds,
                    currentQatarTime = currentQatarTime,
                    currentQatarClock = currentQatarClock,
                    isRefreshing = isRefreshing,
                    onCurrencyToggle = { viewModel.setCurrency(it) },
                    onManualRefresh = { viewModel.refreshData() }
                )
            }

            // Screen Body
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentScreen) {
                    AppNavDestination.GOLD -> {
                        GoldDashboardScreen(
                            goldQuote = goldQuote,
                            silverQuote = silverQuote,
                            goldPurityTable = goldPurityTable,
                            goldUnitBreakdown = goldUnitBreakdown,
                            selectedCurrency = selectedCurrency,
                            selectedUnit = selectedUnit,
                            usdToQarRate = usdToQarRate,
                            priceFlash = goldFlash,
                            onUnitSelected = { viewModel.setUnit(it) }
                        )
                    }
                    AppNavDestination.SILVER -> {
                        SilverDashboardScreen(
                            quote = silverQuote,
                            purityRows = silverPurityTable,
                            unitBreakdown = silverUnitBreakdown,
                            selectedCurrency = selectedCurrency,
                            usdToQarRate = usdToQarRate,
                            priceFlash = silverFlash
                        )
                    }
                    AppNavDestination.WORLD -> {
                        WorldwideScreen(
                            countryPrices = worldCountryPrices,
                            goldQuote = goldQuote,
                            silverQuote = silverQuote,
                            selectedCurrency = selectedCurrency,
                            searchQuery = worldSearchQuery,
                            selectedRegion = selectedWorldRegion,
                            onSearchQueryChanged = { viewModel.setWorldSearchQuery(it) },
                            onRegionSelected = { viewModel.selectWorldRegion(it) },
                            onSetCountryActive = { viewModel.setCountryAsActive(it) }
                        )
                    }
                    AppNavDestination.NEWS -> {
                        GlobalNewsScreen(
                            selectedCategory = newsCategory,
                            uiState = newsUiState,
                            isRefreshing = isNewsRefreshing,
                            onCategorySelected = { viewModel.selectNewsCategory(it) },
                            onRefresh = { viewModel.refreshNews(force = true) }
                        )
                    }
                    AppNavDestination.CHARTS -> {
                        LiveChartsScreen(
                            goldQuote = goldQuote,
                            silverQuote = silverQuote,
                            chartPoints = chartPoints,
                            selectedMetal = selectedChartMetal,
                            selectedPeriod = selectedChartPeriod,
                            selectedCurrency = selectedCurrency,
                            usdToQarRate = usdToQarRate,
                            onMetalSelected = { viewModel.setChartMetal(it) },
                            onPeriodSelected = { viewModel.setChartPeriod(it) },
                            onCurrencySelected = { viewModel.setCurrency(it) }
                        )
                    }
                    AppNavDestination.ALERTS -> {
                        PriceAlertsScreen(
                            goldQuote = goldQuote,
                            silverQuote = silverQuote,
                            usdToQarRate = usdToQarRate,
                            alerts = allAlerts,
                            onCreateAlert = { metal, curr, price, above ->
                                viewModel.createAlert(metal, curr, price, above)
                            },
                            onDeleteAlert = { viewModel.deleteAlert(it) }
                        )
                    }
                }
            }
        }
    }
}
