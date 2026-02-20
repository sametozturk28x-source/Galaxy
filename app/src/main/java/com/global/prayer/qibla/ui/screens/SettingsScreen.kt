package com.global.prayer.qibla.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.app.Activity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.global.prayer.qibla.domain.model.AsrMethod
import com.global.prayer.qibla.domain.model.CalculationMethod
import com.global.prayer.qibla.domain.model.HighLatitudeRule
import com.global.prayer.qibla.ui.viewmodel.SettingsViewModel
import com.global.prayer.qibla.utils.AdManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val selectedMethod by viewModel.calculationMethod.collectAsState()
    val selectedAsr by viewModel.asrMethod.collectAsState()
    val selectedHighLat by viewModel.highLatitudeRule.collectAsState()

    var showMethodDialog by remember { mutableStateOf(false) }
    var showAsrDialog by remember { mutableStateOf(false) }
    var showHighLatDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                actions = {
                    TextButton(onClick = {
                        AdManager.showInterstitial(context as Activity)
                    }) {
                        Text("Save", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                Text(text = "Calculation Method", style = MaterialTheme.typography.titleMedium)
                ListItem(
                    headlineContent = {
                        Text(CalculationMethod.values().find { it.id == selectedMethod }?.description ?: "Unknown")
                    },
                    trailingContent = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    modifier = Modifier.clickable { showMethodDialog = true }
                )
                HorizontalDivider()
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Asr Juristic Method", style = MaterialTheme.typography.titleMedium)
                ListItem(
                    headlineContent = {
                        Text(if (selectedAsr == AsrMethod.STANDARD.id) "Standard (Shafi, Maliki, Hanbali)" else "Hanafi")
                    },
                    trailingContent = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    modifier = Modifier.clickable { showAsrDialog = true }
                )
                HorizontalDivider()
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "High Latitude Rule", style = MaterialTheme.typography.titleMedium)
                ListItem(
                    headlineContent = {
                        Text(HighLatitudeRule.values().find { it.id == selectedHighLat }?.description ?: "None")
                    },
                    trailingContent = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    modifier = Modifier.clickable { showHighLatDialog = true }
                )
                HorizontalDivider()
            }
        }

        if (showMethodDialog) {
            AlertDialog(
                onDismissRequest = { showMethodDialog = false },
                title = { Text("Select Method") },
                text = {
                    LazyColumn {
                        items(CalculationMethod.values().size) { index ->
                            val method = CalculationMethod.values()[index]
                            ListItem(
                                headlineContent = { Text(method.description) },
                                modifier = Modifier.clickable {
                                    viewModel.updateCalculationMethod(method.id)
                                    showMethodDialog = false
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showMethodDialog = false }) { Text("Cancel") }
                }
            )
        }

        if (showHighLatDialog) {
            AlertDialog(
                onDismissRequest = { showHighLatDialog = false },
                title = { Text("Select High Latitude Rule") },
                text = {
                    LazyColumn {
                        items(HighLatitudeRule.values().size) { index ->
                            val rule = HighLatitudeRule.values()[index]
                            ListItem(
                                headlineContent = { Text(rule.description) },
                                modifier = Modifier.clickable {
                                    viewModel.updateHighLatitudeRule(rule.id)
                                    showHighLatDialog = false
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHighLatDialog = false }) { Text("Cancel") }
                }
            )
        }

        if (showAsrDialog) {
            AlertDialog(
                onDismissRequest = { showAsrDialog = false },
                title = { Text("Select Asr Method") },
                text = {
                    Column {
                        ListItem(
                            headlineContent = { Text("Standard (Shafi, Maliki, Hanbali)") },
                            modifier = Modifier.clickable {
                                viewModel.updateAsrMethod(AsrMethod.STANDARD.id)
                                showAsrDialog = false
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Hanafi") },
                            modifier = Modifier.clickable {
                                viewModel.updateAsrMethod(AsrMethod.HANAFI.id)
                                showAsrDialog = false
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAsrDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}
