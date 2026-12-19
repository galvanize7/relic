package com.relicgrid.game.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.components.OrnateBottomNavBar
import com.relicgrid.game.ui.components.OrnateRelicBar
import com.relicgrid.game.ui.theme.CityThemes

/**
 * Relic Codex gallery showing equipped loadout + all 8 active M2 Relics with illustrated medallions.
 */
@Composable
fun RelicCodexScreen(
    equippedRelicIds: List<String>,
    onSelectTab: (BottomNavTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A2542), Color(0xFF10172B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "RELIC CODEX",
                color = Color(0xFFFFF2C2),
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.6.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "EQUIPPED LOADOUT",
                color = Color(0xFFD9CAAF),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OrnateRelicBar(equippedRelicIds = equippedRelicIds)

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(RelicCatalog.M2_DRAFT_POOL, key = { it.id }) { relic ->
                    val equipped = relic.id in equippedRelicIds
                    CodexRelicCard(relic = relic, isEquipped = equipped)
                }
            }
        }

        OrnateBottomNavBar(currentTab = BottomNavTab.RELICS, onSelectTab = onSelectTab)
    }
}

@Composable
private fun CodexRelicCard(
    relic: RelicSpec,
    isEquipped: Boolean
) {
    val originName = DestinationCatalog.byId(relic.originCityId).displayName
    val accent = when (relic.rarity) {
        RelicRarity.COMMON -> Color(0xFFD4A265)
        RelicRarity.RARE -> Color(0xFF6BB5FF)
        RelicRarity.EPIC -> Color(0xFFFFA04D)
        RelicRarity.LEGENDARY -> Color(0xFFFFE585)
    }
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(212.dp)
            .shadow(if (isEquipped) 10.dp else 4.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (isEquipped) listOf(Color(0xFF3E3524), Color(0xFF211C14))
                    else listOf(Color(0xFF243052), Color(0xFF161E36))
                )
            )
            .border(
                width = 1.5.dp,
                color = if (isEquipped) Color(0xFFFFE599) else accent.copy(alpha = 0.65f),
                shape = shape
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.22f))
                .border(0.8.dp, accent, RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isEquipped) "EQUIPPED" else relic.rarity.label,
                color = if (isEquipped) Color(0xFFFFF2C2) else accent,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.9.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .border(2.dp, accent, CircleShape)
        ) {
            Image(
                painter = painterResource(id = CityThemes.relicDrawableFor(relic.id)),
                contentDescription = relic.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.18f
                        scaleY = 1.18f
                    }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = relic.name,
            color = Color(0xFFFFF4CC),
            fontFamily = FontFamily.Serif,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = originName,
            color = Color(0xFFBDB3A0),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = relic.shortEffect,
            color = Color(0xFFEDE2CC),
            fontSize = 10.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
