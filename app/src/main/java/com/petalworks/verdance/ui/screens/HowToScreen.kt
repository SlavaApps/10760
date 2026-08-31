package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BlightThorn
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.Warn

// Airy secondary-screen chrome: notched LeafCard rows, a top-left circular BackBud instead of a
// bottom full-width button — a deliberately different back-navigation pattern from the Menu's own
// PLAY card and the Pause/Game Over overlays' bottom LeafButton stack. See feedback_vary_ui_chrome.

@Composable
fun HowToScreen(onBack: () -> Unit) {
    VerdanceBackdrop {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 30.dp)) {
                Spacer(Modifier.height(46.dp))
                ScreenTitle("How to play", accent = BloomMagenta)
                Spacer(Modifier.height(22.dp))

                Rule(BloomMagenta, "1", "Tap empty soil to plant a seed",
                    "You never touch a plant again after planting it. Seeds are limited and refill slowly — where and when you plant is the entire decision.")
                Rule(LeafBright, "2", "A plant grows on its own, unattended",
                    "Sprout, then bloom, then mature — each stage takes a few seconds with no input from you at all.")
                Rule(Amber, "3", "A mature bloom spreads into a random neighbor",
                    "It claims empty soil for free, and can even convert a young blight plant next to it — but two mature neighbors of different colors are a permanent standoff.")
                Rule(BlightThorn, "4", "The blight spawns and spreads by the exact same rules",
                    "It plants itself on empty soil on its own timer and grows exactly like you do — left alone, it will out-grow you.")
                Rule(Warn, "5", "If the blight overruns the field, you lose a life and the season resets",
                    "Score keeps climbing across seasons. Run out of lives and the run ends.")

                Spacer(Modifier.height(16.dp))
            }
            BackBud(onBack, modifier = Modifier.padding(20.dp).align(Alignment.TopStart))
        }
    }
}

@Composable
private fun Rule(accent: Color, glyph: String, title: String, body: String) {
    LeafCard(Modifier.fillMaxWidth(), accent = accent) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(glyph, color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Column {
                Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(body, color = CreamDim, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
}
