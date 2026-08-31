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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petalworks.verdance.data.UpgradeId
import com.petalworks.verdance.ui.theme.Amber
import com.petalworks.verdance.ui.theme.BloomGold
import com.petalworks.verdance.ui.theme.BloomMagenta
import com.petalworks.verdance.ui.theme.Cream
import com.petalworks.verdance.ui.theme.CreamDim
import com.petalworks.verdance.ui.theme.LeafBright
import com.petalworks.verdance.ui.theme.SoilMid

@Composable
fun ShopScreen(
    coins: Int,
    tiers: Map<UpgradeId, Int>,
    onBuy: (UpgradeId) -> Unit,
    onBack: () -> Unit,
) {
    VerdanceBackdrop {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 30.dp)) {
            ScreenTitle("Shop", accent = BloomMagenta)
            Spacer(Modifier.height(12.dp))
            SeedChip("Coins", "$coins", BloomGold)
            Spacer(Modifier.height(18.dp))

            UpgradeId.entries.forEach { id ->
                val tier = tiers[id] ?: 0
                val price = id.priceFor(tier)
                val maxed = tier >= id.maxTier
                val affordable = !maxed && coins >= price
                UpgradeRow(id, tier, price, maxed, affordable) { onBuy(id) }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(8.dp))
            LeafButton("Back", onBack, accent = LeafBright)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun UpgradeRow(id: UpgradeId, tier: Int, price: Int, maxed: Boolean, affordable: Boolean, onBuy: () -> Unit) {
    val accent = if (maxed) LeafBright else Amber
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SoilMid)
            .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(id.glyph, color = Cream, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(id.title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
            Text(id.blurb, color = CreamDim, fontSize = 11.sp, maxLines = 2)
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(id.maxTier) { i ->
                    Box(Modifier.width(18.dp).height(5.dp).clip(RoundedCornerShape(2.dp)).background(if (i < tier) accent else CreamDim.copy(alpha = 0.2f)))
                }
            }
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (maxed) LeafBright.copy(alpha = 0.25f) else if (affordable) Amber.copy(alpha = 0.35f) else CreamDim.copy(alpha = 0.08f))
                .clickable(enabled = affordable) { onBuy() }
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Text(
                if (maxed) "MAX" else "$price",
                color = if (maxed) LeafBright else if (affordable) Cream else CreamDim,
                fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false,
            )
        }
    }
}
