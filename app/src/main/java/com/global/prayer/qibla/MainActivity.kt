package com.global.prayer.qibla

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.global.prayer.qibla.ui.Screen
import com.global.prayer.qibla.ui.screens.MainScreen
import com.global.prayer.qibla.ui.screens.MonthlyCalendarScreen
import com.global.prayer.qibla.ui.screens.QiblaScreen
import com.global.prayer.qibla.ui.screens.SettingsScreen
import com.global.prayer.qibla.ui.theme.GlobalPrayerQiblaTheme
import com.global.prayer.qibla.utils.AdManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AdManager.initUMP(this)
        AdManager.loadInterstitial(this)

        setContent {
            GlobalPrayerQiblaTheme {
                LocationPermissionWrapper {
                    MainApp()
                }
            }
        }
    }
}

@Composable
fun LocationPermissionWrapper(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // We can check if granted, but for now we just let the app continue
    }

    LaunchedEffect(Unit) {
        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (!allGranted) {
            launcher.launch(permissions)
        }
    }

    content()
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val items = listOf(Screen.Home, Screen.Qibla, Screen.Calendar, Screen.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                when (screen) {
                                    Screen.Home -> Icons.Default.Home
                                    Screen.Qibla -> Icons.Default.LocationOn
                                    Screen.Calendar -> Icons.Default.DateRange
                                    Screen.Settings -> Icons.Default.Settings
                                },
                                contentDescription = null
                            )
                        },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController,
            startDestination = Screen.Home.route,
            Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { MainScreen(hiltViewModel()) }
            composable(Screen.Qibla.route) { QiblaScreen(hiltViewModel()) }
            composable(Screen.Calendar.route) { MonthlyCalendarScreen(hiltViewModel()) }
            composable(Screen.Settings.route) { SettingsScreen(hiltViewModel()) }
        }
    }
}
