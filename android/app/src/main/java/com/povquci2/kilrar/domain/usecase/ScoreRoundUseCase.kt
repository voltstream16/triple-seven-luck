package com.povquci2.kilrar.domain.usecase

import com.povquci2.kilrar.domain.model.Glyph
import com.povquci2.kilrar.domain.model.Lane

data class RoundScore(val matches: Int, val credits: Int)

class ScoreRoundUseCase {
    operator fun invoke(
        prediction: List<Glyph>,
        locked: List<Glyph>,
        lane: Lane,
        overdrive: Boolean
    ): RoundScore {
        val matches = locked.indices.count { index ->
            prediction.getOrNull(index) == locked[index]
        }
        val base = lane.payout(matches)
        return RoundScore(matches, if (overdrive) base * 2 else base)
    }
}
