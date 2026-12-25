package com.relicgrid.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.relicgrid.game.ui.icons.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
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
import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.AtmosphericLightRays
import com.relicgrid.game.ui.components.CityAmbientParticles
import com.relicgrid.game.ui.components.SharedBackdropFilters
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.rememberLoopingPhaseState
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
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
    val backdropId = if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_IDS) {
        nextCity.id
    } else {
        offer.clearedCity.id
    }
    val nextTheme = CityThemes.themeFor(backdropId)

    val sheenPhaseState = rememberLoopingPhaseState(2600, "draftShimmer")
    var inspectedRelic by remember { mutableStateOf<RelicSpec?>(null) }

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
            colorFilter = SharedBackdropFilters.RelicDraftBackdrop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x9210172B),
                        0.45f to Color(0x64131C33),
                        1f to Color(0xC40D1324)
                    )
                )
        )

        CityAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            particleStyle = ParticleStyle.SPARKLES,
            theme = nextTheme
        )
        AtmosphericLightRays(modifier = Modifier.fillMaxSize(), theme = nextTheme, intensity = 1.3f)

        val s = LocalStrings.current
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Tilted vintage postage stamp: CITY CLEARED with radiant gold halo
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(width = 210.dp, height = 60.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x66FFE89E), Color.Transparent),
                                center = center,
                                radius = size.maxDimension * 0.55f
                            ),
                            blendMode = BlendMode.Plus
                        )
                    }
                    Box(
                        modifier = Modifier
                            .rotate(-5f)
                            .shadow(12.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xEB223052))
                            .border(2.dp, Color(0xFFFFF2C4), RoundedCornerShape(8.dp))
                            .padding(horizontal = 20.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = s.cityClearedStamp,
                            color = Color(0xFFFFF7D9),
                            fontFamily = AtlasDisplayFont,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.6.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val headline = if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_IDS) {
                    "${s.nextBadge}: ${s.cityName(nextCity.id)}"
                } else {
                    s.cityClearedStamp
                }

                Text(
                    text = headline,
                    color = Color(0xFFFFF6D6),
                    fontFamily = AtlasDisplayFont,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xE01E2845))
                        .border(1.3.dp, Color(0xFFFFE18A), RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = s.relicDraftTitle,
                        color = Color(0xFFFFF8E6),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prominent, brightly framed Relic explanation & synergy guide panel
                val hasSynergyOffer = nextCity != null && offer.options.any { nextCity.boardModifier in it.synergyModifiers }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xEB24345E), Color(0xEB15203E))
                            )
                        )
                        .border(1.8.dp, Color(0xFFFFDF8A), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFFFDF7A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = s.relicGuideTitle,
                                    color = Color(0xFFFFEEAA),
                                    fontFamily = AtlasDisplayFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFFFDF8A))
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${equippedRelicIds.size}/4",
                                    color = Color(0xFF1E1406),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.relicGuideBody,
                            color = Color(0xFFFFFBF0),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        if (hasSynergyOffer && nextCity != null) {
                            Spacer(modifier = Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x402FA8E0))
                                    .border(1.dp, Color(0xAA8FE5FF), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "★ ${s.synergyBadge}: ${s.cityName(nextCity.id)} · ${s.twistTitle(nextCity)}",
                                    color = Color(0xFFA8ECFF),
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    offer.options.forEachIndexed { idx, relic ->
                        val isSynergy = nextCity != null && nextCity.boardModifier in relic.synergyModifiers
                        val isSelectedForSwap = pendingReplaceRelicId == relic.id
                        RelicDraftCard(
                            relic = relic,
                            isSynergy = isSynergy,
                            isSelected = isSelectedForSwap,
                            sheenPhaseState = sheenPhaseState,
                            phaseOffset = idx * 0.16f,
                            onClick = { onPickRelic(relic.id) },
                            onInspect = { inspectedRelic = relic },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (pendingReplaceRelicId != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val incoming = RelicCatalog.byId(pendingReplaceRelicId)
                    ReplaceRelicBar(
                        incomingName = incoming?.let { s.relicName(it.id) } ?: s.navRelics,
                        equippedRelicIds = equippedRelicIds,
                        onPickSlot = onConfirmReplaceSlot,
                        onCancel = onCancelReplace
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DraftActionButton(
                    text = if (offer.rerollsRemaining > 0) "${s.rerollBtn} (${offer.rerollsRemaining})" else s.rerollBtn,
                    enabled = offer.rerollsRemaining > 0,
                    primary = false,
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = onReroll,
                    modifier = Modifier.weight(1f)
                )
                DraftActionButton(
                    text = s.skipBtn,
                    enabled = true,
                    primary = true,
                    leadingIcon = null,
                    onClick = onSkip,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        val currentInspect = inspectedRelic
        if (currentInspect != null) {
            OrnateModalOverlay(onDismiss = { inspectedRelic = null }) {
                RelicInfoCard(
                    relic = currentInspect,
                    theme = nextTheme,
                    onClose = { inspectedRelic = null }
                )
            }
        }
    }
}

@Composable
private fun RelicDraftCard(
    relic: RelicSpec,
    isSynergy: Boolean,
    isSelected: Boolean,
    sheenPhaseState: State<Float>,
    phaseOffset: Float,
    onClick: () -> Unit,
    onInspect: () -> Unit,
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

    Box(
        modifier = modifier
            .height(276.dp)
            .shadow(if (isSelected) 18.dp else 12.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(borderTop, borderBottom)))
            .border(
                width = if (isSelected) 2.5.dp else 1.2.dp,
                color = if (isSelected) Color.White else borderTop.copy(alpha = 0.9f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(2.5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(bodyTop, bodyBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(50))
                        .background(pillColor.copy(alpha = 0.94f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = relic.rarity.label,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onInspect),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Inspect ${relic.name}",
                        tint = Color(0xFFFFEEB8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val s = LocalStrings.current
            val relicNameText = s.relicName(relic.id)
            val triggerText = s.relicTrigger(relic.id)
            val shortText = s.relicShortEffect(relic.id)

            Text(
                text = relicNameText,
                color = Color(0xFFFFF6D6),
                fontFamily = AtlasDisplayFont,
                fontSize = 12.5.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(borderTop.copy(alpha = 0.52f), Color.Transparent),
                            center = center,
                            radius = size.minDimension * 0.55f
                        ),
                        blendMode = BlendMode.Plus
                    )
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .border(2.dp, borderTop, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = CityThemes.relicDrawableFor(relic.id)),
                        contentDescription = relicNameText,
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

            if (triggerText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFE08A))
                        .border(0.8.dp, Color(0xCCFFE08A), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = triggerText,
                        color = Color(0xFFFFEFA8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.3.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = shortText,
                color = Color(0xFFFFF9EC),
                fontSize = 12.sp,
                lineHeight = 15.5.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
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
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = s.synergyBadge,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x55FFFFFF))
                        .border(0.8.dp, borderTop.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = s.equipBtn,
                        color = Color(0xFFFFF6D6),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Animated sweeping diagonal metallic specular sheen
        Canvas(modifier = Modifier.matchParentSize()) {
            drawSpecularSweep(
                phase = (sheenPhaseState.value + phaseOffset) % 1f,
                alpha = 0.22f,
                halfWidth = 55f,
                overshoot = 0.4f
            )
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
    val s = LocalStrings.current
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
            text = "${s.chooseSlotToReplace}: $incomingName",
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
                        contentDescription = s.replaceBtn,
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
            text = s.cancelBtn,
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
