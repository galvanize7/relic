package com.relicgrid.game.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.game.ui.components.drawGemBlock
import com.relicgrid.game.ui.components.drawObstacleStone
import com.relicgrid.game.ui.icons.LocalFireDepartment
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.AtlasGridTheme
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import java.util.Locale

fun shareDailySeedResult(context: Context, shareText: String, chooserTitle: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

@Composable
internal fun DailyClearedCard(
    displayDate: String,
    cityName: String,
    score: Int,
    dailyStreak: Int,
    theme: CityVisualTheme,
    board: BoardState? = null,
    specialTiles: Map<GridPos, SpecialTileType> = emptyMap(),
    onShareResult: () -> Unit = {},
    onReplayDaily: () -> Unit,
    onMainMenu: () -> Unit
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33FFE08A))
                    .border(1.dp, Color(0xCCFFE08A), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${s.dailySeed} · $displayDate",
                    color = Color(0xFFFFEFA8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.3.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.dailyClearedTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = cityName,
                color = theme.warmCream,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format(Locale.US, "%,d %s", score, s.pointsSuffix),
                color = theme.previewCore,
                fontFamily = AtlasDisplayFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (dailyStreak > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF9838), Color(0xFFD94A1E))))
                        .border(1.2.dp, Color(0xFFFFF0B8), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFFF6CC),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (dailyStreak == 1) s.oneDayStreak else String.format(Locale.US, s.multiDayStreakTemplate, dailyStreak),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    )
                }
            }
            if (board != null) {
                Spacer(modifier = Modifier.height(10.dp))
                DailyResultMiniBoard(
                    board = board,
                    specialTiles = specialTiles,
                    theme = theme
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            val shareShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .shadow(8.dp, shareShape)
                    .clip(shareShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFEE9E), Color(0xFFD9952B))))
                    .border(1.5.dp, Color(0xFFFFFBE0), shareShape)
                    .clickable(onClick = onShareResult),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = Color(0xFF1F1406),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.shareResultBtn,
                        color = Color(0xFF1F1406),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(9.dp))
            GoldenActionButton(text = s.mainMenuBtn, onClick = onMainMenu, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(9.dp))
            GoldenActionButton(text = s.replayTodaysSeedBtn, onClick = onReplayDaily, secondary = true, theme = theme)
        }
    }
}

@Composable
private fun DailyResultMiniBoard(
    board: BoardState,
    specialTiles: Map<GridPos, SpecialTileType>,
    theme: CityVisualTheme
) {
    Box(
        modifier = Modifier
            .size(104.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC11192E))
            .border(1.4.dp, theme.brassLight.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = size.minDimension / BoardState.BOARD_SIZE.toFloat()
            for (r in 0 until BoardState.BOARD_SIZE) {
                for (c in 0 until BoardState.BOARD_SIZE) {
                    val pos = GridPos(r, c)
                    val topLeft = Offset(c * cell, r * cell)
                    val isObstacle = specialTiles[pos] == SpecialTileType.OBSTACLE
                    val color = board.cellAt(r, c)
                    when {
                        isObstacle -> drawObstacleStone(topLeft = topLeft, size = cell, seed = r * 8 + c, theme = theme)
                        color != null -> {
                            val gemStyle = when (color) {
                                BlockColor.CRIMSON -> theme.crimson
                                BlockColor.SAPPHIRE -> theme.sapphire
                                BlockColor.GOLD -> theme.gold
                                BlockColor.EMERALD -> theme.emerald
                            }
                            drawGemBlock(topLeft = topLeft, size = cell, style = gemStyle, withShadow = false)
                        }
                        else -> {
                            drawRoundRect(
                                color = Color(0x443B4D78),
                                topLeft = Offset(topLeft.x + 1f, topLeft.y + 1f),
                                size = Size(cell - 2f, cell - 2f),
                                cornerRadius = CornerRadius(2f, 2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Daily Seed Result Share Card")
@Composable
private fun DailyClearedCardPreview() {
    AtlasGridTheme {
        val sampleCells = MutableList<BlockColor?>(BoardState.BOARD_SIZE * BoardState.BOARD_SIZE) { idx ->
            when {
                idx % 7 == 0 -> BlockColor.CRIMSON
                idx % 5 == 0 -> BlockColor.SAPPHIRE
                idx % 4 == 0 -> BlockColor.GOLD
                idx % 3 == 0 -> BlockColor.EMERALD
                else -> null
            }
        }
        DailyClearedCard(
            displayDate = "DEC 20",
            cityName = "PARIS",
            score = 14820,
            dailyStreak = 5,
            theme = CityThemes.PARIS,
            board = BoardState(sampleCells),
            onShareResult = {},
            onReplayDaily = {},
            onMainMenu = {}
        )
    }
}
