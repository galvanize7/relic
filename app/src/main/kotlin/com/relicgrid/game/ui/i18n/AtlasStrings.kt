package com.relicgrid.game.ui.i18n

import com.relicgrid.engine.model.Continent
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.game.ui.screens.MapTierFilter

/**
 * Complete localized string catalog for Atlas Grid across all 8 supported languages:
 * English, French, German, Spanish, Turkish, Russian, Hindi, and Chinese.
 */
data class AtlasStrings(
    val language: AppLanguage,
    // Navigation tabs
    val navHome: String,
    val navMap: String,
    val navRelics: String,
    val navThemes: String,
    // Home Hub
    val worldExpedition: String,
    val dailySeed: String,
    val dailyClearedBadge: String,
    val playBtn: String,
    val replayBtn: String,
    val continueCityPrefix: String,
    val startExpedition: String,
    val newExpedition: String,
    val worldPassport: String,
    val stampsSuffix: String,
    val dayShortSuffix: String,
    // World Map
    val targetLabel: String,
    val flyToPrefix: String,
    val cityLockedHint: String,
    val nextBadge: String,
    val stoneObstaclesPrefix: String,
    val stoneObstaclesSuffix: String,
    // Relic Codex
    val relicCodexTitle: String,
    val relicCodexSubtitle: String,
    val equippedBadge: String,
    val relicLockedHintTemplate: String, // %s -> cityName
    val relicDraftAvailableHint: String,
    // Themes Screen
    val boardThemesTitle: String,
    val boardThemesSubtitle: String,
    val themeNames: Map<String, String>,
    val themeSubtitles: Map<String, String>,
    val themeDescriptions: Map<String, String>,
    // Modals & Settings
    val settingsTitle: String,
    val musicLabel: String,
    val soundLabel: String,
    val vibrationLabel: String,
    val languageLabel: String,
    val doneBtn: String,
    val pausedTitle: String,
    val resumeBtn: String,
    val howToPlayBtn: String,
    val restartBtn: String,
    val worldMapBtn: String,
    val mainMenuBtn: String,
    val exitGameTitle: String,
    val exitGameMessage: String,
    val stayBtn: String,
    val exitBtn: String,
    val leaveGameTitle: String,
    val leaveDailyMessage: String,
    val leaveCityMessageTemplate: String, // %s -> cityName
    val keepPlayingBtn: String,
    val gotItBtn: String,
    // City Briefing
    val goalPointsTemplate: String, // %s -> formatted score
    val stoneObstaclesCountPrefix: String,
    val stoneObstaclesExplain: String,
    val activeRelicsLabel: String,
    val howToPlayTitle: String,
    val ruleRotate: String,
    val ruleDrag: String,
    val ruleGoalExpedition: String,
    val ruleGoalDaily: String,
    val playDailySeedBtn: String,
    val playCityPrefix: String,
    // Out of Moves & Daily Cleared
    val noMovesLeftTitle: String,
    val centerBlastBtn: String,
    val retryPrefix: String,
    val dailyClearedTitle: String,
    val pointsSuffix: String,
    val oneDayStreak: String,
    val multiDayStreakTemplate: String, // %d -> days
    val replayTodaysSeedBtn: String,
    // Relic Draft Modal
    val cityClearedStamp: String,
    val relicDraftTitle: String,
    val relicGuideTitle: String,
    val relicGuideBody: String,
    val chooseSlotToReplace: String,
    val cancelBtn: String,
    val rerollBtn: String,
    val skipBtn: String,
    val equipBtn: String,
    val replaceBtn: String,
    val synergyBadge: String,
    val equippedSlotsLabel: String,
    // Continents, Map Filters, Rarities
    val continents: Map<Continent, String>,
    val mapFilters: Map<MapTierFilter, String>,
    val rarities: Map<RelicRarity, String>,
    // 20 Cities & Countries
    val cityNames: Map<String, String>,
    val countryNames: Map<String, String>,
    // 20 City Twists & 20 Relics
    val twistTitles: Map<String, String>,
    val twistDescriptions: Map<String, String>,
    val relicNames: Map<String, String>,
    val relicTriggers: Map<String, String>,
    val relicShortEffects: Map<String, String>,
    val relicDetailedEffects: Map<String, String>,
    // Milestone 5: Shareable Daily Card, Stats & Achievements, World Pass & Rewarded Ad
    val shareResultBtn: String,
    val shareMovesLabel: String,
    val shareBestLabel: String,
    val shareDayStreakSuffix: String,
    val shareChooserTitle: String,
    val expeditionJournalTitle: String,
    val statsTabLabel: String,
    val achievementsTabLabel: String,
    val statCitiesCleared: String,
    val statLinesCleared: String,
    val statBestStreak: String,
    val statBestMove: String,
    val statDailyClears: String,
    val statBestDailyStreak: String,
    val statRelicTriggers: String,
    val statBlocksPlaced: String,
    val unlockedBadge: String,
    val achievementTitles: Map<String, String>,
    val achievementDescriptions: Map<String, String>,
    val watchAdReviveBtn: String,
    val worldPassReviveBtn: String,
    val worldPassTitle: String,
    val worldPassDescription: String,
    val worldPassActiveBadge: String,
    val worldPassBuyPrefix: String,
    val restorePurchaseBtn: String,
    val testAdTitle: String,
    val testAdSubtitle: String,
    val testAdCountdownTemplate: String, // %d -> seconds
    val testAdCloseBtn: String,
    // About & Privacy
    val privacyPolicyBtn: String,
    val aboutTitle: String,
    val aboutBody: String,
    val openWebPolicyBtn: String
) {
    fun cityName(cityId: String): String = cityNames[cityId] ?: DestinationCatalog.byId(cityId).displayName
    fun countryName(cityId: String): String = countryNames[cityId] ?: DestinationCatalog.byId(cityId).country
    fun continentLabel(c: Continent): String = continents[c] ?: c.label
    fun mapFilterLabel(f: MapTierFilter): String = mapFilters[f] ?: f.label
    fun rarityLabel(r: RelicRarity): String = rarities[r] ?: r.label
    fun twistTitle(city: DestinationSpec): String = twistTitles[city.id] ?: city.twistTitle
    fun twistDescription(city: DestinationSpec): String = twistDescriptions[city.id] ?: city.twistDescription
    fun relicName(relicId: String): String = relicNames[relicId] ?: RelicCatalog.byId(relicId)?.name ?: relicId
    fun relicTrigger(relicId: String): String = relicTriggers[relicId] ?: RelicCatalog.byId(relicId)?.triggerLabel.orEmpty()
    fun relicShortEffect(relicId: String): String = relicShortEffects[relicId] ?: RelicCatalog.byId(relicId)?.shortEffect.orEmpty()
    fun relicDetailedEffect(relicId: String): String = relicDetailedEffects[relicId] ?: RelicCatalog.byId(relicId)?.detailedEffect.orEmpty()
    fun achievementTitle(id: String, fallback: String): String = achievementTitles[id] ?: fallback
    fun achievementDescription(id: String, fallback: String): String = achievementDescriptions[id] ?: fallback

    fun mapCardTitle(city: DestinationSpec): String {
        val cn = cityName(city.id)
        val co = countryName(city.id)
        return if (cn.equals(co, ignoreCase = true)) cn else "$cn, ${co.uppercase()}"
    }
}

fun stringsFor(language: AppLanguage): AtlasStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.FRENCH -> FrenchStrings
    AppLanguage.GERMAN -> GermanStrings
    AppLanguage.SPANISH -> SpanishStrings
    AppLanguage.TURKISH -> TurkishStrings
    AppLanguage.RUSSIAN -> RussianStrings
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.CHINESE -> ChineseStrings
}
