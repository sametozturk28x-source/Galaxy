package com.global.prayer.qibla.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.global.prayer.qibla.ui.components.AdBanner
import com.global.prayer.qibla.ui.components.PrayerCard
import com.global.prayer.qibla.ui.viewmodel.HomeUiState
import com.global.prayer.qibla.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: HomeViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val countdown by viewModel.countdown.collectAsState()
    val nextPrayerName by viewModel.nextPrayerName.collectAsState()
    val cityName by viewModel.cityName.collectAsState()

    Scaffold(
        bottomBar = { AdBanner() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
                }
                is HomeUiState.Success -> {
                    val prayers = state.prayerTimes

                    Text(text = cityName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = prayers.hijriDate, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)

                    Spacer(modifier = Modifier.height(32.dp))

                    // Countdown Timer
                    Card(
                        modifier = Modifier.size(200.dp),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = nextPrayerName, fontSize = 18.sp)
                            Text(text = countdown, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            Text(text = "remaining", fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        item { PrayerCard("Fajr", prayers.fajr, nextPrayerName == "Fajr") }
                        item { PrayerCard("Sunrise", prayers.sunrise, nextPrayerName == "Sunrise") }
                        item { PrayerCard("Dhuhr", prayers.dhuhr, nextPrayerName == "Dhuhr") }
                        item { PrayerCard("Asr", prayers.asr, nextPrayerName == "Asr") }
                        item { PrayerCard("Maghrib", prayers.maghrib, nextPrayerName == "Maghrib") }
                        item { PrayerCard("Isha", prayers.isha, nextPrayerName == "Isha") }
                    }
                }
                is HomeUiState.Error -> {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.loadPrayerTimes() }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}
