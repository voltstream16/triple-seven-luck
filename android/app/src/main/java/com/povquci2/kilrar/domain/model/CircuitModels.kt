package com.povquci2.kilrar.domain.model

const val GATE_COUNT = 3

enum class Glyph {
    SEVEN,
    BOLT,
    PRISM,
    ORB,
    HELIX
}

enum class Lane(
    val boostedGate: Int,
    val bias: Int,
    val risk: Int,
    val payOne: Int,
    val payTwo: Int,
    val payTriple: Int
) {
    AXIS(0, 5, 1, 35, 95, 360),
    FLUX(1, 3, 2, 30, 120, 700),
    EDGE(2, 1, 3, 25, 180, 2000);

    fun payout(matches: Int): Int = when (matches) {
        1 -> payOne
        2 -> payTwo
        3 -> payTriple
        else -> 0
    }
}

enum class GateSpeed(val staggerMs: Long) {
    SLOW(650L),
    NORMAL(450L),
    FAST(250L)
}

data class LevelNode(
    val id: Int,
    val glyphCount: Int,
    val target: Int,
    val cardId: Int
)

data class NodeState(
    val node: LevelNode,
    val unlocked: Boolean,
    val cleared: Boolean,
    val best: Int
)

data class RoundRecord(
    val round: Int,
    val prediction: List<Glyph>,
    val locked: List<Glyph>,
    val lane: Lane,
    val matches: Int,
    val credits: Int,
    val overdrive: Boolean
)

data class StageOutcome(
    val nodeId: Int,
    val target: Int,
    val banked: Int,
    val cleared: Boolean,
    val perfect: Boolean,
    val fusesLeft: Int,
    val bestStreak: Int,
    val totalMatches: Int,
    val rounds: List<RoundRecord>,
    val credits: Int,
    val unlockedNode: Int,
    val decodedCard: Int,
    val missionCleared: Boolean
)

data class SignalCard(
    val id: Int,
    val glyph: Glyph,
    val nodeId: Int,
    val titleRes: Int,
    val loreRes: Int
)

data class Mission(
    val id: Int,
    val titleRes: Int,
    val target: Int,
    val reward: Int
)

data class MissionProgress(
    val id: Int,
    val value: Int,
    val claimed: Boolean
) {
    fun isComplete(mission: Mission): Boolean = value >= mission.target
}

data class CircuitSettings(
    val reducedMotion: Boolean = false,
    val gateSpeed: GateSpeed = GateSpeed.NORMAL,
    val glyphLabels: Boolean = true,
    val highContrast: Boolean = false
)

data class CircuitStats(
    val credits: Int,
    val bestCircuit: Int,
    val topStreak: Int,
    val decodedCards: Int,
    val clearedNodes: Int,
    val unlockedNode: Int,
    val activeMissions: Int
)
