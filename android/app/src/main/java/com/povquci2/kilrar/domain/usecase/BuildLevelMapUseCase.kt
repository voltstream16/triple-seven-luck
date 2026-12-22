package com.povquci2.kilrar.domain.usecase

import com.povquci2.kilrar.domain.model.LevelNode
import com.povquci2.kilrar.domain.model.NodeState

object LevelTable {
    private val targets = listOf(320, 380, 440, 520, 600, 700, 800, 900, 1000, 1150, 1300, 1500)

    val nodes: List<LevelNode> = targets.mapIndexed { index, target ->
        LevelNode(
            id = index + 1,
            glyphCount = when {
                index < 4 -> 3
                index < 8 -> 4
                else -> 5
            },
            target = target,
            cardId = index + 1
        )
    }

    fun node(id: Int): LevelNode = nodes.firstOrNull { it.id == id } ?: nodes.first()
}

class BuildLevelMapUseCase {
    operator fun invoke(unlockedNode: Int, best: (Int) -> Int): List<NodeState> =
        LevelTable.nodes.map { node ->
            val score = best(node.id)
            NodeState(
                node = node,
                unlocked = node.id <= unlockedNode,
                cleared = score >= node.target,
                best = score
            )
        }
}
