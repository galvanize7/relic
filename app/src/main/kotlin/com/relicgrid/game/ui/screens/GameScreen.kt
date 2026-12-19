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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.game.R
import com.relicgrid.game.ui.components.LondonAmbientParticles
import com.relicgrid.game.ui.components.LondonHeaderPlaque
import com.relicgrid.game.ui.components.OrnateRelicBar
import com.relicgrid.game.ui.components.PlayableBoardAndTray
import com.relicgrid.game.ui.theme.LondonPalette
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val game = uiState.gameState

    var showCityClearedModal by remember { mutableStateOf(false) }
    LaunchedEffect(game.status) {
        if (game.status == GameStatus.CITY_CLEARED) {
            showCityClearedModal = false
            delay(700L)
            showCityClearedModal = true
        } else {
            showCityClearedModal = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LondonPalette.TwilightDeep)
    ) {
        // Layer 1 & 2: Luminous illustrated twilight London skyline (+14% warmth & brightness lift)
        val brightenFilter = ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0f, 0f, 0f, 18f,
                    0f, 1.12f, 0f, 0f, 14f,
                    0f, 0f, 1.10f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        Image(
            painter = painterResource(id = R.drawable.bg_london),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = brightenFilter,
            modifier = Modifier.fillMaxSize()
        )

        // Luminous champagne-gold atmospheric glow behind the board + minimal top tint
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x34FFEBA8), Color.Transparent),
                        radius = 900f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x181F2D52),
                        0.32f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )

        // Layer 3: Drifting warm lantern motes & soft London mist
        LondonAmbientParticles(modifier = Modifier.fillMaxSize())

        // Layer 4 & 5: Unified ornate HUD + Relic bar + interactive 8x8 board & tray
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 8.dp)
        ) {
            val maxBoardByWidth = (maxWidth - 32.dp).coerceAtMost(460.dp)
            val maxBoardByHeight = (maxHeight - 360.dp).coerceAtLeast(220.dp)
            val boardFrameSize = minOf(maxBoardByWidth, maxBoardByHeight).coerceAtLeast(220.dp)

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LondonHeaderPlaque(
                    cityName = game.destination.displayName,
                    tierCapsule = game.destination.tierCapsule,
                    score = game.score,
                    targetScore = game.destination.targetScore,
                    streak = game.streak,
                    onPauseClick = { viewModel.setPaused(true) },
                    onSettingsClick = { viewModel.setSettingsOpen(true) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OrnateRelicBar(equippedRelicIds = game.equippedRelicIds)

                Spacer(modifier = Modifier.weight(1f))

                PlayableBoardAndTray(
                    state = game,
                    selectedTrayIndex = uiState.selectedTrayIndex,
                    preview = uiState.preview,
                    lastPopupText = uiState.lastPopupText,
                    lastPopupId = uiState.lastPopupId,
                    onSelectTrayPiece = viewModel::selectTrayPiece,
                    onHoverPreview = viewModel::updatePreview,
                    onClearPreview = viewModel::clearPreview,
                    onPlacePiece = viewModel::placePiece,
                    onPickupHaptic = viewModel::onPickupHaptic,
                    onUndo = viewModel::undo,
                    onRotatePiece = viewModel::rotateSelectedPiece,
                    onMirrorPiece = viewModel::mirrorSelectedPiece,
                    onSwap = viewModel::swapTray,
                    boardFrameSize = boardFrameSize,
                    isCelebratingWin = game.status == GameStatus.CITY_CLEARED && !showCityClearedModal
                )

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }

        // Overlays
        when {
            game.status == GameStatus.CITY_CLEARED && showCityClearedModal -> {
                OrnateModalOverlay(onDismiss = {}) {
                    CityClearedCard(
                        cityName = game.destination.displayName,
                        score = game.score,
                        moves = game.movesCount,
                        bestStreak = game.bestStreak,
                        onPlayAgain = viewModel::restartCity
                    )
                }
            }
            game.status == GameStatus.OUT_OF_MOVES -> {
                OrnateModalOverlay(onDismiss = {}) {
                    OutOfMovesCard(
                        cityName = game.destination.displayName,
                        score = game.score,
                        targetScore = game.destination.targetScore,
                        canRevive = game.canRevive,
                        onRevive = viewModel::reviveCenterBlast,
                        onRetry = viewModel::restartCity
                    )
                }
            }
            uiState.isPaused -> {
                OrnateModalOverlay(onDismiss = { viewModel.setPaused(false) }) {
                    PauseCard(
                        cityName = game.destination.displayName,
                        onResume = { viewModel.setPaused(false) },
                        onRestart = viewModel::restartCity
                    )
                }
            }
            uiState.isSettingsOpen -> {
                OrnateModalOverlay(onDismiss = { viewModel.setSettingsOpen(false) }) {
                    SettingsCard(
                        soundEnabled = uiState.soundEnabled,
                        hapticsEnabled = uiState.hapticsEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onClose = { viewModel.setSettingsOpen(false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrnateModalOverlay(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990D1224))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .clickable(enabled = false, onClick = {})
        ) {
            content()
        }
    }
}

@Composable
private fun OrnateCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(LondonPalette.BrassLight, LondonPalette.BrassMid, LondonPalette.BrassDark)
                )
            )
            .padding(2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(LondonPalette.PlaqueNavyTop, LondonPalette.PlaqueNavyBottom)
                )
            )
            .padding(22.dp)
    ) {
        content()
    }
}

@Composable
private fun GoldenActionButton(
    text: String,
    onClick: () -> Unit,
    secondary: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(
                if (secondary) {
                    Brush.verticalGradient(listOf(Color(0xFF283048), Color(0xFF171C2E)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFF6C868), Color(0xFFD0902B)))
                }
            )
            .border(1.5.dp, if (secondary) LondonPalette.BrassMid else Color(0xFFFFEAB0), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (secondary) LondonPalette.GoldText else Color(0xFF1D1306),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.8.sp
        )
    }
}

@Composable
private fun CityClearedCard(
    cityName: String,
    score: Int,
    moves: Int,
    bestStreak: Int,
    onPlayAgain: () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier.graphicsLayer {
            alpha = entrance.value
            val s = 0.88f + 0.12f * entrance.value
            scaleX = s
            scaleY = s
        }
    ) {
        OrnateCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .rotate(-5f)
                    .border(2.dp, LondonPalette.BrassLight, RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "CITY CLEARED",
                    color = LondonPalette.GoldText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.2.sp
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = cityName,
                color = LondonPalette.GoldText,
                fontFamily = FontFamily.Serif,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatPill("SCORE", String.format(Locale.US, "%,d", score))
                StatPill("MOVES", "$moves")
                StatPill("STREAK", "×$bestStreak")
            }
            Spacer(modifier = Modifier.height(20.dp))
            GoldenActionButton(text = "PLAY AGAIN", onClick = onPlayAgain)
        }
    }
    }
}

@Composable
private fun OutOfMovesCard(
    cityName: String,
    score: Int,
    targetScore: Int,
    canRevive: Boolean,
    onRevive: () -> Unit,
    onRetry: () -> Unit
) {
    OrnateCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "NO MOVES LEFT",
                color = LondonPalette.GoldText,
                fontFamily = FontFamily.Serif,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = String.format(Locale.US, "%s · %,d / %,d", cityName, score, targetScore),
                color = LondonPalette.WarmCream,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (canRevive) {
                GoldenActionButton(text = "4×4 CENTER BLAST", onClick = onRevive)
                Spacer(modifier = Modifier.height(10.dp))
            }
            GoldenActionButton(text = "RETRY $cityName", onClick = onRetry, secondary = canRevive)
        }
    }
}

@Composable
private fun PauseCard(
    cityName: String,
    onResume: () -> Unit,
    onRestart: () -> Unit
) {
    OrnateCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PAUSED",
                color = LondonPalette.GoldText,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = cityName,
                color = LondonPalette.WarmCream,
                fontSize = 12.sp,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = "RESUME", onClick = onResume)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "RESTART", onClick = onRestart, secondary = true)
        }
    }
}

@Composable
private fun SettingsCard(
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onClose: () -> Unit
) {
    OrnateCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "SETTINGS",
                color = LondonPalette.GoldText,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sound",
                    color = LondonPalette.WarmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LondonPalette.GoldPreviewCore,
                        checkedTrackColor = LondonPalette.BrassMid
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vibration",
                    color = LondonPalette.WarmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = hapticsEnabled,
                    onCheckedChange = { onToggleHaptics() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LondonPalette.GoldPreviewCore,
                        checkedTrackColor = LondonPalette.BrassMid
                    )
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = "DONE", onClick = onClose)
        }
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = LondonPalette.GoldText,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = LondonPalette.WarmCream.copy(alpha = 0.72f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
    }
}
