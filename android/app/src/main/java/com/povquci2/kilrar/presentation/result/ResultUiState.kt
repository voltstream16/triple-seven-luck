package com.povquci2.kilrar.presentation.result

import com.povquci2.kilrar.domain.model.RoundRecord

data class ResultUiState(
    val hasOutcome: Boolean = false,
    val nodeId: Int = 1,
    val target: Int = 0,
    val banked: Int = 0,
    val cleared: Boolean = false,
    val perfect: Boolean = false,
    val bestStreak: Int = 0,
    val totalMatches: Int = 0,
    val rounds: List<RoundRecord> = emptyList(),
    val credits: Int = 0,
    val unlockedNode: Int = 0,
    val decodedCard: Int = 0,
    val missionCleared: Boolean = false,
    val replayNode: Int = 1,
    val reserveNeeded: Boolean = false,
    val reducedMotion: Boolean = false
)
