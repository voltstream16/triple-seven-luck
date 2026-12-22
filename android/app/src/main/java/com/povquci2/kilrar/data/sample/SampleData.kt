package com.povquci2.kilrar.data.sample

import com.povquci2.kilrar.R
import com.povquci2.kilrar.domain.model.Glyph
import com.povquci2.kilrar.domain.model.Mission
import com.povquci2.kilrar.domain.model.SignalCard

object SampleData {

    val signalCards: List<SignalCard> = listOf(
        SignalCard(1, Glyph.SEVEN, 1, R.string.card_1, R.string.lore_1),
        SignalCard(2, Glyph.BOLT, 2, R.string.card_2, R.string.lore_2),
        SignalCard(3, Glyph.PRISM, 3, R.string.card_3, R.string.lore_3),
        SignalCard(4, Glyph.ORB, 4, R.string.card_4, R.string.lore_4),
        SignalCard(5, Glyph.HELIX, 5, R.string.card_5, R.string.lore_5),
        SignalCard(6, Glyph.SEVEN, 6, R.string.card_6, R.string.lore_6),
        SignalCard(7, Glyph.BOLT, 7, R.string.card_7, R.string.lore_7),
        SignalCard(8, Glyph.PRISM, 8, R.string.card_8, R.string.lore_8),
        SignalCard(9, Glyph.ORB, 9, R.string.card_9, R.string.lore_9),
        SignalCard(10, Glyph.HELIX, 10, R.string.card_10, R.string.lore_10),
        SignalCard(11, Glyph.SEVEN, 11, R.string.card_11, R.string.lore_11),
        SignalCard(12, Glyph.BOLT, 12, R.string.card_12, R.string.lore_12)
    )

    val missions: List<Mission> = listOf(
        Mission(1, R.string.mission_1, 3, 400),
        Mission(2, R.string.mission_2, 1, 300),
        Mission(3, R.string.mission_3, 1, 250),
        Mission(4, R.string.mission_4, 10, 350),
        Mission(5, R.string.mission_5, 2000, 500),
        Mission(6, R.string.mission_6, 6, 600)
    )

    fun cardFor(nodeId: Int): SignalCard = signalCards.firstOrNull { it.nodeId == nodeId }
        ?: signalCards.first()
}
