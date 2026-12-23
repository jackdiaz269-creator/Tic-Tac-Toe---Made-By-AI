package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.Player
import com.example.game.RoundRecord
import com.example.game.ScoreboardState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tic_tac_toe_prefs",
)

data class PersistedGameData(
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: Difficulty = Difficulty.HARD,
    val humanSymbol: Player = Player.X,
    val hapticsEnabled: Boolean = true,
    val darkModeOverride: Boolean? = null,
    val scoreboard: ScoreboardState = ScoreboardState(),
    val recentRounds: List<RoundRecord> = emptyList(),
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("mode")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val HUMAN_SYMBOL = stringPreferencesKey("human_symbol")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DARK_MODE_OVERRIDE = stringPreferencesKey("dark_mode_override")
        val SCORE_X = intPreferencesKey("score_x")
        val SCORE_O = intPreferencesKey("score_o")
        val DRAWS = intPreferencesKey("draws")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val STREAK_HOLDER = stringPreferencesKey("streak_holder")
        val RECENT_ROUNDS = stringPreferencesKey("recent_rounds")
    }

    val data: Flow<PersistedGameData> = context.gamePreferencesDataStore.data.map { prefs ->
        val mode = prefs[Keys.MODE]?.let { name ->
            GameMode.entries.firstOrNull { it.name == name }
        } ?: GameMode.VS_AI

        val difficulty = prefs[Keys.DIFFICULTY]?.let { name ->
            Difficulty.entries.firstOrNull { it.name == name }
        } ?: Difficulty.HARD

        val humanSymbol = prefs[Keys.HUMAN_SYMBOL]?.let { name ->
            Player.entries.firstOrNull { it.name == name }
        } ?: Player.X

        val darkModeOverride = when (prefs[Keys.DARK_MODE_OVERRIDE]) {
            "DARK" -> true
            "LIGHT" -> false
            else -> null
        }

        val streakHolder = prefs[Keys.STREAK_HOLDER]?.let { name ->
            Player.entries.firstOrNull { it.name == name }
        }

        PersistedGameData(
            mode = mode,
            difficulty = difficulty,
            humanSymbol = humanSymbol,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            darkModeOverride = darkModeOverride,
            scoreboard = ScoreboardState(
                xWins = prefs[Keys.SCORE_X] ?: 0,
                oWins = prefs[Keys.SCORE_O] ?: 0,
                draws = prefs[Keys.DRAWS] ?: 0,
                streakCount = prefs[Keys.STREAK_COUNT] ?: 0,
                streakHolder = streakHolder,
            ),
            recentRounds = decodeRounds(prefs[Keys.RECENT_ROUNDS].orEmpty()),
        )
    }

    suspend fun saveSettings(
        mode: GameMode,
        difficulty: Difficulty,
        humanSymbol: Player,
    ) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.MODE] = mode.name
            prefs[Keys.DIFFICULTY] = difficulty.name
            prefs[Keys.HUMAN_SYMBOL] = humanSymbol.name
        }
    }

    suspend fun saveHaptics(enabled: Boolean) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun saveDarkModeOverride(override: Boolean?) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = when (override) {
                true -> "DARK"
                false -> "LIGHT"
                null -> "SYSTEM"
            }
        }
    }

    suspend fun saveScoresAndHistory(
        scoreboard: ScoreboardState,
        recentRounds: List<RoundRecord>,
    ) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.SCORE_X] = scoreboard.xWins
            prefs[Keys.SCORE_O] = scoreboard.oWins
            prefs[Keys.DRAWS] = scoreboard.draws
            prefs[Keys.STREAK_COUNT] = scoreboard.streakCount
            if (scoreboard.streakHolder != null) {
                prefs[Keys.STREAK_HOLDER] = scoreboard.streakHolder.name
            } else {
                prefs.remove(Keys.STREAK_HOLDER)
            }
            prefs[Keys.RECENT_ROUNDS] = encodeRounds(recentRounds)
        }
    }

    suspend fun clearScoresAndHistory() {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.SCORE_X] = 0
            prefs[Keys.SCORE_O] = 0
            prefs[Keys.DRAWS] = 0
            prefs[Keys.STREAK_COUNT] = 0
            prefs.remove(Keys.STREAK_HOLDER)
            prefs.remove(Keys.RECENT_ROUNDS)
        }
    }

    private fun encodeRounds(rounds: List<RoundRecord>): String =
        rounds.take(MAX_HISTORY_ITEMS).joinToString(separator = ";") { r ->
            listOf(
                r.id.toString(),
                r.winner?.name ?: "DRAW",
                r.mode.name,
                r.difficulty?.name ?: "NONE",
                r.moveCount.toString(),
                r.timestampMillis.toString(),
            ).joinToString(separator = ",")
        }

    private fun decodeRounds(encoded: String): List<RoundRecord> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size != 6) return@mapNotNull null
            val id = parts[0].toLongOrNull() ?: return@mapNotNull null
            val winner = if (parts[1] == "DRAW") null else Player.entries.firstOrNull { it.name == parts[1] }
            val mode = GameMode.entries.firstOrNull { it.name == parts[2] } ?: return@mapNotNull null
            val difficulty = if (parts[3] == "NONE") null else Difficulty.entries.firstOrNull { it.name == parts[3] }
            val moveCount = parts[4].toIntOrNull() ?: return@mapNotNull null
            val timestamp = parts[5].toLongOrNull() ?: return@mapNotNull null
            RoundRecord(
                id = id,
                winner = winner,
                mode = mode,
                difficulty = difficulty,
                moveCount = moveCount,
                timestampMillis = timestamp,
            )
        }
    }

    companion object {
        const val MAX_HISTORY_ITEMS = 20
    }
}
