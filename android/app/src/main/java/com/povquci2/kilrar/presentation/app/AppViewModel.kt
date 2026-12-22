package com.povquci2.kilrar.presentation.app

import androidx.lifecycle.ViewModel
import com.povquci2.kilrar.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = mutableListOf<Screen>()

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _forward = MutableStateFlow(true)
    val forward: StateFlow<Boolean> = _forward.asStateFlow()

    fun openMenu() {
        backStack.clear()
        _forward.value = true
        _screen.value = Screen.Menu
    }

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) backStack.add(current)
        _forward.value = true
        _screen.value = target
    }

    fun swap(target: Screen) {
        _forward.value = true
        _screen.value = target
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _forward.value = false
        _screen.value = previous
        return true
    }

    fun backToMenu() {
        backStack.clear()
        _forward.value = false
        _screen.value = Screen.Menu
    }
}
