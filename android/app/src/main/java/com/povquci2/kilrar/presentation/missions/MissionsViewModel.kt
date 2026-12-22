package com.povquci2.kilrar.presentation.missions

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.domain.model.Mission
import com.povquci2.kilrar.domain.model.MissionProgress
import com.povquci2.kilrar.domain.repository.MissionRepository
import com.povquci2.kilrar.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MissionsUiState(
    val missions: List<Mission> = emptyList(),
    val progress: List<MissionProgress> = emptyList(),
    val credits: Int = 0
)

class MissionsViewModel(
    private val missionRepository: MissionRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState(missions = SampleData.missions))
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                missions = SampleData.missions,
                progress = missionRepository.progress(),
                credits = progressRepository.credits()
            )
        }
    }

    fun claim(missionId: Int) {
        val reward = missionRepository.claim(missionId)
        if (reward > 0) {
            progressRepository.setCredits(progressRepository.credits() + reward)
        }
        refresh()
    }
}
