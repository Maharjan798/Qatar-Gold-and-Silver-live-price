package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currency
import com.example.data.model.SpotQuote
import com.example.data.model.WorldCountry
import com.example.data.model.WorldCountryDirectory
import com.example.data.model.WorldCountryPrice
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SilverLight
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.TrendGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldwideScreen(
    countryPrices: List<WorldCountryPrice>,
    goldQuote: SpotQuote?,
    silverQuote: SpotQuote?,
    selectedCurrency: Currency,
    searchQuery: String,
    selectedRegion: String,
    onSearchQueryChanged: (String) -> Unit,
    onRegionSelected: (String) -> Unit,
    onSetCountryActive: (WorldCountry) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCountryForModal by remember { mutableStateOf<WorldCountryPrice?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filteredList = remember(countryPrices, searchQuery, selectedRegion) {
        countryPrices.filter { price ->
            val matchesRegion = selectedRegion == WorldCountryDirectory.REGION_ALL || price.country.region == selectedRegion
            val matchesQuery = searchQuery.isBlank() ||
                price.country.name.contains(searchQuery, ignoreCase = true) ||
                price.country.currencyCode.contains(searchQuery, ignoreCase = true) ||
                price.country.currencyName.contains(searchQuery, ignoreCase = true) ||
                price.country.region.contains(searchQuery, ignoreCase = true)
            matchesRegion && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .testTag("worldwide_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E2A44)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Worldwide",
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Worldwide Precious Metals",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Live Gold & Silver rates across ${countryPrices.size} countries & markets",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }

        // Global Benchmark Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GLOBAL SPOT BENCHMARK (USD)", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Gold: $",
                                fontSize = 12.sp,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(Locale.US, "%,.2f", goldQuote?.priceUsdPerOunce ?: 4025.20),
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(" / oz", fontSize = 11.sp, color = Color(0xFF94A3B8))

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Silver: $",
                                fontSize = 12.sp,
                                color = SilverPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(Locale.US, "%,.2f", silverQuote?.priceUsdPerOunce ?: 52.60),
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(" / oz", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    Surface(
                        color = Color(0xFF16203B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${filteredList.size} Countries",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("Search country, currency, or region...", color = Color(0xFF64748B), fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF94A3B8)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = Color(0xFF1E293B),
                    focusedContainerColor = Color(0xFF0F172A),
                    unfocusedContainerColor = Color(0xFF0F172A),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("worldwide_search_input")
            )
        }

        // Region Horizontal Chips
        item {
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorldCountryDirectory.regions.forEach { region ->
                    val isSelected = region == selectedRegion
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) GoldPrimary else Color(0xFF131A2B))
                            .border(1.dp, if (isSelected) GoldPrimary else Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .clickable { onRegionSelected(region) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = region,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }
        }

        // Country Price Cards List
        items(filteredList, key = { it.country.id }) { item ->
            val isCurrentAppCurrency = selectedCurrency.code == item.country.currencyCode

            WorldCountryCard(
                item = item,
                isCurrentAppCurrency = isCurrentAppCurrency,
                onSetAsActive = { onSetCountryActive(item.country) },
                onViewDetails = { selectedCountryForModal = item }
            )
        }

        if (filteredList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No countries found matching \"$searchQuery\"",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal Details Sheet
    selectedCountryForModal?.let { modalItem ->
        ModalBottomSheet(
            onDismissRequest = { selectedCountryForModal = null },
            sheetState = sheetState,
            containerColor = Color(0xFF0F172A)
        ) {
            CountryKaratDetailSheet(
                item = modalItem,
                isCurrentAppCurrency = selectedCurrency.code == modalItem.country.currencyCode,
                onSetAsActive = {
                    onSetCountryActive(modalItem.country)
                    selectedCountryForModal = null
                },
                onClose = { selectedCountryForModal = null }
            )
        }
    }
}

@Composable
fun WorldCountryCard(
    item: WorldCountryPrice,
    isCurrentAppCurrency: Boolean,
    onSetAsActive: () -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isCurrentAppCurrency) GoldPrimary else Color(0xFF1E2940),
                RoundedCornerShape(16.dp)
            )
            .clickable { onViewDetails() }
            .testTag("country_card_${item.country.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Country Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.country.flag,
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = item.country.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${item.country.currencyName} (${item.country.currencyCode}) • ${item.country.region}",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Surface(
                    color = Color(0xFF16203B),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "1 USD = ${String.format(Locale.US, "%,.2f", item.effectiveRateToUsd)} ${item.country.currencyCode}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldLight,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prices Grid (24K Gram, 22K Gram, 1 Tola, 1 Ounce)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF090D16))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 24K Gram
                Column {
                    Text("24K GOLD / g", fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Text(
                        text = "${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", item.goldGram24k)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }

                // 22K Gram
                Column {
                    Text("22K GOLD / g", fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Text(
                        text = "${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", item.goldGram22k)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                // 24K Tola
                Column {
                    Text("1 TOLA (11.66g)", fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Text(
                        text = "${item.country.currencySymbol} ${String.format(Locale.US, "%,.0f", item.goldTola24k)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                // Silver 999 Gram
                Column {
                    Text("SILVER .999 / g", fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Text(
                        text = "${item.country.currencySymbol} ${String.format(Locale.US, "%,.2f", item.silverGram999)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SilverPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tap to view full karat breakdown & calculator",
                    fontSize = 10.sp,
                    color = Color(0xFF64748B)
                )

                if (isCurrentAppCurrency) {
                    Surface(
                        color = GoldPrimary.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Active App Currency", fontSize = 10.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onSetAsActive,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Set as Active", fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun CountryKaratDetailSheet(
    item: WorldCountryPrice,
    isCurrentAppCurrency: Boolean,
    onSetAsActive: () -> Unit,
    onClose: () -> Unit
) {
    var customGramsInput by remember { mutableStateOf("10") }
    val grams = customGramsInput.toDoubleOrNull() ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.country.flag, fontSize = 28.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${item.country.name} Rates",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "1 USD = ${String.format(Locale.US, "%,.4f", item.effectiveRateToUsd)} ${item.country.currencyCode}",
                        fontSize = 11.sp,
                        color = GoldLight
                    )
                }
            }

            if (!isCurrentAppCurrency) {
                Button(
                    onClick = onSetAsActive,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Use in Dashboard", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color(0xFF1E293B), thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Text("GOLD BENCHMARK BY KARAT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
        Spacer(modifier = Modifier.height(8.dp))

        val karats = listOf(
            Triple("24K Gold (99.9% Pure)", item.goldGram24k, item.goldGram24k * 11.6638),
            Triple("22K Gold (91.6% Jewellery)", item.goldGram22k, item.goldGram22k * 11.6638),
            Triple("21K Gold (87.5% Gulf)", item.goldGram21k, item.goldGram21k * 11.6638),
            Triple("18K Gold (75.0% Fine)", item.goldGram18k, item.goldGram18k * 11.6638)
        )

        karats.forEach { (label, perGram, perTola) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1.5f))
                Text(
                    "${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", perGram)} /g",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${item.country.currencySymbol} ${String.format(Locale.US, "%,.0f", perTola)} /tola",
                    fontSize = 12.sp,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFF1E293B), thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Text("SILVER & BULK UNITS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Fine Silver .999 / g", fontSize = 10.sp, color = Color(0xFF64748B))
                Text("${item.country.currencySymbol} ${String.format(Locale.US, "%,.2f", item.silverGram999)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SilverPrimary)
            }
            Column {
                Text("Silver 1 Troy Ounce", fontSize = 10.sp, color = Color(0xFF64748B))
                Text("${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", item.silverOunce999)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SilverLight)
            }
            Column {
                Text("24K Gold 1 Kilogram", fontSize = 10.sp, color = Color(0xFF64748B))
                Text("${item.country.currencySymbol} ${String.format(Locale.US, "%,.0f", item.goldKg24k)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldLight)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Custom Weight Calculator
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("CUSTOM WEIGHT ESTIMATOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customGramsInput,
                        onValueChange = { customGramsInput = it },
                        label = { Text("Weight (grams)", fontSize = 10.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = Color(0xFF1E293B),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(
                            text = "24K: ${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", item.goldGram24k * grams)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Text(
                            text = "22K: ${item.country.currencySymbol} ${String.format(Locale.US, "%,.1f", item.goldGram22k * grams)}",
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
