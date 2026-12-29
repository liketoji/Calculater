package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.CalculatorPreferences
import com.example.domain.DecimalPrecision
import com.example.domain.HandednessMode
import com.example.domain.HistoryItem
import com.example.domain.NumberFormatStyle
import com.example.domain.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight, zero-dependency local persistence using SharedPreferences + org.json.
 * Keeps the APK small and ensures instant offline startup.
 */
class CalculatorStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPreferences(): CalculatorPreferences {
        return CalculatorPreferences(
            themeMode = prefs.getString(KEY_THEME_MODE, null)
                ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                ?: ThemeMode.SYSTEM,
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
            hapticFeedback = prefs.getBoolean(KEY_HAPTIC, true),
            soundEffects = prefs.getBoolean(KEY_SOUND_EFFECTS, true),
            largeKeys = prefs.getBoolean(KEY_LARGE_KEYS, false),
            showMemoryRow = prefs.getBoolean(KEY_SHOW_MEMORY, false),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false),
            handednessMode = prefs.getString(KEY_HANDEDNESS_MODE, null)
                ?.let { name -> HandednessMode.entries.firstOrNull { it.name == name } }
                ?: HandednessMode.CENTERED,
            numberFormat = prefs.getString(KEY_NUMBER_FORMAT, null)
                ?.let { name -> NumberFormatStyle.entries.firstOrNull { it.name == name } }
                ?: NumberFormatStyle.US_COMMA_DOT,
            decimalPrecision = prefs.getString(KEY_PRECISION, null)
                ?.let { name -> DecimalPrecision.entries.firstOrNull { it.name == name } }
                ?: DecimalPrecision.AUTO
        )
    }

    fun savePreferences(preferences: CalculatorPreferences) {
        prefs.edit()
            .putString(KEY_THEME_MODE, preferences.themeMode.name)
            .putBoolean(KEY_DYNAMIC_COLOR, preferences.useDynamicColor)
            .putBoolean(KEY_HAPTIC, preferences.hapticFeedback)
            .putBoolean(KEY_SOUND_EFFECTS, preferences.soundEffects)
            .putBoolean(KEY_LARGE_KEYS, preferences.largeKeys)
            .putBoolean(KEY_SHOW_MEMORY, preferences.showMemoryRow)
            .putBoolean(KEY_KEEP_SCREEN_ON, preferences.keepScreenOn)
            .putString(KEY_HANDEDNESS_MODE, preferences.handednessMode.name)
            .putString(KEY_NUMBER_FORMAT, preferences.numberFormat.name)
            .putString(KEY_PRECISION, preferences.decimalPrecision.name)
            .apply()
    }

    fun loadHistory(): List<HistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optLong("id", 0L)
                    val expr = obj.optString("expression", "")
                    val res = obj.optString("rawResult", "")
                    val ts = obj.optLong("timestampMillis", 0L)
                    if (expr.isNotEmpty() && res.isNotEmpty()) {
                        add(HistoryItem(id, expr, res, ts))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(items: List<HistoryItem>) {
        val arr = JSONArray()
        items.take(MAX_HISTORY_ITEMS).forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("expression", item.expression)
                .put("rawResult", item.rawResult)
                .put("timestampMillis", item.timestampMillis)
            arr.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadMemoryValue(): String? = prefs.getString(KEY_MEMORY, null)

    fun saveMemoryValue(value: String?) {
        prefs.edit().apply {
            if (value == null) remove(KEY_MEMORY) else putString(KEY_MEMORY, value)
        }.apply()
    }

    companion object {
        private const val PREFS_NAME = "clearcalc_store"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_HAPTIC = "haptic_feedback"
        private const val KEY_SOUND_EFFECTS = "sound_effects"
        private const val KEY_LARGE_KEYS = "large_keys"
        private const val KEY_SHOW_MEMORY = "show_memory_row"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        private const val KEY_HANDEDNESS_MODE = "handedness_mode"
        private const val KEY_NUMBER_FORMAT = "number_format"
        private const val KEY_PRECISION = "decimal_precision"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_MEMORY = "memory_value"
        const val MAX_HISTORY_ITEMS = 100
    }
}
