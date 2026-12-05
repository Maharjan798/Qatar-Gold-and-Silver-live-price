package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Currency
import com.example.data.model.PurityPriceRow
import com.example.data.model.SpotQuote
import com.example.data.model.UnitPriceBreakdown
import com.example.data.model.WeightUnit
import com.example.ui.components.GoldPurityTable
import com.example.ui.components.MainGoldCard
import com.example.ui.components.UnitSelectorRow

@Composable
fun GoldDashboardScreen(
    goldQuote: SpotQuote?,
    silverQuote: SpotQuote?,
    goldPurityTable: List<PurityPriceRow>,
    goldUnitBreakdown: List<UnitPriceBreakdown>,
    selectedCurrency: Currency,
    selectedUnit: WeightUnit,
    usdToQarRate: Double,
    priceFlash: String,
    onUnitSelected: (WeightUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .testTag("gold_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MainGoldCard(
                quote = goldQuote,
                currency = selectedCurrency,
                selectedUnit = selectedUnit,
                usdToQarRate = usdToQarRate,
                priceFlash = priceFlash
            )
        }

        item {
            UnitSelectorRow(
                selectedUnit = selectedUnit,
                onUnitSelected = onUnitSelected
            )
        }

        item {
            GoldPurityTable(
                purityRows = goldPurityTable,
                currency = selectedCurrency
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
