package com.povquci2.kilrar.data.repository

import com.povquci2.kilrar.data.local.CircuitPreferences
import com.povquci2.kilrar.data.sample.SampleData
import com.povquci2.kilrar.domain.model.MissionProgress
import com.povquci2.kilrar.domain.repository.MissionRepository

class MissionRepositoryImpl(
    private val store: CircuitPreferences
) : MissionRepository {

    override fun progress(): List<MissionProgress> = SampleData.missions.map { mission ->
        MissionProgress(
            id = mission.id,
            value = store.int(CircuitPreferences.KEY_MISSION_VALUE + mission.id, 0),
            claimed = store.bool(CircuitPreferences.KEY_MISSION_CLAIMED + mission.id, false)
        )
    }

    override fun save(items: List<MissionProgress>) {
        items.forEach { item ->
            store.putInt(CircuitPreferences.KEY_MISSION_VALUE + item.id, item.value)
            store.putBool(CircuitPreferences.KEY_MISSION_CLAIMED + item.id, item.claimed)
        }
    }

    override fun claim(id: Int): Int {
        val mission = SampleData.missions.firstOrNull { it.id == id } ?: return 0
        val current = progress().firstOrNull { it.id == id } ?: return 0
        if (current.claimed || !current.isComplete(mission)) return 0
        store.putBool(CircuitPreferences.KEY_MISSION_CLAIMED + id, true)
        return mission.reward
    }

    override fun clear() {
        SampleData.missions.forEach { mission ->
            store.putInt(CircuitPreferences.KEY_MISSION_VALUE + mission.id, 0)
            store.putBool(CircuitPreferences.KEY_MISSION_CLAIMED + mission.id, false)
        }
    }
}
