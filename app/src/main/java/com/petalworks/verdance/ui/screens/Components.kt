package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.BlightThorn
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.SoilDark
import com.petalworks.verdance.ui.theme.SoilLine
import com.petalworks.verdance.ui.theme.SoilMid
import kotlin.random.Random

/** A deep terrarium-at-night field: soil-dark background, a soft warm glow low in the frame (as
 * if moonlight caught the soil), and a scatter of tiny drifting fireflies — no scanlines
 * (Magnetar), no film grain (Offbeat), no aurora bands (Aphelion), no rail-copper flat panel
 * (Switchback), no dark amber/teal geode veins (Amber Vein) immediately before it. */
@Composable
fun VerdanceBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(SoilDark)
            drawRect(
                brush = ShaderBrush(
                    RadialGradientShader(
                        center = Offset(size.width * 0.5f, size.height * 0.94f),
                        radius = size.maxDimension * 0.7f,
                        colors = listOf(LeafBright.copy(alpha = 0.14f), Color.Transparent),
                        tileMode = TileMode.Clamp,
                    ) as Shader,
                ),
            )
            val rng = Random(11)
            repeat(26) {
                val x = rng.nextFloat() * size.width
                val y = rng.nextFloat() * size.height
                val r = size.width * (0.0025f + rng.nextFloat() * 0.003f)
                drawCircle(BloomGold.copy(alpha = 0.35f + rng.nextFloat() * 0.35f), radius = r, center = Offset(x, y))
            }
        }
        content()
    }
}

@Composable
fun ScreenTitle(text: String, accent: Color = BloomMagenta, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = text,
            color = Cream,
            fontWeight = FontWeight.Black,
            fontSize = 27.sp,
            letterSpacing = 1.sp,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.width(52.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(accent))
    }
}

@Composable
fun VerdancePanel(
    modifier: Modifier = Modifier,
    accent: Color = LeafBright,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(SoilMid)
            .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
fun LeafButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = BloomMagenta,
    enabled: Boolean = true,
    subtitle: String? = null,
) {
    val fill = if (enabled) accent else SoilLine
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(fill)
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 16.dp, horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            color = Cream,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = Cream.copy(alpha = 0.8f),
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun SeedChip(label: String, value: String, accent: Color = Amber, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SoilMid)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 15.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(label, color = CreamDim, fontSize = 11.sp, letterSpacing = 0.5.sp, maxLines = 1, softWrap = false)
        Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, softWrap = false)
    }
}

/** The logo mark — a single bloom with a blight thorn curling toward it, the same two colors the
 * whole game is a contest between. */
@Composable
fun VerdanceGlyph(modifier: Modifier = Modifier, pulse: Float = 0f) {
    Canvas(modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val petalR = size.minDimension * (0.16f + pulse * 0.02f)
        val glow = 0.5f + pulse * 0.5f

        drawCircle(BloomMagenta.copy(alpha = 0.22f * glow), radius = size.minDimension * 0.36f, center = Offset(cx, cy))
        for (i in 0 until 5) {
            val a = (i / 5f) * (Math.PI.toFloat() * 2f)
            val px = cx + kotlin.math.cos(a) * petalR * 0.9f
            val py = cy + kotlin.math.sin(a) * petalR * 0.9f
            drawCircle(if (i % 2 == 0) BloomMagenta else BloomGold, radius = petalR * 0.62f, center = Offset(px, py))
        }
        drawCircle(Amber, radius = size.minDimension * 0.11f, center = Offset(cx, cy))

        val thornStart = Offset(size.width * 0.86f, size.height * 0.9f)
        val thornEnd = Offset(cx + petalR * 0.7f, cy + petalR * 0.7f)
        drawLine(BlightThorn, thornStart, thornEnd, strokeWidth = size.minDimension * 0.045f)
        drawCircle(BlightThorn, radius = size.minDimension * 0.07f, center = thornStart)
    }
}

// ---------------- secondary-screen chrome (How To / Shop / Scores / Settings) ----------------
//
// A deliberately DIFFERENT treatment from VerdancePanel/LeafButton (which stay reserved for the
// transient Pause/Game Over overlays and the Menu's own PLAY card): a leaf shape has a torn look
// at its stem end, not a uniform rounded rectangle, so every persistent secondary-screen card here
// clips its top-right corner into a diagonal notch instead of rounding it, uses noticeably airier
// padding than the compact overlay panels, and the back action is a small top-left circular "bud"
// icon chip rather than the bottom full-width labeled button every overlay uses. See
// feedback_vary_ui_chrome.md — these screens must not read as the same shared card/back-button
// pattern reused from a different game or from this game's own overlays.

private fun leafNotchShape(notchFraction: Float = 0.16f) = GenericShape { size, _ ->
    val n = size.minDimension * notchFraction
    moveTo(0f, 0f)
    lineTo(size.width - n, 0f)
    lineTo(size.width, n)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun LeafCard(
    modifier: Modifier = Modifier,
    accent: Color = LeafBright,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = remember { leafNotchShape() }
    Column(
        modifier
            .clip(shape)
            .background(SoilDark)
            .border(1.5.dp, accent.copy(alpha = 0.55f), shape)
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun BackBud(onClick: () -> Unit, modifier: Modifier = Modifier, accent: Color = LeafBright) {
    Box(
        modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SoilMid)
            .border(2.dp, accent, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            // a small leaf-stem arrow pointing left/back
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.68f, size.height * 0.12f)
                lineTo(size.width * 0.22f, size.height * 0.5f)
                lineTo(size.width * 0.68f, size.height * 0.88f)
            }
            drawPath(path, accent, style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.width * 0.16f))
        }
    }
}
