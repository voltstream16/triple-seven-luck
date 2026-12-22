package com.povquci2.kilrar.domain.usecase

import com.povquci2.kilrar.domain.model.Lane
import com.povquci2.kilrar.domain.model.Mission
import com.povquci2.kilrar.domain.model.MissionProgress
import com.povquci2.kilrar.domain.model.RoundRecord

class UpdateMissionsUseCase {

    fun afterRound(
        current: List<MissionProgress>,
        record: RoundRecord,
        streak: Int
    ): List<MissionProgress> = current.map { item ->
        when (item.id) {
            MISSION_TRIPLE -> if (record.matches == TRIPLE) item.copy(value = item.value + 1) else item
            MISSION_STREAK -> if (streak >= STREAK_TARGET) item.copy(value = 1) else item
            MISSION_EDGE -> if (record.lane == Lane.EDGE) item.copy(value = item.value + 1) else item
            else -> item
        }
    }

    fun afterStage(
        current: List<MissionProgress>,
        banked: Int,
        cleared: Boolean,
        fusesLeft: Int,
        decodedCards: Int
    ): List<MissionProgress> = current.map { item ->
        when (item.id) {
            MISSION_FLAWLESS -> if (cleared && fusesLeft == FULL_FUSES) item.copy(value = 1) else item
            MISSION_BANK -> if (banked > item.value) item.copy(value = banked) else item
            MISSION_DECODE -> if (decodedCards > item.value) item.copy(value = decodedCards) else item
            else -> item
        }
    }

    fun newlyCompleted(
        before: List<MissionProgress>,
        after: List<MissionProgress>,
        catalogue: List<Mission>
    ): Boolean = catalogue.any { mission ->
        val old = before.firstOrNull { it.id == mission.id }
        val fresh = after.firstOrNull { it.id == mission.id }
        old != null && fresh != null && !old.isComplete(mission) && fresh.isComplete(mission)
    }

    private companion object {
        const val MISSION_TRIPLE = 1
        const val MISSION_FLAWLESS = 2
        const val MISSION_STREAK = 3
        const val MISSION_EDGE = 4
        const val MISSION_BANK = 5
        const val MISSION_DECODE = 6
        const val TRIPLE = 3
        const val STREAK_TARGET = 3
        const val FULL_FUSES = 2
    }
}
