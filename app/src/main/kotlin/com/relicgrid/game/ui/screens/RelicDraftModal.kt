package com.relicgrid.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.LondonAmbientParticles
import com.relicgrid.game.ui.theme.CityThemes

/**
 * Full-screen ornate Relic Draft modal matching docs/mockups/08_relic_draft_paris.jpg.
 * Displays CITY CLEARED postage stamp (never stage numbers), NEXT city banner, 3 ornate cards,
 * optional 4-slot swap bar when full, and embossed REROLL / SKIP controls.
 */
@Composable
fun RelicDraftModal(
    offer: RelicDraftOffer,
    equippedRelicIds: List<String>,
    pendingReplaceRelicId: String?,
    onPickRelic: (String) -> Unit,
    onConfirmReplaceSlot: (Int) -> Unit,
    onCancelReplace: () -> Unit,
    onReroll: () -> Unit,
    onSkip: () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }

    val nextCity = offer.nextCity
    val backdropId = if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_M2_IDS) {
        nextCity.id
    } else {
        offer.clearedCity.id
    }
    val nextTheme = CityThemes.themeFor(backdropId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1528))
            .graphicsLayer { alpha = entrance.value }
    ) {
        Image(
            painter = painterResource(id = CityThemes.backdropDrawableFor(backdropId)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xBB10172B),
                        0.45f to Color(0x8A131C33),
                        1f to Color(0xDD0D1324)
                    )
                )
        )

        LondonAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            particleStyle = ParticleStyle.SPARKLES,
            theme = nextTheme
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Tilted vintage postage stamp: CITY CLEARED
            Box(
                modifier = Modifier
                    .rotate(-5f)
                    .shadow(10.dp, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xE6202C4A))
                    .border(2.dp, Color(0xFFFFEAB0), RoundedCornerShape(8.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "CITY CLEARED",
                    color = Color(0xFFFFF4CC),
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.8.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            val headline = if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_M2_IDS) {
                "NEXT: ${nextCity.displayName}"
            } else {
                "EUROPE COMPLETE"
            }

            Text(
                text = headline,
                color = Color(0xFFFFF2C2),
                fontFamily = FontFamily.Serif,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC1E2845))
                    .border(1.2.dp, Color(0xFFE5B962), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "CHOOSE 1 RELIC",
                    color = Color(0xFFFFF4DF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                offer.options.forEach { relic ->
                    val isSynergy = nextCity != null && nextCity.boardModifier in relic.synergyModifiers
                    val isSelectedForSwap = pendingReplaceRelicId == relic.id
                    RelicDraftCard(
                        relic = relic,
                        isSynergy = isSynergy,
                        isSelected = isSelectedForSwap,
                        onClick = { onPickRelic(relic.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (pendingReplaceRelicId != null) {
                Spacer(modifier = Modifier.height(16.dp))
                val incoming = RelicCatalog.byId(pendingReplaceRelicId)
                ReplaceRelicBar(
                    incomingName = incoming?.name ?: "RELIC",
                    equippedRelicIds = equippedRelicIds,
                    onPickSlot = onConfirmReplaceSlot,
                    onCancel = onCancelReplace
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DraftActionButton(
                    text = if (offer.rerollsRemaining > 0) "REROLL (${offer.rerollsRemaining})" else "REROLL",
                    enabled = offer.rerollsRemaining > 0,
                    primary = false,
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = onReroll,
                    modifier = Modifier.weight(1f)
                )
                DraftActionButton(
                    text = "SKIP",
                    enabled = true,
                    primary = true,
                    leadingIcon = null,
                    onClick = onSkip,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RelicDraftCard(
    relic: RelicSpec,
    isSynergy: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (borderTop, borderBottom, bodyTop, bodyBottom, pillColor) = when (relic.rarity) {
        RelicRarity.COMMON -> listOf(
            Color(0xFFE0B475),
            Color(0xFF7A532B),
            Color(0xFF4F3824),
            Color(0xFF2E2014),
            Color(0xFFB38650)
        )
        RelicRarity.RARE -> listOf(
            Color(0xFF9AD2FF),
            Color(0xFF336EB8),
            Color(0xFF1F3C66),
            Color(0xFF132440),
            Color(0xFF4692E8)
        )
        RelicRarity.EPIC -> listOf(
            Color(0xFFFFD87A),
            Color(0xFFB8452A),
            Color(0xFF5C2124),
            Color(0xFF331115),
            Color(0xFFE6833A)
        )
        RelicRarity.LEGENDARY -> listOf(
            Color(0xFFFFF5B8),
            Color(0xFFC98B22),
            Color(0xFF4F3B17),
            Color(0xFF2B200B),
            Color(0xFFF2C14E)
        )
    }

    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .height(280.dp)
            .shadow(if (isSelected) 16.dp else 10.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(borderTop, borderBottom)))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) Color.White else borderTop.copy(alpha = 0.8f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(2.5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(bodyTop, bodyBottom)))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(pillColor.copy(alpha = 0.90f))
                .border(0.8.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = relic.rarity.label,
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = relic.name,
            color = Color(0xFFFFF4CC),
            fontFamily = FontFamily.Serif,
            fontSize = 10.5.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(84.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .border(2.dp, borderTop, CircleShape)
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

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = relic.shortEffect,
            color = Color(0xFFF6EBD5),
            fontSize = 10.5.sp,
            lineHeight = 13.5.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        if (isSynergy) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF6B3FD9), Color(0xFF2FA8E0)))
                    )
                    .border(1.dp, Color(0xFFC2EEFF), RoundedCornerShape(50))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = "SYNERGY",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun ReplaceRelicBar(
    incomingName: String,
    equippedRelicIds: List<String>,
    onPickSlot: (Int) -> Unit,
    onCancel: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xE8212C4A))
            .border(1.5.dp, Color(0xFFFFE59E), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TAP A SOCKET TO SWAP FOR $incomingName",
            color = Color(0xFFFFF2C2),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            equippedRelicIds.forEachIndexed { index, relicId ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFFFD87A), CircleShape)
                        .clickable { onPickSlot(index) }
                ) {
                    Image(
                        painter = painterResource(id = CityThemes.relicDrawableFor(relicId)),
                        contentDescription = "Replace Relic",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.18f
                                scaleY = 1.18f
                            }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "CANCEL",
            color = Color(0xFFD9CDB8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onCancel)
                .padding(horizontal = 14.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DraftActionButton(
    text: String,
    enabled: Boolean,
    primary: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    val alpha = if (enabled) 1f else 0.42f
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(
                if (primary) {
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFDC80).copy(alpha = alpha), Color(0xFFD9952B).copy(alpha = alpha))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF334269).copy(alpha = alpha), Color(0xFF1D2742).copy(alpha = alpha))
                    )
                }
            )
            .border(
                width = 1.5.dp,
                color = if (primary) Color(0xFFFFF2C2).copy(alpha = alpha) else Color(0xFFC99D53).copy(alpha = alpha),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (primary) Color(0xFF1E1406) else Color(0xFFFFF2C2),
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                color = if (primary) Color(0xFF1E1406).copy(alpha = alpha) else Color(0xFFFFF2C2).copy(alpha = alpha),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp
            )
        }
    }
}
