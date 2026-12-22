package com.povquci2.kilrar.presentation.game

import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.domain.model.Glyph
import com.povquci2.kilrar.domain.model.Lane

enum class GamePhase {
    READY,
    TRANSMITTING,
    RESOLVED
}

data class GameUiState(
    val nodeId: Int = 1,
    val round: Int = 1,
    val activeGlyphs: List<Glyph> = emptyList(),
    val prediction: List<Glyph> = emptyList(),
    val lane: Lane = Lane.AXIS,
    val locked: List<Glyph?> = listOf(null, null, null),
    val matched: List<Boolean> = listOf(false, false, false),
    val phase: GamePhase = GamePhase.READY,
    val credits: Int = 0,
    val banked: Int = 0,
    val target: Int = 0,
    val streak: Int = 0,
    val overdrive: Boolean = false,
    val fusesLeft: Int = GameConfig.FUSES_PER_STAGE,
    val scanAvailable: Boolean = true,
    val scanGate: Int = -1,
    val scanPreview: Glyph? = null,
    val lastDelta: Int = 0,
    val autoTransmit: Boolean = false,
    val paused: Boolean = false,
    val glyphLabels: Boolean = true,
    val highContrast: Boolean = false,
    val reducedMotion: Boolean = false,
    val finished: Boolean = false,
    val reserveRestored: Boolean = false
)

sealed interface GameEvent {
    data object StageFinished : GameEvent
}
