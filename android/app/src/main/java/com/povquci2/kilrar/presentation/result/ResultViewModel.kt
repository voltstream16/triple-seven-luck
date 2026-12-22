package com.povquci2.kilrar.presentation.result

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ResultViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ResultUiState())
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val outcome = progressRepository.lastOutcome()
        val credits = progressRepository.credits()
        val reduced = settingsRepository.load().reducedMotion
        if (outcome == null) {
            _state.value = ResultUiState(
                credits = credits,
                replayNode = progressRepository.currentNode(),
                reserveNeeded = credits < GameConfig.STAKE,
                reducedMotion = reduced
            )
            return
        }
        _state.value = ResultUiState(
            hasOutcome = true,
            nodeId = outcome.nodeId,
            target = outcome.target,
            banked = outcome.banked,
            cleared = outcome.cleared,
            perfect = outcome.perfect,
            bestStreak = outcome.bestStreak,
            totalMatches = outcome.totalMatches,
            rounds = outcome.rounds,
            credits = credits,
            unlockedNode = if (outcome.cleared) outcome.unlockedNode else 0,
            decodedCard = outcome.decodedCard,
            missionCleared = outcome.missionCleared,
            replayNode = outcome.nodeId,
            reserveNeeded = credits < GameConfig.STAKE,
            reducedMotion = reduced
        )
    }
}
