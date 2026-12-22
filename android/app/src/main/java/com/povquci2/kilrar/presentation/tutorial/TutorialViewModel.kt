package com.povquci2.kilrar.presentation.tutorial

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.core.config.GameConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TutorialViewModel : ViewModel() {

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    fun next() {
        if (_step.value < GameConfig.TUTORIAL_STEPS - 1) _step.value = _step.value + 1
    }

    fun previous() {
        if (_step.value > 0) _step.value = _step.value - 1
    }
}
