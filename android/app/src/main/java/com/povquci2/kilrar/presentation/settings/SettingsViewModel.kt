package com.povquci2.kilrar.presentation.settings

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.domain.model.CircuitSettings
import com.povquci2.kilrar.domain.model.GateSpeed
import com.povquci2.kilrar.domain.repository.MissionRepository
import com.povquci2.kilrar.domain.repository.ProgressRepository
import com.povquci2.kilrar.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val settings: CircuitSettings = CircuitSettings(),
    val confirmReset: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
    private val missionRepository: MissionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(settings = settingsRepository.load()) }
    }

    fun toggleReducedMotion() {
        mutate { current -> current.copy(reducedMotion = !current.reducedMotion) }
    }

    fun toggleGlyphLabels() {
        mutate { current -> current.copy(glyphLabels = !current.glyphLabels) }
    }

    fun toggleHighContrast() {
        mutate { current -> current.copy(highContrast = !current.highContrast) }
    }

    fun selectSpeed(speed: GateSpeed) {
        mutate { current -> current.copy(gateSpeed = speed) }
    }

    private fun mutate(change: (CircuitSettings) -> CircuitSettings) {
        val updated = change(_state.value.settings)
        settingsRepository.save(updated)
        _state.update { it.copy(settings = updated) }
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun cancelReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        progressRepository.clear()
        missionRepository.clear()
        _state.update { it.copy(confirmReset = false) }
    }
}
