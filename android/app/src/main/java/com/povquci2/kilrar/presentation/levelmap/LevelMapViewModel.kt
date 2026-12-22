package com.povquci2.kilrar.presentation.levelmap

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.domain.model.NodeState
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.usecase.BuildLevelMapUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LevelMapUiState(
    val nodes: List<NodeState> = emptyList(),
    val cleared: Int = 0,
    val warningNode: Int = 0
)

class LevelMapViewModel(
    private val progressRepository: ProgressRepository,
    private val buildLevelMap: BuildLevelMapUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val nodes = buildLevelMap(progressRepository.unlockedNode()) { id ->
            progressRepository.bestScore(id)
        }
        _state.update {
            it.copy(
                nodes = nodes,
                cleared = nodes.count { node -> node.cleared },
                warningNode = 0
            )
        }
    }

    fun warnLocked(nodeId: Int) {
        _state.update { it.copy(warningNode = nodeId) }
    }
}
