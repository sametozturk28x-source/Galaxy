package com.global.prayer.qibla.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.global.prayer.qibla.ui.components.QiblaCompass
import com.global.prayer.qibla.ui.viewmodel.QiblaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(viewModel: QiblaViewModel) {
    val azimuth by viewModel.azimuth.collectAsState()
    val qiblaDirection by viewModel.qiblaDirection.collectAsState()

    DisposableEffect(Unit) {
        viewModel.startListening()
        onDispose {
            viewModel.stopListening()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Qibla Compass") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Align the arrow with the Kaaba",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(32.dp))

            QiblaCompass(azimuth = azimuth, qiblaDirection = qiblaDirection)

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "${azimuth.toInt()}°",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
