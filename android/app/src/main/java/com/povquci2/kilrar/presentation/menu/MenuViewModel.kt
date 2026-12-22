package com.povquci2.kilrar.presentation.menu

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.domain.repository.MissionRepository
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.repository.SettingsRepository
import com.povquci2.kilrar.domain.usecase.BuildLevelMapUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val missionRepository: MissionRepository,
    private val settingsRepository: SettingsRepository,
    private val buildLevelMap: BuildLevelMapUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val unlocked = progressRepository.unlockedNode()
        val map = buildLevelMap(unlocked) { id -> progressRepository.bestScore(id) }
        val missions = missionRepository.progress()
        val open = SampleData.missions.count { mission ->
            val item = missions.firstOrNull { it.id == mission.id }
            item == null || !item.claimed
        }
        _state.update {
            it.copy(
                credits = progressRepository.credits(),
                bestCircuit = progressRepository.bestCircuit(),
                topStreak = progressRepository.topStreak(),
                decodedCards = progressRepository.decodedCards().size,
                clearedNodes = map.count { node -> node.cleared },
                unlockedNode = unlocked,
                currentNode = progressRepository.currentNode(),
                activeMissions = open,
                reducedMotion = settingsRepository.load().reducedMotion
            )
        }
    }
}
