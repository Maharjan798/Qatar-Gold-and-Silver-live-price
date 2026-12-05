package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettingsEntity
import com.example.data.model.MarketStatusInfo
import com.example.data.model.SpotQuote
import com.example.ui.theme.GoldPrimary

@Composable
fun AdminDebugScreen(
    goldQuote: SpotQuote?,
    silverQuote: SpotQuote?,
    usdToQarRate: Double,
    marketStatus: MarketStatusInfo?,
    lastSuccessfulUpdate: String,
    lastApiError: String?,
    rawGoldResponse: String?,
    rawSilverResponse: String?,
    appSettings: AppSettingsEntity?,
    onSaveSettings: (AppSettingsEntity) -> Unit,
    onTestFetch: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .testTag("admin_debug_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Admin & Telemetry Console", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Internal diagnostics, network telemetry & raw payloads", fontSize = 12.sp, color = Color(0xFF94A3B8))
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Connection Status", fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Last Update: ${lastSuccessfulUpdate.ifBlank { "None" }}", color = Color.White, fontSize = 12.sp)
                    Text("USD/QAR Exchange: $usdToQarRate", color = Color.White, fontSize = 12.sp)
                    Text("Gold Source: ${goldQuote?.sourceName ?: "N/A"}", color = Color.White, fontSize = 12.sp)
                    Text("Silver Source: ${silverQuote?.sourceName ?: "N/A"}", color = Color.White, fontSize = 12.sp)
                    Text("News Provider: ${appSettings?.selectedNewsProvider ?: "GDELT"}", color = Color.White, fontSize = 12.sp)
                    if (!lastApiError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Last Error: $lastApiError", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onTestFetch,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Force API Refresh", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
