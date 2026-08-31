package com.petalworks.verdance.game

import com.petalworks.verdance.data.Difficulty
import com.petalworks.verdance.data.UpgradeId
import com.petalworks.verdance.data.UpgradeState
import kotlin.random.Random

/**
 * Pure Kotlin game logic — zero Compose imports. [update] is the only per-frame entry point.
 *
 * The whole mechanic: a grid of soil plots. Tapping an empty plot plants a seed (spent from a
 * slowly-regenerating supply) that grows through SPROUT -> BLOOM -> MATURE on its own, unattended,
 * over several seconds. Once MATURE, a plot periodically tries to spread into one random neighbor:
 * claiming it if empty, doing nothing if already yours, and — the actual tension — contesting it if
 * it belongs to the rival Blight, which spawns and spreads by the exact same rules but against you.
 * A contest only succeeds against a neighbor that isn't itself MATURE yet; two MATURE neighbors are
 * a permanent stalemate at that border. The player never touches the outcome of a spread directly —
 * only *where and when to plant* — so the skill is entirely about seeding a defensible front line
 * before the blight's own spread reaches it, not reflexes or aim. No other game in this portfolio
 * has an input that keeps acting on its own, unattended, for seconds after the player lets go, or a
 * mechanic about area *ownership* rather than a score/health resource.
 */
class GameEngine(
    val w: Float,
    val h: Float,
    private val upgrades: UpgradeState,
    private val difficulty: Difficulty,
    seed: Long = System.nanoTime(),
) {
    val unit: Float = w / 1080f

    // ---------------- the grid ----------------
    val cols = 6
    val fieldTop = h * 0.16f
    private val fieldBottomTarget = h * 0.86f
    val cellSize = w / cols
    val rows = (((fieldBottomTarget - fieldTop) / cellSize).toInt()).coerceIn(5, 9)
    val fieldBottom = fieldTop + rows * cellSize
    private val totalCells = rows * cols

    private val cells: Array<Array<Cell>> = Array(rows) { Array(cols) { Cell() } }

    fun ownerAt(row: Int, col: Int): Owner = cells[row][col].owner
    fun stageAt(row: Int, col: Int): Stage = cells[row][col].stage
    fun cellCenterX(col: Int): Float = (col + 0.5f) * cellSize
    fun cellCenterY(row: Int): Float = fieldTop + (row + 0.5f) * cellSize

    private val rng = Random(seed)

    // ---------------- tunables ----------------
    private val maxSeedsBase = 4 + upgrades.tier(UpgradeId.VAULT)
    val maxSeeds: Int get() = maxSeedsBase
    private val seedRegenIntervalBase = 3.2f * difficulty.seedRegenMul
    private var seedRegenTimer = 0f

    private val growthMulFromUpgrade = 1f + 0.18f * upgrades.tier(UpgradeId.GROWTH)
    val sproutDuration: Float = 2.6f / growthMulFromUpgrade
    val bloomDuration: Float = 3.0f / growthMulFromUpgrade
    val spreadInterval: Float = 2.2f / (1f + 0.15f * upgrades.tier(UpgradeId.REACH))

    private val thornsSlowMul = (1f - 0.15f * upgrades.tier(UpgradeId.THORNS)).coerceAtLeast(0.25f)

    private val blightSpawnIntervalBase = 3.4f * difficulty.blightSpawnMul
    private var blightSpawnTimer = 0f

    private val bloomScoreValue = 15
    private val bloomCoinValue = 2
    private val captureScoreValue = 25
    private val captureCoinValue = 4

    private val livesBase = 3 + upgrades.tier(UpgradeId.LIFE)
    val livesMax: Int = livesBase

    // ---------------- run state ----------------
    var seeds = 0; private set
    var lives = 0; private set
    var wave = 1; private set
    var elapsed = 0f; private set
    var score = 0; private set
    var coins = 0; private set
    var territory = 0; private set
    var blightCount = 0; private set
    var over = false; private set
    var cause = Cause.NONE; private set
    var shake = 0f; private set

    // ---------------- particles / popups ----------------
    private val particlesList = ArrayList<Particle>(120)
    val particles: List<Particle> get() = particlesList
    private val popupsList = ArrayList<Popup>(12)
    val popups: List<Popup> get() = popupsList

    // ---------------- callbacks the UI hooks into for sound / haptics ----------------
    var onPlant: (() -> Unit)? = null
    var onBloom: (() -> Unit)? = null
    var onCapture: (() -> Unit)? = null
    var onLoseWave: (() -> Unit)? = null
    var onGameOver: (() -> Unit)? = null

    init { reset() }

    fun reset() {
        for (r in 0 until rows) for (c in 0 until cols) {
            cells[r][c].owner = Owner.NONE
            cells[r][c].stage = Stage.SPROUT
            cells[r][c].stageTimer = 0f
            cells[r][c].spreadTimer = 0f
        }
        particlesList.clear(); popupsList.clear()

        seeds = maxSeeds
        seedRegenTimer = seedRegenIntervalBase
        blightSpawnTimer = blightSpawnIntervalBase

        lives = livesMax
        wave = 1
        elapsed = 0f
        score = 0
        coins = 0
        territory = 0
        blightCount = 0
        over = false
        cause = Cause.NONE
        shake = 0f
    }

    fun update(dt: Float) {
        if (over) return
        elapsed += dt

        updateResources(dt)
        updateGrowth(dt)
        updateSpawns(dt)
        recomputeCounts()
        checkOverrun()
        updateParticles(dt)
        updatePopups(dt)

        if (shake > 0f) shake = (shake - dt * 5f).coerceAtLeast(0f)
    }

    /** The only input: plant a seed in whichever plot the point falls inside, if it's empty and a
     * seed is available. Nothing else in this game is touched directly by the player. */
    fun tapAt(x: Float, y: Float) {
        if (over) return
        if (y < fieldTop || y >= fieldBottom || x < 0f || x >= w) return
        val col = (x / cellSize).toInt().coerceIn(0, cols - 1)
        val row = ((y - fieldTop) / cellSize).toInt().coerceIn(0, rows - 1)
        val cell = cells[row][col]
        if (cell.owner != Owner.NONE) return
        if (seeds <= 0) return
        seeds--
        cell.owner = Owner.PLAYER
        cell.stage = Stage.SPROUT
        cell.stageTimer = sproutDuration
        spawnParticleAt(cellCenterX(col), cellCenterY(row), Tint.PLAYER, 0.5f, 6)
        onPlant?.invoke()
    }

    // ---------------- resources ----------------

    private fun updateResources(dt: Float) {
        seedRegenTimer -= dt
        if (seedRegenTimer <= 0f) {
            seedRegenTimer = seedRegenIntervalBase
            if (seeds < maxSeeds) seeds++
        }
    }

    // ---------------- growth ----------------

    private fun updateGrowth(dt: Float) {
        for (r in 0 until rows) for (c in 0 until cols) {
            val cell = cells[r][c]
            if (cell.owner == Owner.NONE) continue

            var effDt = dt
            if (cell.owner == Owner.BLIGHT) {
                effDt *= difficulty.blightGrowthMul
                if (hasMaturePlayerNeighbor(r, c)) effDt *= thornsSlowMul
            }

            if (cell.stage != Stage.MATURE) {
                cell.stageTimer -= effDt
                if (cell.stageTimer <= 0f) advanceStage(r, c)
            } else {
                cell.spreadTimer -= effDt
                if (cell.spreadTimer <= 0f) attemptSpread(r, c)
            }
        }
    }

    private fun advanceStage(row: Int, col: Int) {
        val cell = cells[row][col]
        when (cell.stage) {
            Stage.SPROUT -> {
                cell.stage = Stage.BLOOM
                cell.stageTimer = bloomDuration
            }
            Stage.BLOOM -> {
                cell.stage = Stage.MATURE
                cell.spreadTimer = spreadInterval
                if (cell.owner == Owner.PLAYER) {
                    score += bloomScoreValue
                    coins += bloomCoinValue
                    popupsList.add(popupAt(cellCenterX(col), cellCenterY(row), "+$bloomScoreValue", Tint.PLAYER))
                    spawnParticleAt(cellCenterX(col), cellCenterY(row), Tint.PLAYER, 0.9f, 12)
                    onBloom?.invoke()
                }
            }
            Stage.MATURE -> Unit
        }
    }

    private fun attemptSpread(row: Int, col: Int) {
        val cell = cells[row][col]
        val neighbors = neighborsOf(row, col)
        if (neighbors.isNotEmpty()) {
            val (tRow, tCol) = neighbors[rng.nextInt(neighbors.size)]
            resolveSpread(row, col, tRow, tCol)
        }
        cell.spreadTimer = spreadInterval
    }

    /** Pure resolution of one spread attempt, no RNG — directly testable and directly reusable by
     * [attemptSpread]'s random neighbor pick. */
    private fun resolveSpread(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int) {
        val from = cells[fromRow][fromCol]
        val target = cells[toRow][toCol]
        val owner = from.owner
        when {
            target.owner == Owner.NONE -> {
                target.owner = owner
                target.stage = Stage.SPROUT
                target.stageTimer = sproutDuration
                if (owner == Owner.PLAYER) spawnParticleAt(cellCenterX(toCol), cellCenterY(toRow), Tint.PLAYER, 0.4f, 4)
            }
            target.owner == owner -> Unit
            target.stage == Stage.MATURE -> Unit // stalemate: two mature neighbors never take each other
            else -> {
                target.owner = owner
                target.stage = Stage.SPROUT
                target.stageTimer = sproutDuration
                if (owner == Owner.PLAYER) {
                    score += captureScoreValue
                    coins += captureCoinValue
                    popupsList.add(popupAt(cellCenterX(toCol), cellCenterY(toRow), "+$captureScoreValue", Tint.PLAYER))
                    spawnParticleAt(cellCenterX(toCol), cellCenterY(toRow), Tint.PLAYER, 0.9f, 10)
                    onCapture?.invoke()
                }
            }
        }
    }

    private fun hasMaturePlayerNeighbor(row: Int, col: Int): Boolean {
        for ((r, c) in neighborsOf(row, col)) {
            val n = cells[r][c]
            if (n.owner == Owner.PLAYER && n.stage == Stage.MATURE) return true
        }
        return false
    }

    private fun neighborsOf(row: Int, col: Int): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>(4)
        if (row > 0) out.add(row - 1 to col)
        if (row < rows - 1) out.add(row + 1 to col)
        if (col > 0) out.add(row to col - 1)
        if (col < cols - 1) out.add(row to col + 1)
        return out
    }

    // ---------------- blight spawns ----------------

    private fun updateSpawns(dt: Float) {
        blightSpawnTimer -= dt
        if (blightSpawnTimer <= 0f) {
            blightSpawnTimer = blightSpawnIntervalBase / (1f + 0.08f * (wave - 1))
            spawnBlight()
        }
    }

    private fun spawnBlight() {
        val empties = ArrayList<Pair<Int, Int>>(totalCells)
        for (r in 0 until rows) for (c in 0 until cols) if (cells[r][c].owner == Owner.NONE) empties.add(r to c)
        if (empties.isEmpty()) return
        val (r, c) = empties[rng.nextInt(empties.size)]
        val cell = cells[r][c]
        cell.owner = Owner.BLIGHT
        cell.stage = Stage.SPROUT
        cell.stageTimer = sproutDuration
    }

    // ---------------- overrun / waves ----------------

    private fun recomputeCounts() {
        var t = 0
        var b = 0
        for (r in 0 until rows) for (c in 0 until cols) when (cells[r][c].owner) {
            Owner.PLAYER -> t++
            Owner.BLIGHT -> b++
            Owner.NONE -> Unit
        }
        territory = t
        blightCount = b
    }

    private fun overrunFraction(): Float = (0.65f - 0.03f * (wave - 1)).coerceAtLeast(0.45f)

    private fun checkOverrun() {
        if (blightCount < totalCells * overrunFraction()) return
        shake = 1f
        lives--
        if (lives <= 0) {
            over = true
            cause = Cause.OVERRUN
            onGameOver?.invoke()
        } else {
            wave++
            for (r in 0 until rows) for (c in 0 until cols) {
                cells[r][c].owner = Owner.NONE
                cells[r][c].stage = Stage.SPROUT
                cells[r][c].stageTimer = 0f
                cells[r][c].spreadTimer = 0f
            }
            seeds = maxSeeds
            seedRegenTimer = seedRegenIntervalBase
            blightSpawnTimer = blightSpawnIntervalBase
            onLoseWave?.invoke()
        }
    }

    // ---------------- particles / popups ----------------

    private fun spawnParticleAt(x: Float, y: Float, tint: Int, life: Float, count: Int) {
        repeat(count) {
            val a = rng.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = (60f + rng.nextFloat() * 90f) * unit
            particlesList.add(
                Particle(
                    x, y,
                    kotlin.math.cos(a) * speed, kotlin.math.sin(a) * speed,
                    life, life, tint, (3f + rng.nextFloat() * 3f) * unit,
                ),
            )
        }
    }

    private fun popupAt(x: Float, y: Float, text: String, tint: Int) = Popup(x, y, text, 0.8f, tint)

    private fun updateParticles(dt: Float) {
        for (p in particlesList) {
            p.x += p.vx * dt; p.y += p.vy * dt; p.life -= dt
        }
        particlesList.removeAll { it.life <= 0f }
    }

    private fun updatePopups(dt: Float) {
        for (p in popupsList) { p.worldY -= 26f * unit * dt; p.life -= dt }
        popupsList.removeAll { it.life <= 0f }
    }

    // ---------------- test-only hooks ----------------

    internal fun debugSetCell(row: Int, col: Int, owner: Owner, stage: Stage, stageTimer: Float = 0f, spreadTimer: Float = 0f) {
        val cell = cells[row][col]
        cell.owner = owner
        cell.stage = stage
        cell.stageTimer = stageTimer
        cell.spreadTimer = spreadTimer
    }

    internal fun debugSpreadFrom(fromRow: Int, fromCol: Int, toRow: Int, toCol: Int) = resolveSpread(fromRow, fromCol, toRow, toCol)

    internal fun debugSetSeeds(n: Int) { seeds = n }

    internal fun debugCellSnapshot(row: Int, col: Int): Cell = cells[row][col]
}
