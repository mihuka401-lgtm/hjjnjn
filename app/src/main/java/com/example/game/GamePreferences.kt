package com.example.game

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameDataStore by preferencesDataStore(name = "otberi_pc_prefs")

data class PersistedProgress(
    val soundEnabled: Boolean = true,
    val bestScore: Int = 0,
    val totalDiamonds: Int = 0,
    val totalWins: Int = 0,
    val totalBlocksBroken: Int = 0,
    val unlockedDay: Int = 1,
    val seenTutorial: Boolean = false,
    val bestStarsByDay: Map<Int, Int> = emptyMap(),
    val upgrades: Map<UpgradeType, Int> = emptyMap()
)

class GamePreferences(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val BEST_SCORE = intPreferencesKey("best_score")
        val TOTAL_DIAMONDS = intPreferencesKey("total_diamonds")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val TOTAL_BLOCKS = intPreferencesKey("total_blocks")
        val UNLOCKED_DAY = intPreferencesKey("unlocked_day")
        val SEEN_TUTORIAL = booleanPreferencesKey("seen_tutorial")
        fun dayStars(day: Int) = intPreferencesKey("day_${day}_stars")
        fun upgradeLevel(type: UpgradeType) = intPreferencesKey("upg_${type.name.lowercase()}")
    }

    val progressFlow: Flow<PersistedProgress> = context.gameDataStore.data.map { prefs ->
        val stars = buildMap {
            for (day in 1..CAMPAIGN_DAYS.size) {
                val value = prefs[Keys.dayStars(day)] ?: 0
                if (value > 0) put(day, value)
            }
        }
        val upgrades = buildMap {
            UpgradeType.entries.forEach { type ->
                put(type, (prefs[Keys.upgradeLevel(type)] ?: 0).coerceIn(0, type.maxLevel))
            }
        }
        PersistedProgress(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            totalDiamonds = prefs[Keys.TOTAL_DIAMONDS] ?: 0,
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            totalBlocksBroken = prefs[Keys.TOTAL_BLOCKS] ?: 0,
            unlockedDay = (prefs[Keys.UNLOCKED_DAY] ?: 1).coerceIn(1, CAMPAIGN_DAYS.size),
            seenTutorial = prefs[Keys.SEEN_TUTORIAL] ?: false,
            bestStarsByDay = stars,
            upgrades = upgrades
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun markTutorialSeen() {
        context.gameDataStore.edit { it[Keys.SEEN_TUTORIAL] = true }
    }

    suspend fun purchaseUpgrade(type: UpgradeType): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val currentLvl = prefs[Keys.upgradeLevel(type)] ?: 0
            if (currentLvl >= type.maxLevel) return@edit
            val cost = type.costForNext(currentLvl)
            val diamonds = prefs[Keys.TOTAL_DIAMONDS] ?: 0
            if (diamonds >= cost) {
                prefs[Keys.TOTAL_DIAMONDS] = diamonds - cost
                prefs[Keys.upgradeLevel(type)] = currentLvl + 1
                success = true
            }
        }
        return success
    }

    suspend fun recordVictory(
        dayNumber: Int,
        stars: Int,
        score: Int,
        diamondsEarned: Int,
        blocksBroken: Int
    ) {
        context.gameDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            if (score > currentBest) prefs[Keys.BEST_SCORE] = score

            val currentDiamonds = prefs[Keys.TOTAL_DIAMONDS] ?: 0
            prefs[Keys.TOTAL_DIAMONDS] = currentDiamonds + diamondsEarned

            val currentWins = prefs[Keys.TOTAL_WINS] ?: 0
            prefs[Keys.TOTAL_WINS] = currentWins + 1

            val currentBlocks = prefs[Keys.TOTAL_BLOCKS] ?: 0
            prefs[Keys.TOTAL_BLOCKS] = currentBlocks + blocksBroken

            val currentUnlocked = prefs[Keys.UNLOCKED_DAY] ?: 1
            val nextUnlocked = (dayNumber + 1).coerceAtMost(CAMPAIGN_DAYS.size)
            if (nextUnlocked > currentUnlocked) prefs[Keys.UNLOCKED_DAY] = nextUnlocked

            val key = Keys.dayStars(dayNumber)
            val prevStars = prefs[key] ?: 0
            if (stars > prevStars) prefs[key] = stars
        }
    }
}
