package com.povquci2.kilrar.presentation.menu

data class MenuUiState(
    val credits: Int = 0,
    val bestCircuit: Int = 0,
    val topStreak: Int = 0,
    val decodedCards: Int = 0,
    val clearedNodes: Int = 0,
    val unlockedNode: Int = 1,
    val currentNode: Int = 1,
    val activeMissions: Int = 0,
    val reducedMotion: Boolean = false
)
