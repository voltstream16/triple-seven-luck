package com.povquci2.kilrar.domain.usecase

import com.povquci2.kilrar.domain.model.GATE_COUNT
import com.povquci2.kilrar.domain.model.Glyph
import com.povquci2.kilrar.domain.model.Lane
import kotlin.random.Random

const val ROLL_SPAN = 720720

class DrawGatesUseCase {

    fun rollRound(random: Random): List<Int> = List(GATE_COUNT) { random.nextInt(ROLL_SPAN) }

    fun resolveGate(
        gate: Int,
        rolls: List<Int>,
        active: List<Glyph>,
        prediction: List<Glyph>,
        lane: Lane,
        overdrive: Boolean
    ): Glyph {
        val roll = rolls.getOrElse(gate) { 0 }
        val pool = active.size
        val weight = lane.bias + if (overdrive) 2 else 0
        val favoured = prediction.getOrElse(gate) { active.first() }
        if (gate == lane.boostedGate && weight > 1 && active.contains(favoured)) {
            val span = weight + pool - 1
            val value = roll % span
            if (value < weight) return favoured
            val others = active.filter { it != favoured }
            return others[(value - weight) % others.size]
        }
        return active[roll % pool]
    }

    operator fun invoke(
        rolls: List<Int>,
        active: List<Glyph>,
        prediction: List<Glyph>,
        lane: Lane,
        overdrive: Boolean
    ): List<Glyph> = (0 until GATE_COUNT).map { gate ->
        resolveGate(gate, rolls, active, prediction, lane, overdrive)
    }
}
