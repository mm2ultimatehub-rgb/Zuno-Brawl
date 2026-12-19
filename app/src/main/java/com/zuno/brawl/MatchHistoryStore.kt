package com.zuno.brawl

import android.content.Context

data class MatchStats(
    val matchesPlayed: Int = 0,
    val bestScore: Int = 0,
    val totalEliminations: Int = 0,
    val totalSeconds: Int = 0
)

/** Local-only results for Zuno Brawl's offline practice matches. */
internal object MatchHistoryStore {
    private const val PREFS = "zuno_local_match_history"
    private const val MATCHES = "matches_played"
    private const val BEST_SCORE = "best_score"
    private const val ELIMINATIONS = "total_eliminations"
    private const val TOTAL_SECONDS = "total_seconds"
    private const val LAST_MATCH_ID = "last_match_id"

    fun load(context: Context): MatchStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return MatchStats(
            matchesPlayed = prefs.getInt(MATCHES, 0),
            bestScore = prefs.getInt(BEST_SCORE, 0),
            totalEliminations = prefs.getInt(ELIMINATIONS, 0),
            totalSeconds = prefs.getInt(TOTAL_SECONDS, 0)
        )
    }

    fun record(context: Context, matchId: Long, score: Int, eliminations: Int, seconds: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(LAST_MATCH_ID, -1L) == matchId) return
        val previous = load(context)
        prefs.edit()
            .putLong(LAST_MATCH_ID, matchId)
            .putInt(MATCHES, previous.matchesPlayed + 1)
            .putInt(BEST_SCORE, maxOf(previous.bestScore, score.coerceAtLeast(0)))
            .putInt(ELIMINATIONS, previous.totalEliminations + eliminations.coerceAtLeast(0))
            .putInt(TOTAL_SECONDS, previous.totalSeconds + seconds.coerceAtLeast(0))
            .apply()
    }
}
