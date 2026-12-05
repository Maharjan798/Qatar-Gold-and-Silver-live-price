package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currency
import com.example.data.model.HistoricalPoint
import com.example.data.model.MetalType
import com.example.data.model.SpotQuote
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.TrendGreen
import java.util.Locale

@Composable
fun LiveChartsScreen(
    goldQuote: SpotQuote?,
    silverQuote: SpotQuote?,
    chartPoints: List<HistoricalPoint>,
    selectedMetal: MetalType,
    selectedPeriod: String,
    selectedCurrency: Currency,
    usdToQarRate: Double,
    onMetalSelected: (MetalType) -> Unit,
    onPeriodSelected: (String) -> Unit,
    onCurrencySelected: (Currency) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeQuote = if (selectedMetal == MetalType.GOLD) goldQuote else silverQuote
    val primaryColor = if (selectedMetal == MetalType.GOLD) GoldPrimary else SilverPrimary
    val multiplier = if (selectedCurrency == Currency.USD) 1.0 else usdToQarRate

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(16.dp)
            .testTag("live_charts_screen")
    ) {
        // Metal Selector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF131A2B))
                .padding(4.dp)
        ) {
            listOf(MetalType.GOLD, MetalType.SILVER).forEach { metal ->
                val isSelected = metal == selectedMetal
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) (if (metal == MetalType.GOLD) GoldPrimary else SilverPrimary) else Color.Transparent)
                        .clickable { onMetalSelected(metal) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = metal.displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.Black else Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Timeframe Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("24H", "7D", "30D", "1Y").forEach { period ->
                val isSelected = period == selectedPeriod
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Color(0xFF223055) else Color(0xFF101726))
                        .border(1.dp, if (isSelected) primaryColor else Color(0xFF1E2940), RoundedCornerShape(8.dp))
                        .clickable { onPeriodSelected(period) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryColor else Color(0xFF94A3B8)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chart Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, Color(0xFF1E2940), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "${selectedMetal.displayName} Spot Price",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                        val currPrice = ((activeQuote?.priceUsdPerOunce ?: 0.0) * multiplier)
                        Text(
                            text = "${selectedCurrency.symbol} ${String.format(Locale.US, "%,.2f", currPrice)} / oz",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%+.2f%%", activeQuote?.changePercent ?: 0.0),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if ((activeQuote?.changePercent ?: 0.0) >= 0) TrendGreen else Color(0xFFEF4444)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Canvas Graph
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (chartPoints.isNotEmpty()) {
                        val minPrice = chartPoints.minOf { it.priceUsd * multiplier }
                        val maxPrice = chartPoints.maxOf { it.priceUsd * multiplier }
                        val range = (maxPrice - minPrice).coerceAtLeast(1.0)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val path = Path()
                            chartPoints.forEachIndexed { idx, point ->
                                val price = point.priceUsd * multiplier
                                val x = (idx.toFloat() / (chartPoints.size - 1)) * w
                                val y = h - (((price - minPrice) / range).toFloat() * (h * 0.85f)) - (h * 0.05f)

                                if (idx == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                }
                            }

                            drawPath(
                                path = path,
                                color = primaryColor,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Time labels
                if (chartPoints.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(chartPoints.first().label, fontSize = 10.sp, color = Color(0xFF64748B))
                        Text(chartPoints[chartPoints.size / 2].label, fontSize = 10.sp, color = Color(0xFF64748B))
                        Text(chartPoints.last().label, fontSize = 10.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}
