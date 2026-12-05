package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettingsEntity
import com.example.ui.theme.GoldPrimary

@Composable
fun SettingsScreen(
    appSettings: AppSettingsEntity?,
    onSaveSettings: (AppSettingsEntity) -> Unit,
    onNavigateToAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var goldApiKey by remember(appSettings) { mutableStateOf(appSettings?.customGoldApiKey ?: "") }
    var gnewsApiKey by remember(appSettings) { mutableStateOf(appSettings?.customGNewsApiKey ?: "") }
    var selectedNewsProvider by remember(appSettings) { mutableStateOf(appSettings?.selectedNewsProvider ?: "GDELT") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Info
        item {
            Column {
                Text("Settings & Configuration", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Precious metals parameters & worldwide news feed options", fontSize = 12.sp, color = Color(0xFF94A3B8))
            }
        }

        // Worldwide Gold News Configuration Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF1E2940), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Worldwide Gold News Feed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Configure your real-time news data integration", fontSize = 11.sp, color = Color(0xFF94A3B8))

                    Spacer(modifier = Modifier.height(14.dp))

                    // Google News Radio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedNewsProvider == "GOOGLE_NEWS") Color(0xFF1B243B) else Color.Transparent)
                            .clickable { selectedNewsProvider = "GOOGLE_NEWS" }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedNewsProvider == "GOOGLE_NEWS",
                            onClick = { selectedNewsProvider = "GOOGLE_NEWS" },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Google News Live (Recommended)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Text("Fast, zero-cost worldwide news feed from Bloomberg, Reuters, Kitco, Mining.com.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // GDELT Radio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedNewsProvider == "GDELT") Color(0xFF1B243B) else Color.Transparent)
                            .clickable { selectedNewsProvider = "GDELT" }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedNewsProvider == "GDELT",
                            onClick = { selectedNewsProvider = "GDELT" },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("GDELT 2.0 (Global Open Data)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Text("Worldwide academic research feed for international policy and reserves.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // GNews Radio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedNewsProvider == "GNEWS") Color(0xFF1B243B) else Color.Transparent)
                            .clickable { selectedNewsProvider = "GNEWS" }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedNewsProvider == "GNEWS",
                            onClick = { selectedNewsProvider = "GNEWS" },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("GNews.io (Licensed Commercial API)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Text("Requires your personal or enterprise GNews API token below.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    if (selectedNewsProvider == "GNEWS") {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = gnewsApiKey,
                            onValueChange = { gnewsApiKey = it },
                            label = { Text("GNews API Token") },
                            placeholder = { Text("Paste your gnews.io token") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = Color(0xFF1E2940),
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = Color(0xFF94A3B8)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val current = appSettings ?: AppSettingsEntity()
                            onSaveSettings(
                                current.copy(
                                    selectedNewsProvider = selectedNewsProvider,
                                    customGNewsApiKey = gnewsApiKey.trim(),
                                    customGoldApiKey = goldApiKey.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save News Configuration", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bullion Spot API Key
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF1E2940), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Bullion Price API Key (Optional)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("For custom GoldAPI.io spot market integration", fontSize = 11.sp, color = Color(0xFF94A3B8))

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = goldApiKey,
                        onValueChange = { goldApiKey = it },
                        label = { Text("GoldAPI.io Key") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = Color(0xFF1E2940),
                            focusedLabelColor = GoldPrimary,
                            unfocusedLabelColor = Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val current = appSettings ?: AppSettingsEntity()
                            onSaveSettings(
                                current.copy(
                                    customGoldApiKey = goldApiKey.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Price API Key", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Admin Console Link
        item {
            TextButton(
                onClick = onNavigateToAdmin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.BugReport, contentDescription = null, tint = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Developer & Admin Debug Console", color = Color(0xFF94A3B8), fontSize = 13.sp)
            }
        }
    }
}
