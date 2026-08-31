package com.petalworks.verdance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.data.RunEntry
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScoresScreen(
    bestScore: Int,
    totalRuns: Int,
    totalCoinsEver: Int,
    history: List<RunEntry>,
    onBack: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd MMM  HH:mm", Locale.getDefault()) }
    val best = remember(history) { history.maxOfOrNull { it.score } ?: 0 }

    VerdanceBackdrop {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 30.dp)) {
                Spacer(Modifier.height(46.dp))
                ScreenTitle("Scores", accent = BloomGold)
                Spacer(Modifier.height(16.dp))
                Text("$bestScore", color = BloomMagenta, fontWeight = FontWeight.Black, fontSize = 40.sp, maxLines = 1, softWrap = false)
                Text("Best score", color = CreamDim, fontSize = 10.sp, letterSpacing = 0.5.sp)

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeedChip("Runs", "$totalRuns", LeafBright)
                    SeedChip("Coins", "$totalCoinsEver", Amber)
                }

                Spacer(Modifier.height(20.dp))
                if (history.isEmpty()) {
                    Text("No runs yet.", color = CreamDim, fontSize = 13.sp)
                } else {
                    history.forEachIndexed { i, entry ->
                        ScoreRow(i + 1, entry, entry.score == best && entry.score > 0, formatter.format(Date(entry.timeMillis)))
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            BackBud(onBack, modifier = Modifier.padding(20.dp).align(Alignment.TopStart))
        }
    }
}

@Composable
private fun ScoreRow(rank: Int, entry: RunEntry, isBest: Boolean, label: String) {
    val accent = if (isBest) BloomMagenta else LeafBright
    LeafCard(Modifier.fillMaxWidth(), accent = accent) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("$rank".padStart(2, '0'), color = CreamDim, fontSize = 12.sp)
            Column(Modifier.weight(1f)) {
                Text("${entry.score}", color = Cream, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, softWrap = false)
                Text(label, color = CreamDim, fontSize = 9.sp)
            }
            Box(Modifier.clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text("+${entry.coins}", color = accent, fontSize = 10.sp)
            }
        }
    }
}
