package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currency
import com.example.data.model.MarketStatusInfo
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TrendGreen
import com.example.ui.theme.TrendRed

@Composable
fun MarketHeader(
    marketStatus: MarketStatusInfo?,
    selectedCurrency: Currency,
    lastSuccessfulUpdate: String,
    elapsedSeconds: Int,
    currentQatarTime: String,
    currentQatarClock: String,
    isRefreshing: Boolean,
    onCurrencyToggle: (Currency) -> Unit,
    onManualRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLegalDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinAngle"
    )

    Surface(
        color = Color(0xFF070E1E),
        modifier = modifier
            .fillMaxWidth()
            .testTag("market_header")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Row 1: App Title & Currency Toggle + Refresh + Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Qatar Gold Live",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Doha Precious Metals Tracker",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Currency Toggle (QAR / USD / Active World Currency)
                    val displayCurrencies = if (selectedCurrency != Currency.QAR && selectedCurrency != Currency.USD) {
                        listOf(Currency.QAR, Currency.USD, selectedCurrency)
                    } else {
                        listOf(Currency.QAR, Currency.USD)
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF16203B))
                            .padding(2.dp)
                            .testTag("currency_toggle")
                    ) {
                        displayCurrencies.forEach { curr ->
                            val isSelected = selectedCurrency == curr
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) GoldPrimary else Color.Transparent)
                                    .clickable { onCurrencyToggle(curr) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (curr.flag.isNotBlank() && curr != Currency.QAR && curr != Currency.USD) "${curr.flag} ${curr.code}" else curr.code,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Refresh Button
                    IconButton(
                        onClick = onManualRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("manual_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh prices",
                            tint = if (isRefreshing) GoldPrimary else Color.White,
                            modifier = if (isRefreshing) Modifier.rotate(spinAngle) else Modifier
                        )
                    }

                    // Information & Legal Policy Button
                    IconButton(
                        onClick = { showLegalDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("info_legal_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Information and Disclaimers",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Live Market Status Indicator & Clock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isOpen = marketStatus?.isOpen ?: true
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isOpen) TrendGreen else TrendRed)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isOpen) "MARKET OPEN" else "WEEKEND CLOSE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOpen) TrendGreen else TrendRed
                    )
                    Text(
                        text = " • Doha $currentQatarClock",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Text(
                    text = if (lastSuccessfulUpdate.isNotBlank()) "Updated ${elapsedSeconds}s ago" else "Connecting...",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }

    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            title = {
                Text(
                    text = "Information & Privacy Policy",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Informational Disclaimer",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "All gold and silver spot rates, karat purity breakdowns, currency exchange calculations, interactive charts, and news headlines displayed in this application are strictly for general educational and informational purposes only. This application does NOT provide investment, financial, trading, or legal advice, and does NOT provide any buying or selling recommendations or trading signals.",
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1),
                        lineHeight = 17.sp
                    )

                    Text(
                        text = "Data & Privacy Policy",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "We value your privacy. Qatar Gold Live does not collect, record, track, or sell any personal identifiable information (PII) or device credentials. All user preferences, selected units, and custom price alerts are stored locally on your device storage.",
                        fontSize = 12.sp,
                        color = Color(0xFFCBD5E1),
                        lineHeight = 17.sp
                    )

                    Text(
                        text = "Market Data Transparency",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Precious metal spot rates are sourced via secure, encrypted HTTPS protocols from public market feeds. News articles are aggregated from verified public RSS sources. Local physical jewellery souq prices in Qatar and worldwide may vary slightly based on retail making charges and retailer margins.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLegalDialog = false }) {
                    Text("Got It", color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF0F172A),
            tonalElevation = 8.dp
        )
    }
}
