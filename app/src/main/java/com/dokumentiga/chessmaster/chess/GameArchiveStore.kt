package com.dokumentiga.chessmaster.chess

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class GameArchive(
    val id: String,
    val playedAt: Long,
    val result: String,
    val termination: String,
    val moveCount: Int,
    val pgn: String,
    val finalFen: String,
    val difficulty: String,
    val initialFen: String = "",
    val movesUci: List<String> = emptyList(),
    val clockMinutes: Int
)

object GameArchiveStore {
    private const val KEY = "game_archives"
    private const val MAX_ARCHIVES = 100

    fun load(preferences: SharedPreferences): List<GameArchive> {
        val array = runCatching { JSONArray(preferences.getString(KEY, "[]")) }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(
                    GameArchive(
                        id = item.optString("id"),
                        playedAt = item.optLong("playedAt"),
                        result = item.optString("result"),
                        termination = item.optString("termination"),
                        moveCount = item.optInt("moveCount"),
                        pgn = item.optString("pgn"),
                        finalFen = item.optString("finalFen"),
                        difficulty = item.optString("difficulty"),
                        initialFen = item.optString("initialFen"),
                        movesUci = runCatching {
                            val savedMoves = item.optJSONArray("movesUci") ?: JSONArray()
                            (0 until savedMoves.length()).mapNotNull { savedMoves.optString(it).takeIf(String::isNotBlank) }
                        }.getOrDefault(emptyList()),
                        clockMinutes = item.optInt("clockMinutes", 5)
                    )
                )
            }
        }.sortedByDescending { it.playedAt }
    }

    fun add(preferences: SharedPreferences, archive: GameArchive) {
        val existing = load(preferences).filterNot { it.id == archive.id }
        val array = JSONArray()
        (listOf(archive) + existing).take(MAX_ARCHIVES).forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("playedAt", item.playedAt)
                    .put("result", item.result)
                    .put("termination", item.termination)
                    .put("moveCount", item.moveCount)
                    .put("pgn", item.pgn)
                    .put("finalFen", item.finalFen)
                    .put("difficulty", item.difficulty)
                    .put("initialFen", item.initialFen)
                    .put("movesUci", JSONArray(item.movesUci))
                    .put("clockMinutes", item.clockMinutes)
            )
        }
        preferences.edit().putString(KEY, array.toString()).apply()
    }

    fun deleteAll(preferences: SharedPreferences) {
        preferences.edit().remove(KEY).apply()
    }
}
