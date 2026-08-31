package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.background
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
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 30.dp)) {
                Spacer(Modifier.height(46.dp))
                ScreenTitle("Settings", accent = BloomMagenta)
                Spacer(Modifier.height(22.dp))

                ToggleRow("Sound FX", "Planting, blooming, capturing, overrun", sfx, LeafBright, onToggleSfx)
                Spacer(Modifier.height(14.dp))
                ToggleRow("Vibration", "Haptics on a capture and an overrun", vibration, Amber, onToggleVibration)
                Spacer(Modifier.height(14.dp))

                LeafCard(Modifier.fillMaxWidth().clickable { onCycleDifficulty() }, accent = BloomMagenta) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("Season", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Blight spawn rate, growth speed, and seed refill", color = CreamDim, fontSize = 10.sp)
                        }
                        Box(Modifier.clip(RoundedCornerShape(10.dp)).background(BloomMagenta.copy(alpha = 0.25f)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                            Text(difficulty.label, color = Cream, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
            BackBud(onBack, modifier = Modifier.padding(20.dp).align(Alignment.TopStart))
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, on: Boolean, accent: Color, onToggle: () -> Unit) {
    LeafCard(Modifier.fillMaxWidth().clickable { onToggle() }, accent = accent) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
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
}
