package com.povquci2.kilrar.domain.usecase

import com.povquci2.kilrar.domain.model.GATE_COUNT
import com.povquci2.kilrar.domain.model.Lane
import com.povquci2.kilrar.domain.model.LevelNode
import com.povquci2.kilrar.domain.model.RoundRecord
import com.povquci2.kilrar.domain.model.StageOutcome
import kotlin.random.Random

class EvaluateStageUseCase {

    fun seedFor(nodeId: Int, attempt: Int): Long =
        (nodeId.toLong() * 7919L) xor (attempt.toLong() * 104729L)

    fun reachableSeed(node: LevelNode, attempt: Int): Long {
        for (step in 0 until MAX_REROLLS) {
            val candidate = seedFor(node.id, attempt + step)
            if (isReachable(candidate, node)) return candidate
        }
        for (step in 1..FALLBACK_SCAN) {
            val candidate = seedFor(node.id, attempt + MAX_REROLLS + step)
            if (isReachable(candidate, node)) return candidate
        }
        return seedFor(node.id, attempt)
    }

    fun isReachable(seed: Long, node: LevelNode): Boolean =
        bestReachable(seed, node) >= node.target

    fun bestReachable(seed: Long, node: LevelNode): Int =
        listOf(Lane.AXIS, Lane.FLUX).maxOf { lane -> perfectRun(seed, node, lane) }

    private fun perfectRun(seed: Long, node: LevelNode, lane: Lane): Int {
        val random = Random(seed)
        val pool = node.glyphCount
        var total = 0
        repeat(ROUNDS) {
            var matches = GATE_COUNT - 1
            for (gate in 0 until GATE_COUNT) {
                val roll = random.nextInt(ROLL_SPAN)
                if (gate == lane.boostedGate && lane.bias > 1) {
                    val span = lane.bias + pool - 1
                    if (roll % span < lane.bias) matches = GATE_COUNT
                }
            }
            total += lane.payout(matches)
        }
        return total
    }

    fun outcome(
        node: LevelNode,
        rounds: List<RoundRecord>,
        fusesLeft: Int,
        bestStreak: Int,
        credits: Int,
        unlockedNode: Int,
        decodedCard: Int,
        missionCleared: Boolean
    ): StageOutcome {
        val banked = rounds.sumOf { it.credits }
        val cleared = banked >= node.target
        return StageOutcome(
            nodeId = node.id,
            target = node.target,
            banked = banked,
            cleared = cleared,
            perfect = cleared && fusesLeft == FULL_FUSES,
            fusesLeft = fusesLeft,
            bestStreak = bestStreak,
            totalMatches = rounds.sumOf { it.matches },
            rounds = rounds,
            credits = credits,
            unlockedNode = unlockedNode,
            decodedCard = decodedCard,
            missionCleared = missionCleared
        )
    }

    private companion object {
        const val ROUNDS = 5
        const val FULL_FUSES = 2
        const val MAX_REROLLS = 20
        const val FALLBACK_SCAN = 500
    }
}
