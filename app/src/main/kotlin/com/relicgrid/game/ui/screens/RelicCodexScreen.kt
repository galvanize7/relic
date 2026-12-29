package com.relicgrid.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.components.CityAmbientParticles
import com.relicgrid.game.ui.components.OrnateBottomNavBar
import com.relicgrid.game.ui.components.OrnateRelicBar
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.rememberLoopingPhaseState
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.CityThemes
import java.util.Locale

/**
 * Relic Codex gallery showing equipped loadout + all Relics with illustrated medallions.
 */
@Composable
fun RelicCodexScreen(
    equippedRelicIds: List<String>,
    onSelectTab: (BottomNavTab) -> Unit,
    clearedCityIds: Set<String> = emptySet()
) {
    val sheenPhaseState = rememberLoopingPhaseState(2800, "codexShimmer")
    var inspectedRelic by remember { mutableStateOf<RelicSpec?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF233259), Color(0xFF131B33))
                    )
                )
        ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x3BFFE599), Color.Transparent),
                            center = Offset(540f, 180f),
                            radius = 700f
                        )
                    )
            )
            CityAmbientParticles(
                modifier = Modifier.fillMaxSize(),
                particleStyle = ParticleStyle.SPARKLES,
                theme = CityThemes.LONDON
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val s = LocalStrings.current
                Text(
                    text = s.relicCodexTitle,
                    color = Color(0xFFFFF6D6),
                    fontFamily = AtlasDisplayFont,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.6.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = s.equippedSlotsLabel,
                    color = Color(0xFFE5D8BC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OrnateRelicBar(
                    equippedRelicIds = equippedRelicIds,
                    onRelicClick = { id -> inspectedRelic = RelicCatalog.byId(id) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .widthIn(max = 900.dp)
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(RelicCatalog.ALL, key = { it.id }) { relic ->
                        val equipped = relic.id in equippedRelicIds
                        CodexRelicCard(
                            relic = relic,
                            isEquipped = equipped,
                            sheenPhaseState = sheenPhaseState,
                            onClick = { inspectedRelic = relic }
                        )
                    }
                }
            }
        }

            OrnateBottomNavBar(currentTab = BottomNavTab.RELICS, onSelectTab = onSelectTab)
        }

        val currentInspect = inspectedRelic
        if (currentInspect != null) {
            val s = LocalStrings.current
            val isEquipped = currentInspect.id in equippedRelicIds
            val isOriginCleared = currentInspect.originCityId in clearedCityIds
            val isLocked = !isEquipped && !isOriginCleared
            val originCityName = s.cityName(currentInspect.originCityId)
            val statusHint = when {
                isEquipped -> s.equippedBadge
                isLocked -> String.format(Locale.US, s.relicLockedHintTemplate, originCityName)
                else -> s.relicDraftAvailableHint
            }
            OrnateModalOverlay(onDismiss = { inspectedRelic = null }) {
                RelicInfoCard(
                    relic = currentInspect,
                    theme = CityThemes.themeFor(currentInspect.originCityId),
                    onClose = { inspectedRelic = null },
                    statusHint = statusHint,
                    isLockedStatus = isLocked,
                    isEquippedStatus = isEquipped
                )
            }
        }
    }
}

@Composable
private fun CodexRelicCard(
    relic: RelicSpec,
    isEquipped: Boolean,
    sheenPhaseState: State<Float>,
    onClick: () -> Unit
) {
    val s = LocalStrings.current
    val originName = s.cityName(relic.originCityId)
    val relicDisplayName = s.relicName(relic.id)
    val relicTrigger = s.relicTrigger(relic.id)
    val relicShort = s.relicShortEffect(relic.id)
    val accent = when (relic.rarity) {
        RelicRarity.COMMON -> Color(0xFFD4A265)
        RelicRarity.RARE -> Color(0xFF6BB5FF)
        RelicRarity.EPIC -> Color(0xFFFFA04D)
        RelicRarity.LEGENDARY -> Color(0xFFFFE585)
    }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(284.dp)
            .shadow(if (isEquipped) 12.dp else 5.dp, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .background(
                Brush.verticalGradient(
                    if (isEquipped) listOf(Color(0xFF473C27), Color(0xFF262016))
                    else listOf(Color(0xFF2A385E), Color(0xFF19223E))
                )
            )
            .border(
                width = 1.5.dp,
                color = if (isEquipped) Color(0xFFFFF0B8) else accent.copy(alpha = 0.72f),
                shape = shape
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.25f))
                    .border(0.8.dp, accent, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isEquipped) s.equippedBadge else s.rarityLabel(relic.rarity),
                    color = if (isEquipped) Color(0xFFFFF6D6) else accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .border(2.dp, accent, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = CityThemes.relicDrawableFor(relic.id)),
                    contentDescription = relicDisplayName,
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
                text = relicDisplayName,
                color = Color(0xFFFFF6D6),
                fontFamily = AtlasDisplayFont,
                fontSize = 12.5.sp,
                lineHeight = 15.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = originName,
                color = Color(0xFFD6CCB8),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (relicTrigger.isNotBlank()) {
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFE08A))
                        .border(0.8.dp, Color(0xBBFFE08A), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = relicTrigger,
                        color = Color(0xFFFFEFA8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = relicShort,
                color = Color(0xFFF3E8D2),
                fontSize = 12.sp,
                lineHeight = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isEquipped) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawSpecularSweep(phase = sheenPhaseState.value, alpha = 0.24f, halfWidth = 44f, overshoot = 0.4f)
            }
        }
    }
}
