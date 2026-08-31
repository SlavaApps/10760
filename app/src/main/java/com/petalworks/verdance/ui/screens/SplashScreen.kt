package com.petalworks.verdance.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var pulse by remember { mutableFloatStateOf(0f) }
    val fade by animateFloatAsState(targetValue = if (started) 1f else 0f, animationSpec = tween(600), label = "fade")

    LaunchedEffect(Unit) {
        started = true
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) pulse += (now - last) / 1_000_000_000f
                last = now
            }
        }
    }
    LaunchedEffect(Unit) {
        delay(1700)
        onContinue()
    }

    VerdanceBackdrop {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            VerdanceGlyph(Modifier.size(180.dp), pulse = (kotlin.math.sin(pulse * 2.2f) + 1f) / 2f)
            Spacer(Modifier.height(14.dp))
            Text(
                "Verdance", color = Cream.copy(alpha = fade),
                fontWeight = FontWeight.Black, fontSize = 32.sp, letterSpacing = 1.sp, maxLines = 1, softWrap = false,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "plant, don't chase", color = CreamDim.copy(alpha = fade),
                fontSize = 12.sp, maxLines = 1, softWrap = false,
            )
        }
    }
}
