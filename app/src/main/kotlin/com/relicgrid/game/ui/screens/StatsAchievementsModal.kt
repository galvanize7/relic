package com.relicgrid.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.stats.AchievementCatalog
import com.relicgrid.engine.stats.AchievementCategory
import com.relicgrid.engine.stats.AchievementProgress
import com.relicgrid.engine.stats.ExpeditionStats
import com.relicgrid.game.ui.icons.AutoAwesome
import com.relicgrid.game.ui.icons.EmojiEvents
import com.relicgrid.game.ui.icons.LocalFireDepartment
import com.relicgrid.game.ui.icons.Public
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.AtlasGridTheme
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import java.util.Locale

@Composable
fun StatsAchievementsModalOverlay(
    stats: ExpeditionStats,
    clearedCityIds: Set<String>,
    currentDailyStreak: Int,
    onClose: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    OrnateModalOverlay(onDismiss = onClose) {
        StatsAchievementsCard(
            stats = stats,
            clearedCityIds = clearedCityIds,
            currentDailyStreak = currentDailyStreak,
            theme = theme,
            onClose = onClose
        )
    }
}

@Composable
internal fun StatsAchievementsCard(
    stats: ExpeditionStats,
    clearedCityIds: Set<String>,
    currentDailyStreak: Int,
    theme: CityVisualTheme = CityThemes.LONDON,
    onClose: () -> Unit,
    initialTab: Int = 0
) {
    val s = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val achievements = remember(stats, clearedCityIds, currentDailyStreak) {
        AchievementCatalog.evaluateAll(stats, clearedCityIds, currentDailyStreak)
    }
    val unlockedCount = achievements.count { it.unlocked }

    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFE588),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = s.expeditionJournalTitle,
                    color = theme.goldText,
                    fontFamily = AtlasDisplayFont,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ornate two-tab segmented switcher (STATS | ACHIEVEMENTS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x8810182E))
                    .border(1.dp, theme.brassMid.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                JournalSegmentTab(
                    label = s.statsTabLabel,
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                JournalSegmentTab(
                    label = "${s.achievementsTabLabel} ($unlockedCount/${achievements.size})",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                StatsOverviewGrid(
                    stats = stats,
                    clearedCityCount = clearedCityIds.size,
                    totalCityCount = DestinationCatalog.ALL.size,
                    bestDailyStreak = maxOf(stats.bestDailyStreak, currentDailyStreak),
                    theme = theme
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    achievements.forEach { progress ->
                        AchievementRowCard(progress = progress, theme = theme)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GoldenActionButton(text = s.doneBtn, onClick = onClose, theme = theme)
        }
    }
}

@Composable
private fun JournalSegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(pillShape)
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(Color(0xFFFFE58C), Color(0xFFD9952B)))
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF1F1406) else Color(0xFFD9CBA8),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatsOverviewGrid(
    stats: ExpeditionStats,
    clearedCityCount: Int,
    totalCityCount: Int,
    bestDailyStreak: Int,
    theme: CityVisualTheme
) {
    val s = LocalStrings.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = s.statCitiesCleared,
                value = "$clearedCityCount / $totalCityCount",
                accent = Color(0xFFFFE078),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = s.statLinesCleared,
                value = String.format(Locale.US, "%,d", stats.totalLinesCleared),
                accent = Color(0xFF7AD4FF),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = s.statBestStreak,
                value = if (stats.bestStreakEver > 0) "×${stats.bestStreakEver}" else "—",
                accent = Color(0xFFFFA95C),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = s.statBestMove,
                value = if (stats.bestSingleMoveScore > 0) {
                    String.format(Locale.US, "%,d", stats.bestSingleMoveScore)
                } else {
                    "—"
                },
                accent = Color(0xFF6CE6A8),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = s.statDailyClears,
                value = String.format(Locale.US, "%,d", stats.totalDailyChallengesCleared),
                accent = Color(0xFFFFE58A),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = s.statBestDailyStreak,
                value = if (bestDailyStreak > 0) "${bestDailyStreak}${s.dayShortSuffix}" else "—",
                accent = Color(0xFFFF8F66),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = s.statRelicTriggers,
                value = String.format(Locale.US, "%,d", stats.totalRelicTriggers),
                accent = Color(0xFFD6A8FF),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = s.statBlocksPlaced,
                value = String.format(Locale.US, "%,d", stats.totalBlocksPlaced),
                accent = Color(0xFFA6D8FF),
                theme = theme,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatMetricTile(
    label: String,
    value: String,
    accent: Color,
    theme: CityVisualTheme,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0x991B2947), Color(0xBB10192E))))
            .border(1.dp, theme.brassMid.copy(alpha = 0.55f), shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = AtlasDisplayFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = theme.warmCream.copy(alpha = 0.88f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AchievementRowCard(
    progress: AchievementProgress,
    theme: CityVisualTheme
) {
    val s = LocalStrings.current
    val unlocked = progress.unlocked
    val cardShape = RoundedCornerShape(12.dp)
    val badgeIcon = when (progress.spec.category) {
        AchievementCategory.EXPLORATION -> Icons.Rounded.Public
        AchievementCategory.MASTERY -> Icons.Rounded.Star
        AchievementCategory.RELICS -> Icons.Rounded.AutoAwesome
        AchievementCategory.DAILY -> Icons.Rounded.LocalFireDepartment
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (unlocked) {
                    Brush.horizontalGradient(listOf(Color(0xAA2F3E5E), Color(0xCC1E2C4A)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0x88162038), Color(0xAA10172A)))
                }
            )
            .border(
                width = if (unlocked) 1.4.dp else 1.dp,
                color = if (unlocked) Color(0xFFFFDC7A) else theme.brassMid.copy(alpha = 0.40f),
                shape = cardShape
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (unlocked) {
                        Brush.verticalGradient(listOf(Color(0xFFFFEE9C), Color(0xFFD9952B)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF283454), Color(0xFF1A223A)))
                    }
                )
                .border(
                    width = 1.2.dp,
                    color = if (unlocked) Color(0xFFFFFBE0) else Color(0xFF6B5E49),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Rounded.Check else badgeIcon,
                contentDescription = null,
                tint = if (unlocked) Color(0xFF1F1406) else Color(0xFFA89F88),
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.achievementTitle(progress.spec.id, progress.spec.defaultTitle),
                    color = if (unlocked) Color(0xFFFFF3C6) else theme.warmCream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (unlocked) s.unlockedBadge else "${progress.clampedCurrent}/${progress.target}",
                    color = if (unlocked) Color(0xFF7BE8A8) else Color(0xFFE5C882),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = s.achievementDescription(progress.spec.id, progress.spec.defaultDescription),
                color = theme.warmCream.copy(alpha = 0.80f),
                fontSize = 10.sp,
                lineHeight = 13.sp,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF0E1528))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.progressFraction.coerceAtLeast(if (progress.clampedCurrent > 0) 0.06f else 0f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (unlocked) {
                                Brush.horizontalGradient(listOf(Color(0xFF5CE09B), Color(0xFFFFE58A)))
                            } else {
                                Brush.horizontalGradient(listOf(Color(0xFFD69A3B), Color(0xFFFFE38C)))
                            }
                        )
                )
            }
        }
    }
}

@Preview(name = "Expedition Journal Stats")
@Composable
private fun ExpeditionJournalStatsPreview() {
    AtlasGridTheme {
        StatsAchievementsCard(
            stats = ExpeditionStats(
                totalGamesPlayed = 18,
                totalCitiesCleared = 9,
                totalLinesCleared = 142,
                totalBlocksPlaced = 1280,
                bestSingleMoveScore = 3450,
                bestStreakEver = 6,
                totalDailyChallengesCleared = 4,
                bestDailyStreak = 5,
                totalRelicTriggers = 74,
                highestCityScore = 26400
            ),
            clearedCityIds = setOf("london", "paris", "berlin", "warsaw", "istanbul", "baku"),
            currentDailyStreak = 5,
            onClose = {},
            initialTab = 0
        )
    }
}

@Preview(name = "Expedition Journal Achievements")
@Composable
private fun ExpeditionJournalAchievementsPreview() {
    AtlasGridTheme {
        StatsAchievementsCard(
            stats = ExpeditionStats(
                totalGamesPlayed = 18,
                totalCitiesCleared = 9,
                totalLinesCleared = 142,
                totalBlocksPlaced = 1280,
                bestSingleMoveScore = 3450,
                bestStreakEver = 6,
                totalDailyChallengesCleared = 4,
                bestDailyStreak = 5,
                totalRelicTriggers = 74,
                highestCityScore = 26400
            ),
            clearedCityIds = setOf("london", "paris", "berlin", "warsaw", "istanbul", "baku"),
            currentDailyStreak = 5,
            onClose = {},
            initialTab = 1
        )
    }
}
