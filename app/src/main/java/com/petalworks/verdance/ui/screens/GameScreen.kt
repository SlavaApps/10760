package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.petalworks.verdance.audio.Sfx
import com.petalworks.verdance.audio.SoundManager
import com.petalworks.verdance.data.GameStorage
import com.petalworks.verdance.game.Cause
import com.petalworks.verdance.game.GameEngine
import com.petalworks.verdance.game.Tint
import com.petalworks.verdance.telemetry.Telemetry
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BlightThorn
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.BloomPink
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.SoilLine
import com.petalworks.verdance.ui.theme.SoilMid
import com.petalworks.verdance.ui.theme.Warn

@Composable
fun GameScreen(
    storage: GameStorage,
    sound: SoundManager,
    onExit: () -> Unit,
    onShop: () -> Unit,
) {
    val difficulty = remember { storage.difficulty }
    val upgrades = remember { storage.upgrades() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }

        var tick by remember { mutableIntStateOf(0) }
        var paused by remember { mutableStateOf(false) }
        var isOver by remember { mutableStateOf(false) }
        var overHandled by remember { mutableStateOf(false) }
        var bestNow by remember { mutableIntStateOf(storage.bestScore) }
        var newRecord by remember { mutableStateOf(false) }
        var runCoins by remember { mutableIntStateOf(0) }

        val engine = remember(wPx, hPx) {
            GameEngine(wPx, hPx, upgrades, difficulty).also { e ->
                e.onPlant = { sound.play(Sfx.PLANT) }
                e.onBloom = { sound.play(Sfx.BLOOM) }
                e.onCapture = { sound.play(Sfx.CAPTURE); sound.vibrate(25) }
                e.onLoseWave = { sound.play(Sfx.OVERRUN); sound.vibrate(70) }
                e.onGameOver = { sound.play(Sfx.GAMEOVER); sound.vibrate(90) }
            }
        }

        LaunchedEffect(engine) {
            Telemetry.event("game_start", "difficulty" to difficulty.name, "best" to storage.bestScore)
        }

        fun bankRun() {
            if (overHandled) return
            overHandled = true
            runCoins = engine.coins
            val previousBest = storage.bestScore
            bestNow = storage.recordRun(score = engine.score, coinsEarned = engine.coins)
            newRecord = engine.score > previousBest && engine.score > 0
            Telemetry.event(
                "game_over",
                "score" to engine.score, "best" to bestNow,
                "coins" to engine.coins, "wave" to engine.wave, "cause" to engine.cause.name.lowercase(),
            )
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_PAUSE && !isOver) paused = true
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        LaunchedEffect(engine) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    if (last != 0L && !paused && !isOver) {
                        val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                        engine.update(dt)
                        if (engine.over && !isOver) {
                            isOver = true
                            bankRun()
                        }
                    }
                    last = now
                    tick++
                }
            }
        }

        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(engine) {
                    // The only input: tap a plot of soil to plant a seed there. Nothing else in
                    // this game responds to touch at all — every plant then grows and spreads on
                    // its own clock, unattended, for as long as it takes.
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        if (!paused && !isOver) engine.tapAt(down.position.x, down.position.y)
                    }
                },
        ) {
            @Suppress("UNUSED_EXPRESSION") tick

            drawRect(SoilLine.copy(alpha = 0.4f), topLeft = androidx.compose.ui.geometry.Offset(0f, engine.fieldTop - engine.unit), size = androidx.compose.ui.geometry.Size(size.width, engine.unit * 2f))
            drawGrid(engine)
            drawParticles(engine.particles)

            if (engine.shake > 0f) {
                drawRect(Warn.copy(alpha = engine.shake * 0.16f))
            }
        }

        PopupLayer(engine, tick)

        GameHud(
            engine = engine,
            tick = tick,
            onPause = { if (!isOver) paused = true },
            modifier = Modifier.fillMaxSize(),
        )

        OnboardingHint(engine = engine, tick = tick, modifier = Modifier.fillMaxSize())

        if (paused && !isOver) {
            PauseOverlay(
                score = engine.score,
                coins = engine.coins,
                onResume = { paused = false },
                onRestart = {
                    bankRun()
                    engine.reset()
                    overHandled = false
                    newRecord = false
                    paused = false
                    Telemetry.event("game_start", "difficulty" to difficulty.name, "best" to storage.bestScore)
                },
                onMenu = {
                    bankRun()
                    onExit()
                },
            )
        }

        if (isOver) {
            GameOverOverlay(
                score = engine.score,
                best = bestNow,
                newRecord = newRecord,
                coins = runCoins,
                wave = engine.wave,
                cause = engine.cause,
                onRetry = {
                    engine.reset()
                    isOver = false
                    overHandled = false
                    newRecord = false
                    paused = false
                    Telemetry.event("game_start", "difficulty" to difficulty.name, "best" to storage.bestScore)
                },
                onShop = onShop,
                onMenu = onExit,
            )
        }
    }
}

@Composable
private fun PopupLayer(engine: GameEngine, tick: Int) {
    @Suppress("UNUSED_EXPRESSION") tick
    val density = LocalDensity.current
    Box(Modifier.fillMaxSize()) {
        for (p in engine.popups) {
            val a = (p.life / 0.8f).coerceIn(0f, 1f)
            val xDp = with(density) { p.worldX.toDp() }
            val yDp = with(density) { p.worldY.toDp() }
            Text(
                p.text,
                color = (if (p.colorCode == Tint.PLAYER) BloomMagenta else BlightThorn).copy(alpha = a),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.offset(x = xDp, y = yDp),
            )
        }
    }
}

@Composable
private fun GameHud(engine: GameEngine, tick: Int, onPause: () -> Unit, modifier: Modifier = Modifier) {
    @Suppress("UNUSED_EXPRESSION") tick

    Column(modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text("${engine.score}", color = Cream, fontWeight = FontWeight.Black, fontSize = 28.sp, maxLines = 1, softWrap = false)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Wave ${engine.wave}", color = CreamDim, fontSize = 12.sp, maxLines = 1, softWrap = false)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(engine.livesMax) { i ->
                            Box(Modifier.size(9.dp).clip(CircleShape).background(if (i < engine.lives) Warn else SoilLine))
                        }
                    }
                }
            }
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(SoilMid).border(1.5.dp, Amber, CircleShape)
                    .then(Modifier.pointerInputPause(onPause)),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(width = 3.dp, height = 13.dp).background(Amber))
                    Box(Modifier.size(width = 3.dp, height = 13.dp).background(Amber))
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeedChip("SEEDS", "${engine.seeds}/${engine.maxSeeds}", Amber)
            SeedChip("BLOOMS", "${engine.territory}", BloomPink)
            SeedChip("BLIGHT", "${engine.blightCount}", BlightThorn)
        }
    }
}

private fun Modifier.pointerInputPause(onPause: () -> Unit): Modifier =
    this.then(
        Modifier.pointerInput(onPause) {
            awaitEachGesture {
                awaitFirstDown()
                onPause()
            }
        },
    )

@Composable
private fun OnboardingHint(engine: GameEngine, tick: Int, modifier: Modifier = Modifier) {
    @Suppress("UNUSED_EXPRESSION") tick
    if (engine.elapsed >= 6f) return
    val a = (1f - engine.elapsed / 6f).coerceIn(0f, 1f)
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = 190.dp)) {
            Text(
                "Tap soil to plant a seed", color = Cream.copy(alpha = a * 0.9f),
                fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false,
            )
            Text(
                "mature blooms spread on their own — don't let the blight outgrow you",
                color = Cream.copy(alpha = a * 0.7f), fontSize = 11.sp, maxLines = 1, softWrap = false,
            )
        }
    }
}

@Composable
private fun PauseOverlay(score: Int, coins: Int, onResume: () -> Unit, onRestart: () -> Unit, onMenu: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xCC0B1F14)), contentAlignment = Alignment.Center) {
        VerdancePanel(Modifier.fillMaxWidth(0.86f), accent = Amber) {
            ScreenTitle("Paused", accent = Amber)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SeedChip("Score", "$score", Amber)
                SeedChip("Coins", "$coins", BloomPink)
            }
            Spacer(Modifier.height(18.dp))
            LeafButton("Resume", onResume, accent = BloomMagenta)
            Spacer(Modifier.height(10.dp))
            LeafButton("Restart", onRestart, accent = Amber)
            Spacer(Modifier.height(10.dp))
            LeafButton("Menu", onMenu, accent = Warn)
        }
    }
}

@Composable
private fun GameOverOverlay(
    score: Int, best: Int, newRecord: Boolean, coins: Int, wave: Int, cause: Cause,
    onRetry: () -> Unit, onShop: () -> Unit, onMenu: () -> Unit,
) {
    val title = if (cause == Cause.OVERRUN) "Garden Overrun" else "Season Over"
    Box(Modifier.fillMaxSize().background(Color(0xE60B1F14)), contentAlignment = Alignment.Center) {
        VerdancePanel(Modifier.fillMaxWidth(0.88f), accent = Warn) {
            ScreenTitle(title, accent = Warn)
            Spacer(Modifier.height(14.dp))
            Text("$score", color = Cream, fontWeight = FontWeight.Black, fontSize = 44.sp, maxLines = 1, softWrap = false)
            if (newRecord) {
                Spacer(Modifier.height(4.dp))
                Text("NEW BEST", color = Amber, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, maxLines = 1, softWrap = false)
            } else {
                Spacer(Modifier.height(4.dp))
                Text("Best $best · reached wave $wave", color = CreamDim, fontSize = 12.sp, maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(14.dp))
            SeedChip("Coins earned", "+$coins", BloomPink)
            Spacer(Modifier.height(18.dp))
            LeafButton("Retry", onRetry, accent = BloomMagenta)
            Spacer(Modifier.height(10.dp))
            LeafButton("Shop", onShop, accent = Amber)
            Spacer(Modifier.height(10.dp))
            LeafButton("Menu", onMenu, accent = Warn)
        }
    }
}
