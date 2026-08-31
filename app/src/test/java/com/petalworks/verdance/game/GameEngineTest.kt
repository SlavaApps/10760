package com.petalworks.verdance.game

import com.petalworks.verdance.data.Difficulty
import com.petalworks.verdance.data.UpgradeId
import com.petalworks.verdance.data.UpgradeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The engine has no Compose imports, so it runs as a plain JVM test. Spread resolution is exposed
 * as a pure, RNG-free function (`debugSpreadFrom`) so every ownership-contest outcome is asserted
 * exactly rather than swept across seeds — the grid/growth system has no chaotic physics at all,
 * closer in spirit to Lumen's/Umbra's fully-deterministic hook-based tests than to a bot-driven one.
 */
class GameEngineTest {

    private val w = 1080f
    private val h = 2200f

    private fun upgrades(vararg pairs: Pair<UpgradeId, Int>) = UpgradeState(pairs.toMap())

    // A center cell with all four neighbors in-bounds, for spread tests. Verified against this
    // class's own w/h at rows=8/cols=6 (row 3, col 2 is safely interior for any rows>=5).
    private val cRow = 3
    private val cCol = 2

    private fun fillBlight(engine: GameEngine, count: Int) {
        var placed = 0
        outer@ for (r in 0 until engine.rows) for (c in 0 until engine.cols) {
            if (placed >= count) break@outer
            engine.debugSetCell(r, c, Owner.BLIGHT, Stage.BLOOM)
            placed++
        }
    }

    @Test
    fun `tapping an empty cell plants a player sprout and spends one seed`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        val seedsBefore = engine.seeds
        engine.tapAt(engine.cellCenterX(cCol), engine.cellCenterY(cRow))
        assertEquals(Owner.PLAYER, engine.ownerAt(cRow, cCol))
        assertEquals(Stage.SPROUT, engine.stageAt(cRow, cCol))
        assertEquals(seedsBefore - 1, engine.seeds)
    }

    @Test
    fun `tapping an already-occupied cell does nothing`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.BLIGHT, Stage.SPROUT)
        val seedsBefore = engine.seeds
        engine.tapAt(engine.cellCenterX(cCol), engine.cellCenterY(cRow))
        assertEquals(Owner.BLIGHT, engine.ownerAt(cRow, cCol))
        assertEquals(seedsBefore, engine.seeds)
    }

    @Test
    fun `tapping with zero seeds does nothing`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetSeeds(0)
        engine.tapAt(engine.cellCenterX(cCol), engine.cellCenterY(cRow))
        assertEquals(Owner.NONE, engine.ownerAt(cRow, cCol))
    }

    @Test
    fun `tapping above the field does nothing`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        val seedsBefore = engine.seeds
        engine.tapAt(engine.cellCenterX(cCol), engine.fieldTop - 10f)
        assertEquals(seedsBefore, engine.seeds)
    }

    @Test
    fun `a sprout advances to bloom when its stage timer elapses`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.SPROUT, stageTimer = 0.01f)
        engine.update(0.02f)
        assertEquals(Stage.BLOOM, engine.stageAt(cRow, cCol))
    }

    @Test
    fun `a bloom advances to mature and scores points`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.BLOOM, stageTimer = 0.01f)
        val scoreBefore = engine.score
        val coinsBefore = engine.coins
        engine.update(0.02f)
        assertEquals(Stage.MATURE, engine.stageAt(cRow, cCol))
        assertTrue(engine.score > scoreBefore)
        assertTrue(engine.coins > coinsBefore)
        assertTrue("a freshly matured cell should have a spread timer running", engine.debugCellSnapshot(cRow, cCol).spreadTimer > 0f)
    }

    @Test
    fun `spreading into an empty neighbor claims it`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.MATURE)
        engine.debugSpreadFrom(cRow, cCol, cRow - 1, cCol)
        assertEquals(Owner.PLAYER, engine.ownerAt(cRow - 1, cCol))
        assertEquals(Stage.SPROUT, engine.stageAt(cRow - 1, cCol))
    }

    @Test
    fun `spreading into an already-owned neighbor is a no-op`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.MATURE)
        engine.debugSetCell(cRow - 1, cCol, Owner.PLAYER, Stage.BLOOM, stageTimer = 1.5f)
        engine.debugSpreadFrom(cRow, cCol, cRow - 1, cCol)
        assertEquals(Stage.BLOOM, engine.stageAt(cRow - 1, cCol))
    }

    @Test
    fun `spreading into a mature enemy neighbor is a stalemate`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.MATURE)
        engine.debugSetCell(cRow - 1, cCol, Owner.BLIGHT, Stage.MATURE)
        engine.debugSpreadFrom(cRow, cCol, cRow - 1, cCol)
        assertEquals(Owner.BLIGHT, engine.ownerAt(cRow - 1, cCol))
    }

    @Test
    fun `spreading into a non-mature enemy neighbor converts it and scores a capture bonus`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.MATURE)
        engine.debugSetCell(cRow - 1, cCol, Owner.BLIGHT, Stage.SPROUT, stageTimer = 1.5f)
        val scoreBefore = engine.score
        engine.debugSpreadFrom(cRow, cCol, cRow - 1, cCol)
        assertEquals(Owner.PLAYER, engine.ownerAt(cRow - 1, cCol))
        assertEquals(Stage.SPROUT, engine.stageAt(cRow - 1, cCol))
        assertTrue(engine.score > scoreBefore)
    }

    @Test
    fun `seeds regenerate over time up to the capped maximum`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.debugSetSeeds(0)
        engine.update(4f)
        assertEquals(1, engine.seeds)
        repeat(6) { engine.update(4f) }
        assertEquals(engine.maxSeeds, engine.seeds)
    }

    @Test
    fun `blight spawns on an empty cell on its own timer`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        assertEquals(0, engine.blightCount)
        engine.update(4f)
        assertEquals(1, engine.blightCount)
    }

    @Test
    fun `overrunning the field costs a life and resets the grid for the next wave`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        val livesBefore = engine.lives
        fillBlight(engine, (engine.rows * engine.cols * 0.7f).toInt())
        engine.update(0.01f)
        assertEquals(livesBefore - 1, engine.lives)
        assertEquals(2, engine.wave)
        assertEquals(Owner.NONE, engine.ownerAt(0, 0))
    }

    @Test
    fun `losing the last life ends the run with cause OVERRUN`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        var guard = 0
        while (!engine.over && guard < 10) {
            fillBlight(engine, (engine.rows * engine.cols * 0.9f).toInt())
            engine.update(0.01f)
            guard++
        }
        assertTrue(engine.over)
        assertEquals(Cause.OVERRUN, engine.cause)
        assertEquals(0, engine.lives)
    }

    @Test
    fun `the VAULT upgrade increases max seed capacity`() {
        val base = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 9L)
        val upgraded = GameEngine(w, h, upgrades(UpgradeId.VAULT to 3), Difficulty.GROWING_SEASON, seed = 9L)
        assertTrue(upgraded.maxSeeds > base.maxSeeds)
    }

    @Test
    fun `the GROWTH upgrade shortens bloom timings`() {
        val base = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 9L)
        val upgraded = GameEngine(w, h, upgrades(UpgradeId.GROWTH to 3), Difficulty.GROWING_SEASON, seed = 9L)
        assertTrue(upgraded.sproutDuration < base.sproutDuration)
        assertTrue(upgraded.bloomDuration < base.bloomDuration)
    }

    @Test
    fun `the THORNS upgrade slows blight growth next to a mature player cell`() {
        val base = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 9L)
        val thorned = GameEngine(w, h, upgrades(UpgradeId.THORNS to 3), Difficulty.GROWING_SEASON, seed = 9L)
        for (e in listOf(base, thorned)) {
            // spreadTimer is set well beyond the test window so the mature player cell's own
            // spread attempt can't fire and convert the very blight cell being measured.
            e.debugSetCell(cRow, cCol, Owner.PLAYER, Stage.MATURE, spreadTimer = 999f)
            e.debugSetCell(cRow - 1, cCol, Owner.BLIGHT, Stage.SPROUT, stageTimer = 1.0f)
            e.update(0.4f)
        }
        val baseRemaining = base.debugCellSnapshot(cRow - 1, cCol).stageTimer
        val thornedRemaining = thorned.debugCellSnapshot(cRow - 1, cCol).stageTimer
        assertTrue("blight next to a mature player cell should grow slower under THORNS", thornedRemaining > baseRemaining)
    }

    @Test
    fun `reset clears the grid back to a fresh run`() {
        val engine = GameEngine(w, h, UpgradeState.EMPTY, Difficulty.GROWING_SEASON, seed = 1L)
        engine.tapAt(engine.cellCenterX(cCol), engine.cellCenterY(cRow))
        engine.debugSetCell(0, 0, Owner.BLIGHT, Stage.MATURE)

        engine.reset()

        assertEquals(0, engine.score)
        assertEquals(0, engine.coins)
        assertEquals(1, engine.wave)
        assertEquals(engine.maxSeeds, engine.seeds)
        assertEquals(engine.livesMax, engine.lives)
        assertEquals(Owner.NONE, engine.ownerAt(cRow, cCol))
        assertEquals(Owner.NONE, engine.ownerAt(0, 0))
        assertTrue(!engine.over)
    }
}
