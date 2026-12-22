package com.povquci2.kilrar.data.local

import android.content.Context
import android.content.SharedPreferences

class CircuitPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun bool(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun putBool(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun text(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun putText(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun wipe() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val STORE = "triple_seven_circuit"
        const val KEY_CREDITS = "credits"
        const val KEY_UNLOCKED = "unlocked_node"
        const val KEY_CURRENT = "current_node"
        const val KEY_CARDS = "decoded_cards"
        const val KEY_TOP_STREAK = "top_streak"
        const val KEY_BEST_CIRCUIT = "best_circuit"
        const val KEY_BEST_PREFIX = "best_node_"
        const val KEY_MISSION_VALUE = "mission_value_"
        const val KEY_MISSION_CLAIMED = "mission_claimed_"
        const val KEY_REDUCED_MOTION = "reduced_motion"
        const val KEY_GATE_SPEED = "gate_speed"
        const val KEY_GLYPH_LABELS = "glyph_labels"
        const val KEY_HIGH_CONTRAST = "high_contrast"
    }
}
