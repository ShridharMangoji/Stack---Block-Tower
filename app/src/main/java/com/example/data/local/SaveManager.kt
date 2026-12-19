package com.example.data.local

import android.content.Context
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PersistedSnapshot(
    val coins: Int,
    val bestScore: Int,
    val endlessBest: Int,
    val unlockedLevelsCount: Int,
    val ownedItems: Set<String>,
    val equippedSkin: String,
    val equippedTheme: String,
    val equippedEffect: String,
    val settings: GameSettings,
    val dailyStreakDay: Int,
    val lastClaimDate: String,
    val gamesPlayed: Int,
)

class SaveManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun load(): PersistedSnapshot {
        val defaultOwned = setOf("classic_pop", "sky_city", "sparkles")
        val owned = (prefs.getStringSet(KEY_OWNED_ITEMS, defaultOwned) ?: defaultOwned)
            .toMutableSet()
            .apply { addAll(defaultOwned) }

        val qualityName = prefs.getString(KEY_GRAPHICS, GraphicsQuality.MEDIUM.name)
            ?: GraphicsQuality.MEDIUM.name
        val quality = GraphicsQuality.entries.find { it.name == qualityName } ?: GraphicsQuality.MEDIUM

        return PersistedSnapshot(
            coins = prefs.getInt(KEY_COINS, INITIAL_COINS).coerceAtLeast(0),
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0).coerceAtLeast(0),
            endlessBest = prefs.getInt(KEY_ENDLESS_BEST, 0).coerceAtLeast(0),
            unlockedLevelsCount = prefs.getInt(KEY_UNLOCKED_LEVELS, 1).coerceIn(1, 24),
            ownedItems = owned,
            equippedSkin = prefs.getString(KEY_EQUIPPED_SKIN, "classic_pop") ?: "classic_pop",
            equippedTheme = prefs.getString(KEY_EQUIPPED_THEME, "sky_city") ?: "sky_city",
            equippedEffect = prefs.getString(KEY_EQUIPPED_EFFECT, "sparkles") ?: "sparkles",
            settings = GameSettings(
                musicEnabled = prefs.getBoolean(KEY_MUSIC, true),
                sfxEnabled = prefs.getBoolean(KEY_SFX, true),
                vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
                graphicsQuality = quality,
                language = prefs.getString(KEY_LANGUAGE, "English") ?: "English",
                adsConsentAccepted = prefs.getBoolean(KEY_ADS_CONSENT, true),
            ),
            dailyStreakDay = prefs.getInt(KEY_DAILY_STREAK, 0).coerceIn(0, 7),
            lastClaimDate = prefs.getString(KEY_LAST_CLAIM_DATE, "") ?: "",
            gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0).coerceAtLeast(0),
        )
    }

    fun saveCoins(coins: Int) {
        prefs.edit().putInt(KEY_COINS, coins.coerceAtLeast(0)).apply()
    }

    fun saveBestScore(score: Int) {
        if (score > prefs.getInt(KEY_BEST_SCORE, 0)) {
            prefs.edit().putInt(KEY_BEST_SCORE, score).apply()
        }
    }

    fun saveEndlessBest(score: Int) {
        if (score > prefs.getInt(KEY_ENDLESS_BEST, 0)) {
            prefs.edit().putInt(KEY_ENDLESS_BEST, score).apply()
        }
    }

    fun saveUnlockedLevelsCount(count: Int) {
        val current = prefs.getInt(KEY_UNLOCKED_LEVELS, 1)
        if (count > current) {
            prefs.edit().putInt(KEY_UNLOCKED_LEVELS, count.coerceIn(1, 24)).apply()
        }
    }

    fun saveOwnedItems(items: Set<String>) {
        prefs.edit().putStringSet(KEY_OWNED_ITEMS, items.toSet()).apply()
    }

    fun saveEquippedSkin(id: String) = prefs.edit().putString(KEY_EQUIPPED_SKIN, id).apply()
    fun saveEquippedTheme(id: String) = prefs.edit().putString(KEY_EQUIPPED_THEME, id).apply()
    fun saveEquippedEffect(id: String) = prefs.edit().putString(KEY_EQUIPPED_EFFECT, id).apply()

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putBoolean(KEY_MUSIC, settings.musicEnabled)
            .putBoolean(KEY_SFX, settings.sfxEnabled)
            .putBoolean(KEY_VIBRATION, settings.vibrationEnabled)
            .putString(KEY_GRAPHICS, settings.graphicsQuality.name)
            .putString(KEY_LANGUAGE, settings.language)
            .putBoolean(KEY_ADS_CONSENT, settings.adsConsentAccepted)
            .apply()
    }

    fun incrementGamesPlayed(): Int {
        val next = prefs.getInt(KEY_GAMES_PLAYED, 0) + 1
        prefs.edit().putInt(KEY_GAMES_PLAYED, next).apply()
        return next
    }

    fun todayKey(): String = dateFormat.format(Date())

    fun canClaimDailyReward(lastClaimDate: String): Boolean = lastClaimDate != todayKey()

    fun nextDailyStreakDay(currentStreak: Int, lastClaimDate: String): Int {
        if (lastClaimDate.isBlank()) return 1
        return try {
            val today = todayKey()
            if (lastClaimDate == today) return currentStreak.coerceIn(1, 7)
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = dateFormat.format(cal.time)
            if (lastClaimDate == yesterday) {
                if (currentStreak >= 7) 1 else currentStreak + 1
            } else {
                1
            }
        } catch (_: Exception) {
            1
        }
    }

    fun recordDailyClaim(day: Int) {
        prefs.edit()
            .putInt(KEY_DAILY_STREAK, day.coerceIn(1, 7))
            .putString(KEY_LAST_CLAIM_DATE, todayKey())
            .apply()
    }

    fun clearAllData() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "stack_block_tower_prefs_v1"
        private const val INITIAL_COINS = 250
        private const val KEY_COINS = "coins"
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_ENDLESS_BEST = "endless_best"
        private const val KEY_UNLOCKED_LEVELS = "unlocked_levels"
        private const val KEY_OWNED_ITEMS = "owned_items"
        private const val KEY_EQUIPPED_SKIN = "equipped_skin"
        private const val KEY_EQUIPPED_THEME = "equipped_theme"
        private const val KEY_EQUIPPED_EFFECT = "equipped_effect"
        private const val KEY_MUSIC = "music_enabled"
        private const val KEY_SFX = "sfx_enabled"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_GRAPHICS = "graphics_quality"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_ADS_CONSENT = "ads_consent"
        private const val KEY_DAILY_STREAK = "daily_streak"
        private const val KEY_LAST_CLAIM_DATE = "last_claim_date"
        private const val KEY_GAMES_PLAYED = "games_played"
    }
}
