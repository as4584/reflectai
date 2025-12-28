package com.reflectai.presentation.navigation

/**
 * Sealed class representing app screens
 */
sealed class Screen(val route: String) {
    object Journal : Screen("journal")
    object Timeline : Screen("timeline")
    object Settings : Screen("settings")
}
