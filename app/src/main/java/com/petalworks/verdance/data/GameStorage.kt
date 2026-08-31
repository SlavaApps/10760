package com.petalworks.verdance.data

import android.content.Context

/** One finished run, for the Scores screen. */
data class RunEntry(val score: Int, val coins: Int, val timeMillis: Long)

/**
 * Everything that must survive an app restart: best score, coins, upgrade tiers, run history
 * and the settings toggles. Plain SharedPreferences — no database needed.
 */
class GameStorage(context: Context) {

    private val prefs = context.getSharedPreferences("verdance", Context.MODE_PRIVATE)

    var bestScore: Int
        get() = prefs.getInt(KEY_BEST, 0)
        private set(value) = prefs.edit().putInt(KEY_BEST, value).apply()

    var coins: Int
        get() = prefs.getInt(KEY_COINS, 0)
        set(value) = prefs.edit().putInt(KEY_COINS, value.coerceAtLeast(0)).apply()

    var sfxEnabled: Boolean
        get() = prefs.getBoolean(KEY_SFX, true)
        set(value) = prefs.edit().putBoolean(KEY_SFX, value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATE, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATE, value).apply()

    var difficulty: Difficulty
        get() = runCatching { Difficulty.valueOf(prefs.getString(KEY_DIFF, null) ?: "") }
            .getOrDefault(Difficulty.GROWING_SEASON)
        set(value) = prefs.edit().putString(KEY_DIFF, value.name).apply()

    var seenHowTo: Boolean
        get() = prefs.getBoolean(KEY_HOWTO, false)
        set(value) = prefs.edit().putBoolean(KEY_HOWTO, value).apply()

    var totalRuns: Int
        get() = prefs.getInt(KEY_RUNS, 0)
        private set(value) = prefs.edit().putInt(KEY_RUNS, value).apply()

    var totalCoinsEver: Int
        get() = prefs.getInt(KEY_TOTAL_COINS, 0)
        private set(value) = prefs.edit().putInt(KEY_TOTAL_COINS, value).apply()

    // ---------------- upgrades ----------------

    fun tier(id: UpgradeId): Int = prefs.getInt(upgradeKey(id), 0)

    fun upgrades(): UpgradeState =
        UpgradeState(UpgradeId.entries.associateWith { tier(it) })

    /** Buys the next tier if it is affordable; returns true when the purchase happened. */
    fun buy(id: UpgradeId): Boolean {
        val current = tier(id)
        if (current >= id.maxTier) return false
        val price = id.priceFor(current)
        if (price <= 0 || coins < price) return false
        coins -= price
        prefs.edit().putInt(upgradeKey(id), current + 1).apply()
        return true
    }

    // ---------------- runs ----------------

    /** Records a finished run. Called from every exit path, not only on death. */
    fun recordRun(score: Int, coinsEarned: Int): Int {
        coins += coinsEarned
        totalRuns += 1
        totalCoinsEver += coinsEarned
        if (score > bestScore) bestScore = score
        val entries = loadHistory().toMutableList()
        entries.add(0, RunEntry(score, coinsEarned, System.currentTimeMillis()))
        val serialized = entries.take(MAX_HISTORY)
            .joinToString(";") { "${it.score}:${it.coins}:${it.timeMillis}" }
        prefs.edit().putString(KEY_HISTORY, serialized).apply()
        return bestScore
    }

    fun loadHistory(): List<RunEntry> {
        val raw = prefs.getString(KEY_HISTORY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { part ->
            val bits = part.split(":")
            val score = bits.getOrNull(0)?.toIntOrNull()
            val coinsEarned = bits.getOrNull(1)?.toIntOrNull()
            val time = bits.getOrNull(2)?.toLongOrNull()
            if (score != null && coinsEarned != null && time != null) RunEntry(score, coinsEarned, time) else null
        }
    }

    private fun upgradeKey(id: UpgradeId) = "up_${id.name.lowercase()}"

    private companion object {
        const val KEY_BEST = "best_score"
        const val KEY_COINS = "coins"
        const val KEY_SFX = "sfx_enabled"
        const val KEY_VIBRATE = "vibration_enabled"
        const val KEY_DIFF = "difficulty"
        const val KEY_HOWTO = "seen_howto"
        const val KEY_RUNS = "total_runs"
        const val KEY_TOTAL_COINS = "total_coins_ever"
        const val KEY_HISTORY = "history"
        const val MAX_HISTORY = 20
    }
}
