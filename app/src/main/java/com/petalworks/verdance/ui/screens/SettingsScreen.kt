package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import com.petalworks.verdance.data.Difficulty
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.SoilMid

@Composable
fun SettingsScreen(
    sfx: Boolean,
    vibration: Boolean,
    difficulty: Difficulty,
    onToggleSfx: () -> Unit,
    onToggleVibration: () -> Unit,
    onCycleDifficulty: () -> Unit,
    onBack: () -> Unit,
) {
    VerdanceBackdrop {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 30.dp)) {
            ScreenTitle("Settings", accent = BloomMagenta)
            Spacer(Modifier.height(20.dp))

            ToggleRow("Sound FX", "Planting, blooming, capturing, overrun", sfx, LeafBright, onToggleSfx)
            Spacer(Modifier.height(10.dp))
            ToggleRow("Vibration", "Haptics on a capture and an overrun", vibration, Amber, onToggleVibration)
            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoilMid)
                    .border(1.5.dp, BloomMagenta.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clickable { onCycleDifficulty() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Season", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Blight spawn rate, growth speed, and seed refill", color = CreamDim, fontSize = 10.sp)
                }
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(BloomMagenta.copy(alpha = 0.25f)).border(1.dp, BloomMagenta, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Text(difficulty.label, color = Cream, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(22.dp))
            LeafButton("Back", onBack, accent = LeafBright)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, on: Boolean, accent: Color, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SoilMid)
            .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = CreamDim, fontSize = 10.sp)
        }
        Box(
            Modifier.width(46.dp).height(24.dp).clip(RoundedCornerShape(12.dp))
                .background(if (on) accent.copy(alpha = 0.4f) else CreamDim.copy(alpha = 0.15f)),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.padding(3.dp).size(16.dp).clip(RoundedCornerShape(8.dp)).background(if (on) accent else CreamDim))
        }
    }
}
