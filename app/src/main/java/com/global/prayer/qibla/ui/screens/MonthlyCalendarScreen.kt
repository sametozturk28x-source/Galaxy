package com.global.prayer.qibla.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.global.prayer.qibla.ui.viewmodel.CalendarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyCalendarScreen(viewModel: CalendarViewModel) {
    val prayers by viewModel.monthlyPrayers.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Monthly Calendar") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            itemsIndexed(prayers) { index, prayer ->
                PrayerRow(prayer.date, prayer.fajr, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha)

                if ((index + 1) % 5 == 0) {
                    NativeAdPlaceholder()
                }
            }
        }
    }
}

@Composable
fun PrayerRow(date: String, fajr: String, dhuhr: String, asr: String, maghrib: String, isha: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = date, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("F: $fajr")
                Text("D: $dhuhr")
                Text("A: $asr")
                Text("M: $maghrib")
                Text("I: $isha")
            }
        }
    }
}

@Composable
fun NativeAdPlaceholder() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Native Ad Placeholder", color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}
