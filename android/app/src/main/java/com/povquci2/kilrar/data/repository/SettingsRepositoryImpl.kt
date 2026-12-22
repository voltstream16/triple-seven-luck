package com.povquci2.kilrar.data.repository

import com.povquci2.kilrar.data.local.CircuitPreferences
import com.povquci2.kilrar.domain.model.CircuitSettings
import com.povquci2.kilrar.domain.model.GateSpeed
import com.povquci2.kilrar.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val store: CircuitPreferences
) : SettingsRepository {

    override fun load(): CircuitSettings = CircuitSettings(
        reducedMotion = store.bool(CircuitPreferences.KEY_REDUCED_MOTION, false),
        gateSpeed = GateSpeed.entries.getOrElse(
            store.int(CircuitPreferences.KEY_GATE_SPEED, GateSpeed.NORMAL.ordinal)
        ) { GateSpeed.NORMAL },
        glyphLabels = store.bool(CircuitPreferences.KEY_GLYPH_LABELS, true),
        highContrast = store.bool(CircuitPreferences.KEY_HIGH_CONTRAST, false)
    )

    override fun save(settings: CircuitSettings) {
        store.putBool(CircuitPreferences.KEY_REDUCED_MOTION, settings.reducedMotion)
        store.putInt(CircuitPreferences.KEY_GATE_SPEED, settings.gateSpeed.ordinal)
        store.putBool(CircuitPreferences.KEY_GLYPH_LABELS, settings.glyphLabels)
        store.putBool(CircuitPreferences.KEY_HIGH_CONTRAST, settings.highContrast)
    }
}
