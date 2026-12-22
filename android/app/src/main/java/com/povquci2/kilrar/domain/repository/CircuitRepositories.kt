package com.povquci2.kilrar.domain.repository

import com.povquci2.kilrar.domain.model.CircuitSettings
import com.povquci2.kilrar.domain.model.MissionProgress
import com.povquci2.kilrar.domain.model.StageOutcome

interface ProgressRepository {
    fun credits(): Int
    fun setCredits(value: Int)
    fun unlockedNode(): Int
    fun currentNode(): Int
    fun setCurrentNode(id: Int)
    fun bestScore(nodeId: Int): Int
    fun decodedCards(): Set<Int>
    fun topStreak(): Int
    fun bestCircuit(): Int
    fun storeOutcome(outcome: StageOutcome)
    fun lastOutcome(): StageOutcome?
    fun clear()
}

interface MissionRepository {
    fun progress(): List<MissionProgress>
    fun save(items: List<MissionProgress>)
    fun claim(id: Int): Int
    fun clear()
}

interface SettingsRepository {
    fun load(): CircuitSettings
    fun save(settings: CircuitSettings)
}
