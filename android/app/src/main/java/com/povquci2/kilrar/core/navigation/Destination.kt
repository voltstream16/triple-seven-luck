package com.povquci2.kilrar.core.navigation

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val nodeId: Int) : Screen
    data object Result : Screen
    data object Tutorial : Screen
    data object LevelMap : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
}
