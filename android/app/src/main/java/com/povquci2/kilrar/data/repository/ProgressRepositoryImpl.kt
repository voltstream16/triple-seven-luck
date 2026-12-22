package com.povquci2.kilrar.data.repository

import com.povquci2.kilrar.core.config.GameConfig
import com.povquci2.kilrar.data.local.CircuitPreferences
import com.povquci2.kilrar.domain.model.StageOutcome
import com.povquci2.kilrar.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val store: CircuitPreferences
) : ProgressRepository {

    private var cachedOutcome: StageOutcome? = null

    override fun credits(): Int =
        store.int(CircuitPreferences.KEY_CREDITS, GameConfig.START_CREDITS)

    override fun setCredits(value: Int) {
        store.putInt(CircuitPreferences.KEY_CREDITS, value.coerceAtLeast(0))
    }

    override fun unlockedNode(): Int =
        store.int(CircuitPreferences.KEY_UNLOCKED, 1).coerceIn(1, GameConfig.NODE_COUNT)

    override fun currentNode(): Int =
        store.int(CircuitPreferences.KEY_CURRENT, 1).coerceIn(1, GameConfig.NODE_COUNT)

    override fun setCurrentNode(id: Int) {
        store.putInt(CircuitPreferences.KEY_CURRENT, id.coerceIn(1, GameConfig.NODE_COUNT))
    }

    override fun bestScore(nodeId: Int): Int =
        store.int(CircuitPreferences.KEY_BEST_PREFIX + nodeId, 0)

    override fun decodedCards(): Set<Int> {
        val raw = store.text(CircuitPreferences.KEY_CARDS, "")
        if (raw.isEmpty()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    override fun topStreak(): Int = store.int(CircuitPreferences.KEY_TOP_STREAK, 0)

    override fun bestCircuit(): Int = store.int(CircuitPreferences.KEY_BEST_CIRCUIT, 0)

    override fun storeOutcome(outcome: StageOutcome) {
        cachedOutcome = outcome
        setCredits(outcome.credits)
        if (outcome.banked > bestScore(outcome.nodeId)) {
            store.putInt(CircuitPreferences.KEY_BEST_PREFIX + outcome.nodeId, outcome.banked)
        }
        if (outcome.banked > bestCircuit()) {
            store.putInt(CircuitPreferences.KEY_BEST_CIRCUIT, outcome.banked)
        }
        if (outcome.bestStreak > topStreak()) {
            store.putInt(CircuitPreferences.KEY_TOP_STREAK, outcome.bestStreak)
        }
        if (outcome.unlockedNode > unlockedNode()) {
            store.putInt(CircuitPreferences.KEY_UNLOCKED, outcome.unlockedNode)
        }
        if (outcome.decodedCard > 0) {
            val merged = decodedCards() + outcome.decodedCard
            store.putText(CircuitPreferences.KEY_CARDS, merged.sorted().joinToString(","))
        }
    }

    override fun lastOutcome(): StageOutcome? = cachedOutcome

    override fun clear() {
        cachedOutcome = null
        store.putInt(CircuitPreferences.KEY_CREDITS, GameConfig.START_CREDITS)
        store.putInt(CircuitPreferences.KEY_UNLOCKED, 1)
        store.putInt(CircuitPreferences.KEY_CURRENT, 1)
        store.putInt(CircuitPreferences.KEY_TOP_STREAK, 0)
        store.putInt(CircuitPreferences.KEY_BEST_CIRCUIT, 0)
        store.putText(CircuitPreferences.KEY_CARDS, "")
        for (node in 1..GameConfig.NODE_COUNT) {
            store.putInt(CircuitPreferences.KEY_BEST_PREFIX + node, 0)
        }
    }
}
