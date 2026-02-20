package com.global.prayer.qibla.ui

sealed class Screen(val route: String, val label: String) {
    object Home : Screen("home", "Home")
    object Qibla : Screen("qibla", "Qibla")
    object Calendar : Screen("calendar", "Calendar")
    object Settings : Screen("settings", "Settings")
}
