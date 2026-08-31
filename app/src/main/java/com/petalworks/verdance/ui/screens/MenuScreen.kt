package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.data.Difficulty
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BlightThorn
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.BloomPink
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.SoilDark
import com.petalworks.verdance.ui.theme.SoilMid

/**
 * The garden almanac: a corkboard of pinned photo-cards scattered at hand-set positions and small
 * rotations, each tied back to a big central seed-packet PLAY card with a sagging string. No other
 * menu in this portfolio scatters its destinations at irregular positions with individual tilt —
 * prior layouts (vertical stack, radial cluster [equal-radius ring], zigzag path, book-spine, grid,
 * hanging cords, scattered clouds, hero+viewport, horizontal carousel, diagonal cascade, concentric
 * orbit rings, branching route map, rocking beam, growing-radius spiral) either sit on one curve,
 * one axis, or one regular grid — this one is a hand-pinned collage with no shared geometry at all.
 */
@Composable
fun MenuScreen(
    bestScore: Int,
    coins: Int,
    difficulty: Difficulty,
    onPlay: () -> Unit,
    onShop: () -> Unit,
    onScores: () -> Unit,
    onHowTo: () -> Unit,
    onSettings: () -> Unit,
) {
    VerdanceBackdrop {
        Column(Modifier.fillMaxSize().padding(vertical = 24.dp, horizontal = 18.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Verdance", color = Cream, fontWeight = FontWeight.Black, fontSize = 32.sp, letterSpacing = 1.sp, maxLines = 1, softWrap = false)
                Text("plant, don't chase", color = CreamDim, fontSize = 12.sp, maxLines = 1, softWrap = false)
            }

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val w = maxWidth
                val h = maxHeight

                val playFrac = 0.5f to 0.5f
                val pins = listOf(
                    PinSpec(0.20f to 0.24f, -9f, "Shop", "S", Amber, onShop),
                    PinSpec(0.80f to 0.22f, 7f, "Scores", "#", BloomGold, onScores),
                    PinSpec(0.16f to 0.66f, 6f, "How To", "?", LeafBright, onHowTo),
                    PinSpec(0.82f to 0.68f, -6f, "Settings", "=", BlightThorn, onSettings),
                )

                Canvas(Modifier.fillMaxSize()) {
                    val playPt = Offset(size.width * playFrac.first, size.height * playFrac.second)
                    for (pin in pins) {
                        val start = Offset(size.width * pin.frac.first, size.height * pin.frac.second)
                        val mid = Offset((start.x + playPt.x) / 2f, (start.y + playPt.y) / 2f + size.height * 0.03f)
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            quadraticTo(mid.x, mid.y, playPt.x, playPt.y)
                        }
                        drawPath(path, BloomPink.copy(alpha = 0.55f), style = Stroke(width = size.width * 0.0035f))
                    }
                }

                for (pin in pins) PinCard(pin, w, h)

                val playX = w * playFrac.first
                val playY = h * playFrac.second
                Box(
                    Modifier
                        .offset(x = playX - 58.dp, y = playY - 58.dp)
                        .size(116.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Cream)
                        .border(3.dp, BloomMagenta, RoundedCornerShape(10.dp))
                        .clickable { onPlay() },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        VerdanceGlyph(Modifier.size(52.dp), pulse = 1f)
                        Text("PLAY", color = SoilDark, fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SeedChip("Best", "$bestScore", Amber)
                SeedChip("Coins", "$coins", BloomGold)
                SeedChip("Season", difficulty.label, LeafBright)
            }
        }
    }
}

private class PinSpec(
    val frac: Pair<Float, Float>,
    val rotation: Float,
    val label: String,
    val glyph: String,
    val accent: androidx.compose.ui.graphics.Color,
    val onClick: () -> Unit,
)

@Composable
private fun PinCard(pin: PinSpec, w: Dp, h: Dp) {
    val cx = w * pin.frac.first
    val cy = h * pin.frac.second
    Box(
        Modifier
            .offset(x = cx - 44.dp, y = cy - 36.dp)
            .rotate(pin.rotation)
            .size(width = 88.dp, height = 72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SoilMid)
            .border(1.5.dp, pin.accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .clickable { pin.onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(pin.glyph, color = pin.accent, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text(pin.label, color = CreamDim, fontSize = 11.sp, maxLines = 1, softWrap = false)
        }
    }
    Box(
        Modifier
            .offset(x = cx - 4.dp, y = cy - 40.dp)
            .size(8.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(BloomPink),
    )
}
