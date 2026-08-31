package com.petalworks.verdance.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.petalworks.verdance.game.GameEngine
import com.petalworks.verdance.game.Owner
import com.petalworks.verdance.game.Particle
import com.petalworks.verdance.game.Popup
import com.petalworks.verdance.game.Stage
import com.petalworks.verdance.game.Tint
import com.petalworks.verdance.ui.theme.BlightInk
import com.petalworks.verdance.ui.theme.BlightPurple
import com.petalworks.verdance.ui.theme.BlightThorn
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.BloomPink
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.SoilLine
import com.petalworks.verdance.ui.theme.SoilMid
import kotlin.math.cos
import kotlin.math.sin

/** Draws the whole soil grid: an empty plot is a bare dark tile with a thin border; an owned plot
 * fills with a growing bloom (player) or a spreading thorn-knot (blight), color and size scaling
 * with [Stage] so growth is legible at a glance without reading any number. */
fun DrawScope.drawGrid(engine: GameEngine) {
    for (row in 0 until engine.rows) for (col in 0 until engine.cols) {
        val left = col * engine.cellSize
        val top = engine.fieldTop + row * engine.cellSize
        val cx = engine.cellCenterX(col)
        val cy = engine.cellCenterY(row)
        val pad = engine.cellSize * 0.05f

        drawRect(
            SoilMid,
            topLeft = Offset(left + pad, top + pad),
            size = androidx.compose.ui.geometry.Size(engine.cellSize - pad * 2, engine.cellSize - pad * 2),
        )
        drawRect(
            SoilLine,
            topLeft = Offset(left + pad, top + pad),
            size = androidx.compose.ui.geometry.Size(engine.cellSize - pad * 2, engine.cellSize - pad * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = engine.unit * 1.4f),
        )

        val owner = engine.ownerAt(row, col)
        if (owner == Owner.NONE) continue
        val stage = engine.stageAt(row, col)
        val growth = when (stage) { Stage.SPROUT -> 0.34f; Stage.BLOOM -> 0.62f; Stage.MATURE -> 0.92f }
        val r = engine.cellSize * 0.5f * growth

        if (owner == Owner.PLAYER) {
            drawCircle(BloomMagenta.copy(alpha = 0.18f), radius = r * 1.35f, center = Offset(cx, cy))
            if (stage == Stage.MATURE) {
                for (i in 0 until 5) {
                    val a = (i / 5f) * (Math.PI.toFloat() * 2f)
                    val px = cx + cos(a) * r * 0.62f
                    val py = cy + sin(a) * r * 0.62f
                    drawCircle(if (i % 2 == 0) BloomMagenta else BloomPink, radius = r * 0.42f, center = Offset(px, py))
                }
                drawCircle(BloomGold, radius = r * 0.3f, center = Offset(cx, cy))
            } else {
                drawCircle(if (stage == Stage.BLOOM) BloomPink else LeafBright, radius = r, center = Offset(cx, cy))
            }
        } else {
            drawCircle(BlightThorn.copy(alpha = 0.16f), radius = r * 1.3f, center = Offset(cx, cy))
            val knotColor = if (stage == Stage.MATURE) BlightThorn else BlightPurple
            repeat(if (stage == Stage.MATURE) 6 else 3) { i ->
                val a = (i / (if (stage == Stage.MATURE) 6f else 3f)) * (Math.PI.toFloat() * 2f) + 0.4f
                val len = r * (0.5f + 0.5f * (i % 2))
                val ex = cx + cos(a) * len
                val ey = cy + sin(a) * len
                drawLine(knotColor, Offset(cx, cy), Offset(ex, ey), strokeWidth = engine.unit * 2.6f)
            }
            drawCircle(BlightInk, radius = r * 0.32f, center = Offset(cx, cy))
        }
    }
}

fun DrawScope.drawParticles(particles: List<Particle>) {
    for (p in particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        val color = if (p.colorCode == Tint.PLAYER) BloomPink else BlightThorn
        drawCircle(color.copy(alpha = alpha), radius = p.size, center = Offset(p.x, p.y))
    }
}

fun DrawScope.drawPopups(popups: List<Popup>, drawText: (Popup) -> Unit) {
    for (p in popups) drawText(p)
}
