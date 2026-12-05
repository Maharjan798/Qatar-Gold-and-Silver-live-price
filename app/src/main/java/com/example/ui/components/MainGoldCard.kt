package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currency
import com.example.data.model.MetalType
import com.example.data.model.SpotQuote
import com.example.data.model.WeightUnit
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SilverLight
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.TrendGreen
import com.example.ui.theme.TrendRed
import java.util.Locale

@Composable
fun MainGoldCard(
    quote: SpotQuote?,
    currency: Currency,
    selectedUnit: WeightUnit,
    usdToQarRate: Double,
    priceFlash: String,
    modifier: Modifier = Modifier
) {
    val isGold = (quote?.metal ?: MetalType.GOLD) == MetalType.GOLD

    val flashBorderColor by animateColorAsState(
        targetValue = when (priceFlash) {
            "UP" -> TrendGreen
            "DOWN" -> TrendRed
            else -> Color(0xFF1E2A44)
        },
        animationSpec = tween(durationMillis = 600),
        label = "flashBorder"
    )

    val multiplier = if (currency == Currency.USD) 1.0 else usdToQarRate
    val defaultBase = if (isGold) 4025.20 else 52.60
    val rawOuncePrice = (quote?.priceUsdPerOunce ?: defaultBase) * multiplier
    val displayPrice = (rawOuncePrice / 31.1034768) * selectedUnit.gramsMultiplier

    val isPositive = (quote?.changePercent ?: 0.0) >= 0.0
    val changeText = String.format(Locale.US, "%+.2f%%", quote?.changePercent ?: 0.0)

    val backgroundGradient = if (isGold) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1A1408), Color(0xFF0F1524))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF141720), Color(0xFF0F131D))
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, flashBorderColor, RoundedCornerShape(20.dp))
            .background(backgroundGradient, RoundedCornerShape(20.dp))
            .testTag("main_spot_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header: Title & Trend Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isGold) GoldPrimary else SilverPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isGold) "24K SPOT GOLD" else "FINE SILVER (.999)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGold) GoldLight else SilverLight,
                        letterSpacing = 1.sp
                    )
                }

                // Change pill
                Surface(
                    color = if (isPositive) TrendGreen.copy(alpha = 0.15f) else TrendRed.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPositive) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (isPositive) TrendGreen else TrendRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = changeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) TrendGreen else TrendRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Price Display
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${currency.symbol} ",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isGold) GoldPrimary else SilverPrimary
                )
                Text(
                    text = String.format(Locale.US, "%,.2f", displayPrice),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "/ ${selectedUnit.displayName.split(" ")[0]}",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats Sub-bar (24h High, Low, Spot Ounce)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0D1424))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("24H HIGH", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${currency.symbol} ${String.format(Locale.US, "%,.1f", (quote?.highUsd ?: 0.0) * multiplier / 31.1034768)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column {
                    Text("24H LOW", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${currency.symbol} ${String.format(Locale.US, "%,.1f", (quote?.lowUsd ?: 0.0) * multiplier / 31.1034768)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column {
                    Text("USD/${currency.code} RATE", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                    Text(
                        text = String.format(Locale.US, "%.4f", if (currency == Currency.USD) 1.0 else usdToQarRate),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight
                    )
                }
            }
        }
    }
}
