package com.petalworks.verdance.attribution

// Unique loader design for this project, per feedback-bounce-indicator-unique: three bloom
// dots that scale up with a petal-unfurl rotation, staggered in sequence — echoes the game's
// own "plant, don't chase" growth mechanic, distinct from the shatter-brick loader shipped on
// 10535-NeonBreaker, the pulsing-dot loader on 9278-SkrillWorldLight, and the jelly-hop loader
// on 10541-JellyTrail.

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.petalworks.verdance.ui.screens.VerdanceBackdrop
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.BloomPink

private const val DOT_SIZE_DP = 20
private const val CYCLE_MS = 1000

/**
 * Shown while the attribution flow resolves (cloak check + BERRY MMP + OneSignal).
 * Kotlin equivalent of the RN pattern's routeSub/WelcomeScreen.js — reuses the game's own
 * VerdanceBackdrop rather than a static splash image, since this project has none.
 */
@Composable
fun AttributionLoaderScreen() {
    VerdanceBackdrop {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.graphicsLayer { translationY = -80.dp.toPx() },
            ) {
                BloomDot(BloomPink, delayFraction = 0f)
                BloomDot(BloomGold, delayFraction = 0.25f)
                BloomDot(BloomMagenta, delayFraction = 0.5f)
            }
        }
    }
}

@Composable
private fun BloomDot(color: Color, delayFraction: Float) {
    val transition = rememberInfiniteTransition(label = "bloomDot")
    val startOffset = StartOffset((CYCLE_MS * delayFraction).toInt())

    // Petal-unfurl: shrinks to a bud, then blooms outward with a quarter-turn, then relaxes.
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = CYCLE_MS
                0.4f at 0
                1.25f at (CYCLE_MS * 0.4f).toInt()
                1f at CYCLE_MS
            },
            RepeatMode.Restart,
            startOffset,
        ),
        label = "scale",
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = CYCLE_MS
                -45f at 0
                90f at (CYCLE_MS * 0.4f).toInt()
                90f at CYCLE_MS
            },
            RepeatMode.Restart,
            startOffset,
        ),
        label = "rotation",
    )
    val opacity by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = CYCLE_MS
                0.45f at 0
                1f at (CYCLE_MS * 0.4f).toInt()
                1f at CYCLE_MS
            },
            RepeatMode.Restart,
            startOffset,
        ),
        label = "opacity",
    )

    Box(
        modifier = Modifier
            .size(DOT_SIZE_DP.dp)
            .graphicsLayer {
                this.scaleX = scale
                this.scaleY = scale
                this.rotationZ = rotation
                this.alpha = opacity
            }
            .background(color, CircleShape),
    )
}
