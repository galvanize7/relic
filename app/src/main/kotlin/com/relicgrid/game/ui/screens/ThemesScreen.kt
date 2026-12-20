package com.relicgrid.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.components.CityAmbientParticles
import com.relicgrid.game.ui.components.OrnateBottomNavBar
import com.relicgrid.game.ui.components.drawEmptyBoardCell
import com.relicgrid.game.ui.components.drawGemBlock
import com.relicgrid.game.ui.components.drawOrnateFrameDecor
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.rememberLoopingPhaseState
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.BoardThemePreset
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import com.relicgrid.game.ui.theme.StandaloneThemes

/**
 * Standalone Board Themes gallery allowing players to keep adaptive City Expedition themes
 * or switch to Nordic Birch (light), OLED Obsidian (true black), or Royal Emerald velvet.
 */
@Composable
fun ThemesScreen(
    selectedThemeId: String,
    onSelectTheme: (String) -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    val sheenPhaseState = rememberLoopingPhaseState(2800, "themesShimmer")
    val s = LocalStrings.current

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
                Text(
                    text = s.boardThemesTitle,
                    color = Color(0xFFFFF6D6),
                    fontFamily = AtlasDisplayFont,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.6.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = s.boardThemesSubtitle,
                    color = Color(0xFFE5D8BC),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 310.dp),
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(StandaloneThemes.ALL_PRESETS, key = { it.id }) { preset ->
                        ThemePresetCard(
                            preset = preset,
                            isSelected = preset.id == selectedThemeId,
                            sheenPhaseState = sheenPhaseState,
                            onClick = { onSelectTheme(preset.id) }
                        )
                    }
                }
            }
        }

        OrnateBottomNavBar(currentTab = BottomNavTab.THEMES, onSelectTab = onSelectTab)
    }
}

@Composable
private fun ThemePresetCard(
    preset: BoardThemePreset,
    isSelected: Boolean,
    sheenPhaseState: State<Float>,
    onClick: () -> Unit
) {
    val t = preset.previewTheme
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isSelected) 14.dp else 6.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(t.plaqueTop.copy(alpha = 0.94f), t.plaqueBottom.copy(alpha = 0.97f))
                )
            )
            .border(
                width = if (isSelected) 2.2.dp else 1.2.dp,
                color = if (isSelected) Color(0xFFFFF2B8) else t.brassMid.copy(alpha = 0.72f),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniThemeBoardPreview(theme = t, modifier = Modifier.size(86.dp))

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val s = LocalStrings.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.themeNames[preset.id] ?: preset.name,
                        color = t.goldText,
                        fontFamily = AtlasDisplayFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFFFE18A))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = s.equippedBadge,
                                tint = Color(0xFF1F1406),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = s.equippedBadge,
                                color = Color(0xFF1F1406),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = s.themeSubtitles[preset.id] ?: preset.subtitle,
                    color = t.brassLight.copy(alpha = 0.90f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = s.themeDescriptions[preset.id] ?: preset.description,
                    color = t.warmCream.copy(alpha = 0.92f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (isSelected) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawSpecularSweep(phase = sheenPhaseState.value, alpha = 0.22f, halfWidth = 52f, overshoot = 0.4f)
            }
        }
    }
}

@Composable
private fun MiniThemeBoardPreview(
    theme: CityVisualTheme,
    modifier: Modifier = Modifier
) {
    val outerCorner = (theme.frameCornerDp * 0.7f).coerceAtLeast(5f).dp
    val innerCorner = (outerCorner - 2.dp).coerceAtLeast(3.dp)
    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(outerCorner))
            .clip(RoundedCornerShape(outerCorner))
            .background(Brush.verticalGradient(listOf(theme.brassLight, theme.brassDark)))
            .padding(2.dp)
            .clip(RoundedCornerShape(innerCorner))
            .background(Brush.verticalGradient(listOf(theme.frameOuter, theme.frameMid, theme.frameInner)))
            .drawWithContent {
                drawContent()
                drawOrnateFrameDecor(band = 7.dp.toPx(), theme = theme, glintPhase = 0.25f)
            }
            .padding(7.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(4.dp))
                .background(theme.frameInner)
        ) {
            val cell = size.width / 3f
            for (r in 0 until 3) {
                for (c in 0 until 3) {
                    drawEmptyBoardCell(Offset(c * cell, r * cell), cell, theme)
                }
            }
            drawGemBlock(Offset(0f, 0f), cell, theme.crimson)
            drawGemBlock(Offset(cell, 0f), cell, theme.gold)
            drawGemBlock(Offset(cell, cell), cell, theme.sapphire)
            drawGemBlock(Offset(2f * cell, 2f * cell), cell, theme.emerald)
        }
    }
}
