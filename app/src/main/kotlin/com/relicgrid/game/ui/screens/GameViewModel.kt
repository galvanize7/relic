package com.relicgrid.game.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.relicgrid.data.ExpeditionRepository
import com.relicgrid.data.ExpeditionSaveData
import com.relicgrid.data.InMemoryExpeditionRepository
import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.engine.RelicDraftEngine
import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.ClearPreview
import com.relicgrid.engine.model.Continent
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicTriggerEvent
import com.relicgrid.engine.seed.DailyChallengeSpec
import com.relicgrid.engine.seed.DailySeed
import com.relicgrid.engine.seed.SeededRandom
import com.relicgrid.engine.stats.ExpeditionStats
import com.relicgrid.feedback.HapticsController
import com.relicgrid.feedback.MusicController
import com.relicgrid.feedback.SoundController
import com.relicgrid.game.BuildConfig
import com.relicgrid.game.monetization.BillingController
import com.relicgrid.game.monetization.BillingPurchaseResult
import com.relicgrid.game.monetization.MonetizationConfig
import com.relicgrid.game.monetization.RewardedAdController
import com.relicgrid.game.monetization.RewardedAdOutcome
import com.relicgrid.game.monetization.RewardedAdState
import com.relicgrid.game.monetization.TestBillingController
import com.relicgrid.game.monetization.TestRewardedAdController
import com.relicgrid.game.ui.theme.StandaloneThemes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

enum class AppScreen { HOME, MAP, RELICS, THEMES, PLAY }

enum class MapTierFilter(val label: String) {
    EUROPE("EUROPE"),
    AFRICA("AFRICA"),
    ASIA("ASIA"),
    SOUTH("OCEANIA"),
    AMERICA("AMERICA")
}

data class GameUiState(
    val gameState: GameState,
    val preview: ClearPreview? = null,
    val isPaused: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isStatsOpen: Boolean = false,
    val isExitConfirmOpen: Boolean = false,
    val showCityBriefing: Boolean = false,
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val lastPopupText: String? = null,
    val lastSecondaryCallout: String? = null,
    val lastRelicTriggers: List<RelicTriggerEvent> = emptyList(),
    val lastPopupId: Long = 0L,
    val currentScreen: AppScreen = AppScreen.HOME,
    val hasStartedRun: Boolean = false,
    val unlockedCityIds: Set<String> = setOf(DestinationCatalog.LONDON.id),
    val clearedCityBestScores: Map<String, Int> = emptyMap(),
    val expeditionRelicIds: List<String> = listOf(RelicCatalog.BIG_BEN_CHIME.id),
    val selectedMapCityId: String = DestinationCatalog.LONDON.id,
    val selectedMapFilter: MapTierFilter = MapTierFilter.EUROPE,
    val activeDraftOffer: RelicDraftOffer? = null,
    val pendingReplaceRelicId: String? = null,
    val selectedThemeId: String = StandaloneThemes.EXPEDITION_ID,
    val dailyStreak: Int = 0,
    val lastDailyClearedDateKey: Int = 0,
    val dailyBestScores: Map<Int, Int> = emptyMap(),
    val languageCode: String = "",
    val isDailyMode: Boolean = false,
    val activeDailySpec: DailyChallengeSpec? = null,
    val savedExpeditionGameState: GameState? = null,
    val stats: ExpeditionStats = ExpeditionStats(),
    val isMonetizationEnabled: Boolean = BuildConfig.ENABLE_MONETIZATION,
    val hasWorldPass: Boolean = false,
    val worldPassPriceLabel: String = MonetizationConfig.DEFAULT_WORLD_PASS_PRICE,
    val billingInProgress: Boolean = false,
    val isTestMonetization: Boolean = true,
    val rewardedAdState: RewardedAdState = RewardedAdState.Ready
)

class GameViewModel(
    private val engine: GameEngine = GameEngine(),
    private val draftEngine: RelicDraftEngine = RelicDraftEngine(),
    private val repository: ExpeditionRepository = InMemoryExpeditionRepository(),
    private val haptics: HapticsController? = null,
    private val sound: SoundController? = null,
    private val music: MusicController? = null,
    private val rewardedAds: RewardedAdController = TestRewardedAdController(),
    private val billing: BillingController = TestBillingController()
) : ViewModel() {

    private val popupCounter = AtomicLong(0L)
    private var runCounter = System.currentTimeMillis()
    private var hasUserMutated = false

    private val _uiState = MutableStateFlow(
        GameUiState(
            gameState = engine.newGame(
                destination = DestinationCatalog.LONDON,
                seed = runCounter,
                initialRelics = listOf(RelicCatalog.BIG_BEN_CHIME.id)
            )
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        rewardedAds.preload()
        viewModelScope.launch {
            rewardedAds.adState.collect { adState ->
                _uiState.update { it.copy(rewardedAdState = adState) }
            }
        }
        viewModelScope.launch {
            billing.worldPassPriceLabel.collect { price ->
                _uiState.update {
                    it.copy(
                        worldPassPriceLabel = price,
                        isTestMonetization = billing.isTestMode || rewardedAds.isTestMode
                    )
                }
            }
        }
        viewModelScope.launch {
            billing.purchaseInProgress.collect { inProgress ->
                _uiState.update { it.copy(billingInProgress = inProgress) }
            }
        }
        viewModelScope.launch {
            val saved = repository.load()
            if (saved != null && !hasUserMutated) {
                sound?.enabled = saved.soundEnabled
                haptics?.enabled = saved.hapticsEnabled
                music?.enabled = saved.musicEnabled
                billing.syncFromSaved(saved.hasWorldPass)
                music?.setLocation("menu", inGameplay = false)
                val activeFilter = filterForContinent(saved.gameState.destination.continent)
                _uiState.update {
                    it.copy(
                        gameState = saved.gameState,
                        preview = null,
                        hasStartedRun = saved.hasStartedRun,
                        unlockedCityIds = saved.unlockedCityIds,
                        clearedCityBestScores = saved.clearedCityBestScores,
                        expeditionRelicIds = saved.expeditionRelicIds,
                        activeDraftOffer = saved.activeDraftOffer,
                        musicEnabled = saved.musicEnabled,
                        soundEnabled = saved.soundEnabled,
                        hapticsEnabled = saved.hapticsEnabled,
                        selectedThemeId = saved.selectedThemeId,
                        dailyStreak = saved.dailyStreak,
                        lastDailyClearedDateKey = saved.lastDailyClearedDateKey,
                        dailyBestScores = saved.dailyBestScores,
                        languageCode = saved.languageCode,
                        stats = saved.stats,
                        hasWorldPass = saved.hasWorldPass || billing.worldPassOwned.value,
                        selectedMapCityId = saved.gameState.destination.id,
                        selectedMapFilter = activeFilter
                    )
                }
            }
        }
    }

    private fun GameUiState.toSaveData(): ExpeditionSaveData = ExpeditionSaveData(
        gameState = if (isDailyMode && savedExpeditionGameState != null) savedExpeditionGameState else gameState,
        hasStartedRun = hasStartedRun,
        unlockedCityIds = unlockedCityIds,
        clearedCityBestScores = clearedCityBestScores,
        expeditionRelicIds = expeditionRelicIds,
        activeDraftOffer = activeDraftOffer,
        soundEnabled = soundEnabled,
        hapticsEnabled = hapticsEnabled,
        musicEnabled = musicEnabled,
        selectedThemeId = selectedThemeId,
        dailyStreak = dailyStreak,
        lastDailyClearedDateKey = lastDailyClearedDateKey,
        dailyBestScores = dailyBestScores,
        languageCode = languageCode,
        stats = stats,
        hasWorldPass = hasWorldPass
    )

    private fun updateAndPersist(transform: (GameUiState) -> GameUiState) {
        hasUserMutated = true
        val updated = _uiState.updateAndGet(transform)
        repository.save(updated.toSaveData())
    }

    fun selectTheme(themeId: String) {
        sound?.onPiecePickup()
        updateAndPersist { it.copy(selectedThemeId = themeId) }
    }

    fun selectLanguage(code: String) {
        sound?.onPiecePickup()
        updateAndPersist { it.copy(languageCode = code) }
    }

    fun startDailyChallenge() {
        val current = _uiState.value
        val today = DailySeed.challengeForDate(DailySeed.todayDateKey())
        val stashedExpedition = if (current.isDailyMode) current.savedExpeditionGameState else current.gameState
        val fresh = engine.newGame(
            destination = today.destination,
            seed = today.seed,
            initialRelics = today.loadoutRelicIds
        )
        sound?.onPiecePickup()
        music?.setLocation(today.destination.id, inGameplay = true)
        updateAndPersist {
            it.copy(
                gameState = fresh,
                preview = null,
                isPaused = false,
                isSettingsOpen = false,
                isStatsOpen = false,
                isExitConfirmOpen = false,
                showCityBriefing = true,
                lastPopupText = null,
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList(),
                pendingReplaceRelicId = null,
                isDailyMode = true,
                activeDailySpec = today,
                savedExpeditionGameState = stashedExpedition,
                stats = it.stats.recordGameStarted(),
                currentScreen = AppScreen.PLAY
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        val locationId = if (screen == AppScreen.PLAY) _uiState.value.gameState.destination.id else "menu"
        music?.setLocation(locationId, inGameplay = screen == AppScreen.PLAY)
        _uiState.update { state ->
            val exitingDaily = screen != AppScreen.PLAY && state.isDailyMode
            state.copy(
                gameState = if (exitingDaily && state.savedExpeditionGameState != null) {
                    state.savedExpeditionGameState
                } else {
                    state.gameState
                },
                isDailyMode = if (exitingDaily) false else state.isDailyMode,
                activeDailySpec = if (exitingDaily) null else state.activeDailySpec,
                savedExpeditionGameState = if (exitingDaily) null else state.savedExpeditionGameState,
                currentScreen = screen,
                isPaused = false,
                isSettingsOpen = false,
                isStatsOpen = false,
                isExitConfirmOpen = false,
                showCityBriefing = false
            )
        }
    }

    fun startNewExpedition() {
        runCounter += 1L
        val startingRelics = listOf(RelicCatalog.BIG_BEN_CHIME.id)
        val fresh = engine.newGame(
            destination = DestinationCatalog.LONDON,
            seed = runCounter,
            initialRelics = startingRelics
        )
        sound?.onPiecePickup()
        music?.setLocation(DestinationCatalog.LONDON.id, inGameplay = true)
        updateAndPersist {
            it.copy(
                gameState = fresh,
                preview = null,
                isPaused = false,
                isSettingsOpen = false,
                isStatsOpen = false,
                isExitConfirmOpen = false,
                showCityBriefing = true,
                lastPopupText = null,
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList(),
                expeditionRelicIds = startingRelics,
                hasStartedRun = true,
                activeDraftOffer = null,
                pendingReplaceRelicId = null,
                isDailyMode = false,
                activeDailySpec = null,
                savedExpeditionGameState = null,
                stats = it.stats.recordGameStarted(),
                selectedMapCityId = DestinationCatalog.LONDON.id,
                selectedMapFilter = MapTierFilter.EUROPE,
                currentScreen = AppScreen.PLAY
            )
        }
    }

    fun continueExpedition() {
        val current = _uiState.value
        val canResumeActiveCity = current.hasStartedRun && (
            current.gameState.status == GameStatus.PLAYING ||
                current.gameState.status == GameStatus.OUT_OF_MOVES ||
                current.activeDraftOffer != null
            )
        if (canResumeActiveCity) {
            sound?.onPiecePickup()
            navigateTo(AppScreen.PLAY)
        } else {
            val frontier = DestinationCatalog.ALL
                .lastOrNull { it.id in current.unlockedCityIds }
                ?: DestinationCatalog.LONDON
            flyToCity(frontier.id)
        }
    }

    private fun filterForContinent(continent: Continent): MapTierFilter = when (continent) {
        Continent.EUROPE -> MapTierFilter.EUROPE
        Continent.AFRICA -> MapTierFilter.AFRICA
        Continent.ASIA -> MapTierFilter.ASIA
        Continent.OCEANIA, Continent.ANTARCTICA -> MapTierFilter.SOUTH
        Continent.AMERICA -> MapTierFilter.AMERICA
    }

    fun selectMapFilter(filter: MapTierFilter) {
        val current = _uiState.value
        val candidates = when (filter) {
            MapTierFilter.EUROPE -> DestinationCatalog.ALL.filter { it.continent == Continent.EUROPE }
            MapTierFilter.AFRICA -> DestinationCatalog.ALL.filter { it.continent == Continent.AFRICA }
            MapTierFilter.ASIA -> DestinationCatalog.ALL.filter { it.continent == Continent.ASIA }
            MapTierFilter.SOUTH -> DestinationCatalog.ALL.filter {
                it.continent == Continent.OCEANIA || it.continent == Continent.ANTARCTICA
            }
            MapTierFilter.AMERICA -> DestinationCatalog.ALL.filter { it.continent == Continent.AMERICA }
        }
        val focusCity = candidates.firstOrNull {
            it.id in current.unlockedCityIds && it.id !in current.clearedCityBestScores
        } ?: candidates.firstOrNull() ?: DestinationCatalog.LONDON

        _uiState.update {
            it.copy(selectedMapFilter = filter, selectedMapCityId = focusCity.id)
        }
    }

    fun selectMapCity(cityId: String) {
        val city = DestinationCatalog.byId(cityId)
        _uiState.update {
            it.copy(selectedMapCityId = city.id, selectedMapFilter = filterForContinent(city.continent))
        }
    }

    fun flyToCity(cityId: String, relicsOverride: List<String>? = null) {
        val current = _uiState.value
        if (cityId !in DestinationCatalog.PLAYABLE_IDS || cityId !in current.unlockedCityIds) return
        val dest = DestinationCatalog.byId(cityId)
        val relics = relicsOverride ?: current.expeditionRelicIds
        runCounter += 1L
        val fresh = engine.newGame(
            destination = dest,
            seed = runCounter,
            initialRelics = relics
        )
        sound?.onPiecePickup()
        music?.setLocation(dest.id, inGameplay = true)
        updateAndPersist {
            it.copy(
                gameState = fresh,
                expeditionRelicIds = relics,
                preview = null,
                isPaused = false,
                isSettingsOpen = false,
                isStatsOpen = false,
                isExitConfirmOpen = false,
                showCityBriefing = true,
                lastPopupText = null,
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList(),
                activeDraftOffer = null,
                pendingReplaceRelicId = null,
                isDailyMode = false,
                activeDailySpec = null,
                savedExpeditionGameState = null,
                stats = it.stats.recordGameStarted(),
                selectedMapCityId = dest.id,
                selectedMapFilter = filterForContinent(dest.continent),
                hasStartedRun = true,
                currentScreen = AppScreen.PLAY
            )
        }
    }

    fun onPickupHaptic() {
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
    }

    fun updatePreview(trayIndex: Int, anchorRow: Int, anchorCol: Int) {
        val current = _uiState.value
        val nextPreview = engine.previewPlacement(current.gameState, trayIndex, anchorRow, anchorCol)
        if (nextPreview.isValid && nextPreview != current.preview) {
            haptics?.onSnapHover()
        }
        _uiState.update {
            it.copy(preview = if (nextPreview.isValid) nextPreview else null)
        }
    }

    fun clearPreview() {
        _uiState.update { it.copy(preview = null) }
    }

    fun placePiece(trayIndex: Int, anchorRow: Int, anchorCol: Int) {
        val current = _uiState.value
        val result = engine.placePiece(current.gameState, trayIndex, anchorRow, anchorCol)
        if (!result.accepted) {
            haptics?.onError()
            sound?.onError()
            _uiState.update { it.copy(preview = null) }
            return
        }

        val event = result.event
        if (event != null) {
            sound?.onPiecePlaced(event.placedCells.size)
            when {
                event.cityCleared -> {
                    haptics?.onCityCleared()
                    sound?.onCityCleared()
                }
                event.linesCleared > 0 -> {
                    haptics?.onLineCleared(event.linesCleared)
                    sound?.onLineCleared(event.linesCleared, event.streakAfter)
                }
                else -> haptics?.onPiecePlaced()
            }
        }
        val popupText = when {
            event == null -> null
            event.linesCleared >= 2 && event.streakAfter >= 2 -> "+${event.pointsAwarded}  ×${event.streakAfter}!"
            event.linesCleared >= 2 -> "+${event.pointsAwarded}  COMBO!"
            event.linesCleared == 1 && event.streakAfter >= 2 -> "+${event.pointsAwarded}  ×${event.streakAfter}"
            else -> "+${event.pointsAwarded}"
        }

        val secondaryCallout = event?.let { ev ->
            val parts = mutableListOf<String>()
            ev.twistCallout?.let { parts.add(it) }
            ev.relicTriggers.forEach { parts.add(it.callout) }
            parts.take(2).joinToString(" · ").ifEmpty { null }
        }

        val nextUnlocked = current.unlockedCityIds.toMutableSet()
        val nextBestScores = current.clearedCityBestScores.toMutableMap()
        var nextDraftOffer = current.activeDraftOffer
        var nextDailyStreak = current.dailyStreak
        var nextDailyLastDate = current.lastDailyClearedDateKey
        val nextDailyScores = current.dailyBestScores.toMutableMap()

        if (event?.cityCleared == true) {
            if (current.isDailyMode) {
                val todayKey = current.activeDailySpec?.dateKey ?: DailySeed.todayDateKey()
                val (updatedDate, updatedStreak) = DailySeed.updateDailyStreak(
                    lastClearedDateKey = current.lastDailyClearedDateKey,
                    currentStreak = current.dailyStreak,
                    clearedDateKey = todayKey
                )
                nextDailyLastDate = updatedDate
                nextDailyStreak = updatedStreak
                val prevDailyBest = nextDailyScores[todayKey] ?: 0
                nextDailyScores[todayKey] = maxOf(prevDailyBest, result.state.score)
            } else {
                val cityId = result.state.destination.id
                val prevBest = nextBestScores[cityId] ?: 0
                nextBestScores[cityId] = maxOf(prevBest, result.state.score)
                val nextCity = DestinationCatalog.nextAfter(cityId)
                if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_IDS) {
                    nextUnlocked.add(nextCity.id)
                }
                nextDraftOffer = draftEngine.createOffer(
                    clearedCity = result.state.destination,
                    equippedRelicIds = current.expeditionRelicIds,
                    rng = SeededRandom(result.state.rngState)
                )
            }
        }

        val nextStats = if (event != null) {
            current.stats.recordPlacement(
                placedTiles = event.placedCells.size,
                linesCleared = event.linesCleared,
                pointsAwarded = event.pointsAwarded,
                streakAfter = event.streakAfter,
                relicTriggersCount = event.relicTriggers.size,
                newCityScore = result.state.score,
                cityCleared = event.cityCleared,
                isDailyMode = current.isDailyMode,
                dailyStreakAfter = nextDailyStreak
            )
        } else {
            current.stats
        }

        val applyState: (GameUiState) -> GameUiState = {
            it.copy(
                gameState = result.state,
                preview = null,
                lastPopupText = popupText,
                lastSecondaryCallout = secondaryCallout,
                lastRelicTriggers = event?.relicTriggers ?: emptyList(),
                lastPopupId = popupCounter.incrementAndGet(),
                unlockedCityIds = nextUnlocked,
                clearedCityBestScores = nextBestScores,
                activeDraftOffer = nextDraftOffer,
                dailyStreak = nextDailyStreak,
                lastDailyClearedDateKey = nextDailyLastDate,
                dailyBestScores = nextDailyScores,
                stats = nextStats
            )
        }
        updateAndPersist(applyState)
    }

    fun pickDraftRelic(relicId: String) {
        val current = _uiState.value
        val offer = current.activeDraftOffer ?: return
        if (current.expeditionRelicIds.size < RelicDraftEngine.MAX_EQUIPPED_RELICS) {
            val updated = draftEngine.equipRelic(current.expeditionRelicIds, relicId)
            sound?.onPiecePlaced(3)
            advanceAfterDraft(offer, updated)
        } else {
            sound?.onPiecePickup()
            _uiState.update { it.copy(pendingReplaceRelicId = relicId) }
        }
    }

    fun confirmReplaceSlot(slotIndex: Int) {
        val current = _uiState.value
        val offer = current.activeDraftOffer ?: return
        val newRelicId = current.pendingReplaceRelicId ?: return
        val updated = draftEngine.equipRelic(current.expeditionRelicIds, newRelicId, replaceSlotIndex = slotIndex)
        sound?.onPiecePlaced(3)
        advanceAfterDraft(offer, updated)
    }

    fun cancelReplaceSlot() {
        _uiState.update { it.copy(pendingReplaceRelicId = null) }
    }

    fun rerollDraft() {
        val current = _uiState.value
        val offer = current.activeDraftOffer ?: return
        if (offer.rerollsRemaining <= 0) return
        val rng = SeededRandom(current.gameState.rngState + popupCounter.incrementAndGet())
        val rerolled = draftEngine.rerollOffer(offer, current.expeditionRelicIds, rng)
        sound?.onPieceRotate()
        updateAndPersist {
            it.copy(activeDraftOffer = rerolled, pendingReplaceRelicId = null)
        }
    }

    fun skipDraft() {
        val current = _uiState.value
        val offer = current.activeDraftOffer ?: return
        sound?.onPiecePickup()
        advanceAfterDraft(offer, current.expeditionRelicIds)
    }

    private fun advanceAfterDraft(offer: RelicDraftOffer, updatedRelics: List<String>) {
        val nextCity = offer.nextCity
        if (nextCity != null && nextCity.id in DestinationCatalog.PLAYABLE_IDS) {
            flyToCity(nextCity.id, relicsOverride = updatedRelics)
        } else {
            music?.setLocation("menu", inGameplay = false)
            updateAndPersist {
                it.copy(
                    expeditionRelicIds = updatedRelics,
                    activeDraftOffer = null,
                    pendingReplaceRelicId = null,
                    isExitConfirmOpen = false,
                    selectedMapCityId = DestinationCatalog.NEW_YORK.id,
                    selectedMapFilter = MapTierFilter.AMERICA,
                    currentScreen = AppScreen.MAP
                )
            }
        }
    }

    fun undo() {
        val current = _uiState.value
        if (!current.gameState.canUndo) return
        val next = engine.undo(current.gameState)
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
        updateAndPersist {
            it.copy(
                gameState = next,
                preview = null,
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList()
            )
        }
    }

    fun swapTray() {
        val current = _uiState.value
        if (!current.gameState.canSwap) return
        val next = engine.swapTray(current.gameState)
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
        updateAndPersist {
            it.copy(gameState = next, preview = null)
        }
    }

    fun rotateTrayPiece(index: Int) {
        val current = _uiState.value
        if (current.gameState.status != GameStatus.PLAYING) return
        if (current.gameState.tray.getOrNull(index)?.isPlaced != false) return

        val next = engine.rotateTrayPiece(current.gameState, index)
        haptics?.onPiecePickup()
        sound?.onPieceRotate()
        updateAndPersist {
            it.copy(gameState = next, preview = null)
        }
    }

    fun requestReviveCenterBlast() {
        val current = _uiState.value
        if (!current.gameState.canRevive) return
        if (!current.isMonetizationEnabled || current.hasWorldPass) {
            reviveCenterBlast()
            return
        }
        if (current.rewardedAdState is RewardedAdState.Showing) return
        viewModelScope.launch {
            when (rewardedAds.showReviveRewardedAd()) {
                RewardedAdOutcome.RewardEarned -> reviveCenterBlast()
                RewardedAdOutcome.Dismissed, is RewardedAdOutcome.Failed -> Unit
            }
        }
    }

    fun dismissActiveRewardedAd() {
        rewardedAds.dismissActiveAd()
    }

    fun purchaseWorldPass() {
        if (!BuildConfig.ENABLE_MONETIZATION) return
        if (_uiState.value.hasWorldPass || _uiState.value.billingInProgress) return
        viewModelScope.launch {
            when (billing.purchaseWorldPass()) {
                BillingPurchaseResult.Purchased, BillingPurchaseResult.AlreadyOwned -> {
                    haptics?.onCityCleared()
                    sound?.onCityCleared()
                    updateAndPersist { it.copy(hasWorldPass = true) }
                }
                BillingPurchaseResult.Cancelled, is BillingPurchaseResult.Error -> Unit
            }
        }
    }

    fun restorePurchases() {
        if (!BuildConfig.ENABLE_MONETIZATION) return
        if (_uiState.value.billingInProgress) return
        viewModelScope.launch {
            val restored = billing.restorePurchases()
            if (restored) {
                sound?.onPiecePlaced(2)
                updateAndPersist { it.copy(hasWorldPass = true) }
            }
        }
    }

    fun reviveCenterBlast() {
        val current = _uiState.value
        if (!current.gameState.canRevive) return
        val next = engine.reviveCenterBlast(current.gameState)
        haptics?.onLineCleared(3)
        sound?.onLineCleared(lines = 3, streak = 1)
        updateAndPersist {
            it.copy(
                gameState = next,
                preview = null,
                lastPopupText = "4×4 BLAST!",
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList(),
                lastPopupId = popupCounter.incrementAndGet()
            )
        }
    }

    fun restartCity() {
        val current = _uiState.value
        val dailySpec = current.activeDailySpec
        if (current.isDailyMode && dailySpec != null) {
            val fresh = engine.newGame(
                destination = dailySpec.destination,
                seed = dailySpec.seed,
                initialRelics = dailySpec.loadoutRelicIds
            )
            _uiState.update {
                it.copy(
                    gameState = fresh,
                    preview = null,
                    isPaused = false,
                    isSettingsOpen = false,
                    showCityBriefing = true,
                    lastPopupText = null,
                    lastSecondaryCallout = null,
                    lastRelicTriggers = emptyList()
                )
            }
            return
        }
        runCounter += 1L
        val fresh = engine.newGame(
            destination = current.gameState.destination,
            seed = runCounter,
            initialRelics = current.expeditionRelicIds
        )
        updateAndPersist {
            it.copy(
                gameState = fresh,
                preview = null,
                isPaused = false,
                isSettingsOpen = false,
                showCityBriefing = true,
                lastPopupText = null,
                lastSecondaryCallout = null,
                lastRelicTriggers = emptyList(),
                activeDraftOffer = null,
                pendingReplaceRelicId = null
            )
        }
    }

    fun dismissCityBriefing() {
        sound?.onPiecePickup()
        _uiState.update { it.copy(showCityBriefing = false) }
    }

    fun openCityBriefing() {
        _uiState.update { it.copy(showCityBriefing = true, isPaused = false, isSettingsOpen = false, isExitConfirmOpen = false) }
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused, isSettingsOpen = false, isStatsOpen = false, isExitConfirmOpen = false) }
    }

    fun setSettingsOpen(open: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = open, isPaused = false, isStatsOpen = false, isExitConfirmOpen = false) }
    }

    fun setStatsOpen(open: Boolean) {
        if (open) sound?.onPiecePickup()
        _uiState.update { it.copy(isStatsOpen = open, isSettingsOpen = false, isPaused = false, isExitConfirmOpen = false) }
    }

    fun setExitConfirmOpen(open: Boolean) {
        _uiState.update { it.copy(isExitConfirmOpen = open, isPaused = false, isSettingsOpen = false, isStatsOpen = false) }
    }

    fun confirmExitToHome() {
        music?.setLocation("menu", inGameplay = false)
        _uiState.update { state ->
            state.copy(
                gameState = if (state.isDailyMode && state.savedExpeditionGameState != null) {
                    state.savedExpeditionGameState
                } else {
                    state.gameState
                },
                isDailyMode = false,
                activeDailySpec = null,
                savedExpeditionGameState = null,
                currentScreen = AppScreen.HOME,
                isPaused = false,
                isSettingsOpen = false,
                isExitConfirmOpen = false,
                showCityBriefing = false
            )
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        music?.setAppForeground(inForeground)
    }

    fun toggleMusic() {
        val next = !_uiState.value.musicEnabled
        music?.enabled = next
        updateAndPersist { it.copy(musicEnabled = next) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        sound?.enabled = next
        updateAndPersist { it.copy(soundEnabled = next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        haptics?.enabled = next
        updateAndPersist { it.copy(hapticsEnabled = next) }
    }


    override fun onCleared() {
        music?.release()
        sound?.release()
        super.onCleared()
    }
}
