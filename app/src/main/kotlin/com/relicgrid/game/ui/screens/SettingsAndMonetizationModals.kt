package com.relicgrid.game.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.game.BuildConfig
import com.relicgrid.game.monetization.MonetizationConfig
import com.relicgrid.game.monetization.RewardedAdState
import com.relicgrid.game.ui.i18n.AppLanguage
import com.relicgrid.game.ui.i18n.LocalAppLanguage
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.i18n.stringsFor
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.AtlasGridTheme
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import java.util.Locale

@Composable
fun SettingsModalOverlay(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onClose: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON,
    selectedLanguageCode: String = LocalAppLanguage.current.code,
    onSelectLanguage: (String) -> Unit = {},
    showWorldPass: Boolean = BuildConfig.ENABLE_MONETIZATION,
    hasWorldPass: Boolean = false,
    worldPassPriceLabel: String = MonetizationConfig.DEFAULT_WORLD_PASS_PRICE,
    billingInProgress: Boolean = false,
    onPurchaseWorldPass: () -> Unit = {},
    onRestorePurchases: () -> Unit = {}
) {
    var showAboutPrivacy by remember { mutableStateOf(false) }
    OrnateModalOverlay(onDismiss = {
        if (showAboutPrivacy) showAboutPrivacy = false else onClose()
    }) {
        if (showAboutPrivacy) {
            AboutPrivacyCard(
                theme = theme,
                onBack = { showAboutPrivacy = false }
            )
        } else {
            SettingsCard(
                musicEnabled = musicEnabled,
                soundEnabled = soundEnabled,
                hapticsEnabled = hapticsEnabled,
                selectedLanguageCode = selectedLanguageCode,
                theme = theme,
                showWorldPass = showWorldPass,
                hasWorldPass = hasWorldPass,
                worldPassPriceLabel = worldPassPriceLabel,
                billingInProgress = billingInProgress,
                onToggleMusic = onToggleMusic,
                onToggleSound = onToggleSound,
                onToggleHaptics = onToggleHaptics,
                onSelectLanguage = onSelectLanguage,
                onPurchaseWorldPass = onPurchaseWorldPass,
                onRestorePurchases = onRestorePurchases,
                onOpenPrivacy = { showAboutPrivacy = true },
                onClose = onClose
            )
        }
    }
}

@Composable
internal fun SettingsCard(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    selectedLanguageCode: String,
    theme: CityVisualTheme,
    showWorldPass: Boolean = BuildConfig.ENABLE_MONETIZATION,
    hasWorldPass: Boolean = false,
    worldPassPriceLabel: String = MonetizationConfig.DEFAULT_WORLD_PASS_PRICE,
    billingInProgress: Boolean = false,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onPurchaseWorldPass: () -> Unit = {},
    onRestorePurchases: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onClose: () -> Unit
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = s.settingsTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            SettingsToggleRow(
                label = s.musicLabel,
                checked = musicEnabled,
                onToggle = onToggleMusic,
                theme = theme
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsToggleRow(
                label = s.soundLabel,
                checked = soundEnabled,
                onToggle = onToggleSound,
                theme = theme
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsToggleRow(
                label = s.vibrationLabel,
                checked = hapticsEnabled,
                onToggle = onToggleHaptics,
                theme = theme
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = s.languageLabel.uppercase(Locale.forLanguageTag(s.language.code)),
                color = theme.brassLight,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val languages = AppLanguage.entries
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                languages.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { lang ->
                            val selected = lang.code.equals(selectedLanguageCode, ignoreCase = true)
                            val pillShape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(pillShape)
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(listOf(Color(0xFFFFE591), Color(0xFFD9952B)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFF283452), Color(0xFF19223B)))
                                        }
                                    )
                                    .border(
                                        width = if (selected) 1.4.dp else 1.dp,
                                        color = if (selected) Color(0xFFFFF8DB) else theme.brassMid.copy(alpha = 0.55f),
                                        shape = pillShape
                                    )
                                    .clickable { onSelectLanguage(lang.code) }
                                    .padding(vertical = 7.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    color = if (selected) Color(0xFF1D1306) else theme.warmCream,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (showWorldPass) {
                Spacer(modifier = Modifier.height(14.dp))

                // Ethical one-time World Pass (Remove Ads) section tucked cleanly inside Settings
                val passShape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(passShape)
                        .background(Brush.verticalGradient(listOf(Color(0x99253458), Color(0xBB15203A))))
                        .border(
                            width = 1.2.dp,
                            color = if (hasWorldPass) Color(0xFF6CE6A8) else theme.brassLight.copy(alpha = 0.7f),
                            shape = passShape
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (hasWorldPass) Icons.Rounded.Check else Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (hasWorldPass) Color(0xFF6CE6A8) else Color(0xFFFFE588),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.worldPassTitle,
                            color = theme.goldText,
                            fontFamily = AtlasDisplayFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasWorldPass) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0x336CE6A8))
                                    .border(1.dp, Color(0xFF6CE6A8), RoundedCornerShape(50))
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = s.worldPassActiveBadge,
                                    color = Color(0xFF8FF5C0),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = s.worldPassDescription,
                        color = theme.warmCream.copy(alpha = 0.88f),
                        fontSize = 10.5.sp,
                        lineHeight = 14.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!hasWorldPass) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(Brush.verticalGradient(listOf(Color(0xFFFFE899), Color(0xFFD9952B))))
                                .border(1.dp, Color(0xFFFFFBE0), RoundedCornerShape(50))
                                .clickable(enabled = !billingInProgress, onClick = onPurchaseWorldPass)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (billingInProgress) "..." else "${s.worldPassBuyPrefix} · $worldPassPriceLabel",
                                color = Color(0xFF1F1406),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.restorePurchaseBtn,
                            color = theme.brassLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable(enabled = !billingInProgress, onClick = onRestorePurchases)
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SanTech Games studio attribution + Privacy Policy access
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x66121A30))
                    .border(1.dp, theme.brassMid.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenPrivacy)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = theme.brassLight,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "SanTech Games · v${BuildConfig.VERSION_NAME}",
                        color = theme.warmCream.copy(alpha = 0.85f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = s.privacyPolicyBtn,
                    color = theme.goldText,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            GoldenActionButton(text = s.doneBtn, onClick = onClose, theme = theme)
        }
    }
}

@Composable
private fun AboutPrivacyCard(
    theme: CityVisualTheme,
    onBack: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = s.aboutTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ATLAS GRID · v${BuildConfig.VERSION_NAME}",
                color = theme.brassLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = s.aboutBody,
                color = theme.warmCream,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            GoldenActionButton(
                text = s.openWebPolicyBtn,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                },
                secondary = true,
                theme = theme
            )
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.doneBtn, onClick = onBack, theme = theme)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    theme: CityVisualTheme
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = theme.warmCream,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.previewCore,
                checkedTrackColor = theme.brassMid
            )
        )
    }
}

@Composable
internal fun TestRewardedAdOverlay(
    showing: RewardedAdState.Showing,
    theme: CityVisualTheme,
    onDismissWithoutReward: () -> Unit
) {
    val s = LocalStrings.current
    val progress = ((showing.totalSeconds - showing.remainingSeconds + 1).toFloat() /
        showing.totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    OrnateModalOverlay(onDismiss = {}) {
        OrnateCard(theme = theme) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x3342BA7E))
                        .border(1.dp, Color(0xFF6CE6A8), RoundedCornerShape(50))
                        .padding(horizontal = 11.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "TEST AD · ADMOB",
                        color = Color(0xFF9DF5C8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.testAdTitle,
                    color = theme.goldText,
                    fontFamily = AtlasDisplayFont,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = s.testAdSubtitle,
                    color = theme.warmCream,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = showing.adUnitId,
                    color = theme.warmCream.copy(alpha = 0.58f),
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = String.format(Locale.US, s.testAdCountdownTemplate, showing.remainingSeconds),
                    color = theme.previewCore,
                    fontFamily = AtlasDisplayFont,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF0E1528))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF5CE09B), Color(0xFFFFE58A))))
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                GoldenActionButton(
                    text = s.testAdCloseBtn,
                    onClick = onDismissWithoutReward,
                    secondary = true,
                    theme = theme
                )
            }
        }
    }
}

@Preview(name = "Settings World Pass (Russian)")
@Composable
private fun SettingsWorldPassRussianPreview() {
    val ru = stringsFor(AppLanguage.RUSSIAN)
    CompositionLocalProvider(
        LocalAppLanguage provides AppLanguage.RUSSIAN,
        LocalStrings provides ru
    ) {
        AtlasGridTheme {
            SettingsCard(
                musicEnabled = true,
                soundEnabled = true,
                hapticsEnabled = true,
                selectedLanguageCode = AppLanguage.RUSSIAN.code,
                theme = CityThemes.LONDON,
                hasWorldPass = false,
                onToggleMusic = {},
                onToggleSound = {},
                onToggleHaptics = {},
                onSelectLanguage = {},
                onClose = {}
            )
        }
    }
}
