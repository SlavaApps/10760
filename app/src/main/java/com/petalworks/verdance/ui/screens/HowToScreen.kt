package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.petalworks.verdance.ui.theme.SoilMid
import com.petalworks.verdance.ui.theme.Warn

@Composable
fun HowToScreen(onBack: () -> Unit) {
    VerdanceBackdrop {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 30.dp)) {
            ScreenTitle("How to play", accent = BloomMagenta)
            Spacer(Modifier.height(18.dp))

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

            Spacer(Modifier.height(18.dp))
            LeafButton("Back", onBack, accent = BloomMagenta)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Rule(accent: Color, glyph: String, title: String, body: String) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SoilMid)
            .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Column {
            Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(3.dp))
            Text(body, color = CreamDim, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
    Spacer(Modifier.height(10.dp))
}
