package com.build.nutriai.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Diet : Screen("diet")
    object Workout : Screen("workout")
    object Scan : Screen("scan")
    object Chat : Screen("chat")
    object Profile : Screen("profile")
    object Onboarding : Screen("onboarding")
    object Splash : Screen("splash")
    object Insights : Screen("insights")
    object SearchFood : Screen("search_food")
}
