package com.petalworks.verdance.data

/** Difficulty presets — all three numbers are actually consumed by the engine (how fast the
 * blight spawns, how fast it grows once spawned, and how fast the player's seed supply refills). */
enum class Difficulty(
    val label: String,
    val blightSpawnMul: Float,
    val blightGrowthMul: Float,
    val seedRegenMul: Float,
) {
    GENTLE_SEASON("Gentle Season", 1.3f, 0.85f, 0.85f),
    GROWING_SEASON("Growing Season", 1.0f, 1.0f, 1.0f),
    HARSH_SEASON("Harsh Season", 0.72f, 1.25f, 1.2f);

    fun next(): Difficulty = entries[(ordinal + 1) % entries.size]
}

/** Permanent upgrades bought with the coins collected during runs. */
enum class UpgradeId(
    val title: String,
    val blurb: String,
    val glyph: String,
    val maxTier: Int,
    val basePrice: Int,
) {
    VAULT("Deep Roots", "+seed capacity", "V", 3, 120),
    GROWTH("Sunlit Soil", "+faster blooming", "G", 3, 130),
    REACH("Wide Roots", "+faster spreading", "R", 3, 140),
    THORNS("Bramble Ward", "blight wilts near mature blooms", "T", 3, 150),
    LIFE("Extra Season", "+1 starting life", "E", 2, 180);

    /** Price of the next tier; returns 0 when the upgrade is maxed. */
    fun priceFor(tier: Int): Int =
        if (tier >= maxTier) 0 else ((basePrice * (1f + tier * 1.3f)) / 10f).toInt() * 10
}

/** Immutable snapshot of the owned tiers, handed to the engine at run start. */
class UpgradeState(private val tiers: Map<UpgradeId, Int>) {
    fun tier(id: UpgradeId): Int = tiers[id] ?: 0
    fun asMap(): Map<UpgradeId, Int> = tiers

    companion object {
        val EMPTY = UpgradeState(emptyMap())
    }
}
