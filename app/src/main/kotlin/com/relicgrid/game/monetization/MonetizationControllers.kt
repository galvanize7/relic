package com.relicgrid.game.monetization

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Official Google AdMob test IDs and Google Play Billing product identifiers.
 * Replace [ADMOB_REWARDED_REVIVE_AD_UNIT_ID] with your production Play Console / AdMob ID
 * before uploading a signed production release to Google Play.
 */
object MonetizationConfig {
    /** Official Google AdMob sample App ID (safe for debug/testing). */
    const val ADMOB_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"

    /** Official Google AdMob Rewarded Ad test unit ID. */
    const val ADMOB_REWARDED_REVIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    /** One-time non-consumable Google Play Billing SKU for removing optional ads. */
    const val PRODUCT_WORLD_PASS = "atlas_grid_world_pass"

    /** Fallback formatted price displayed when Play Billing storefront is offline or in test mode. */
    const val DEFAULT_WORLD_PASS_PRICE = "$2.99"
}

sealed interface RewardedAdState {
    data object Ready : RewardedAdState
    data class Showing(
        val adUnitId: String,
        val remainingSeconds: Int,
        val totalSeconds: Int
    ) : RewardedAdState
    data object Unavailable : RewardedAdState
}

sealed interface RewardedAdOutcome {
    data object RewardEarned : RewardedAdOutcome
    data object Dismissed : RewardedAdOutcome
    data class Failed(val reason: String) : RewardedAdOutcome
}

/**
 * Clean abstraction for opt-in Rewarded Ads (e.g. 4x4 Center Blast revive on Out of Moves).
 * Zero banner ads, zero forced interstitials.
 */
interface RewardedAdController {
    val adState: StateFlow<RewardedAdState>
    val isTestMode: Boolean
    fun preload()
    suspend fun showReviveRewardedAd(): RewardedAdOutcome
    fun dismissActiveAd()
}

/**
 * Interactive test-mode Rewarded Ad controller using official Google AdMob test unit IDs.
 * Lets developers & testers validate the complete rewarded-revive UX offline without
 * pulling closed-source ad network binaries into local debug builds.
 */
class TestRewardedAdController(
    private val adUnitId: String = MonetizationConfig.ADMOB_REWARDED_REVIVE_AD_UNIT_ID,
    private val durationSeconds: Int = 3,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) : RewardedAdController {

    private val _adState = MutableStateFlow<RewardedAdState>(RewardedAdState.Ready)
    override val adState: StateFlow<RewardedAdState> = _adState.asStateFlow()
    override val isTestMode: Boolean = true

    private var activeDeferred: CompletableDeferred<RewardedAdOutcome>? = null
    private var timerJob: Job? = null

    override fun preload() {
        if (_adState.value is RewardedAdState.Unavailable) {
            _adState.value = RewardedAdState.Ready
        }
    }

    override suspend fun showReviveRewardedAd(): RewardedAdOutcome {
        activeDeferred?.cancel()
        timerJob?.cancel()

        val deferred = CompletableDeferred<RewardedAdOutcome>()
        activeDeferred = deferred

        timerJob = scope.launch {
            for (sec in durationSeconds downTo 1) {
                _adState.value = RewardedAdState.Showing(
                    adUnitId = adUnitId,
                    remainingSeconds = sec,
                    totalSeconds = durationSeconds
                )
                delay(1.seconds)
            }
            _adState.value = RewardedAdState.Ready
            if (!deferred.isCompleted) {
                deferred.complete(RewardedAdOutcome.RewardEarned)
            }
        }

        return try {
            deferred.await()
        } finally {
            if (_adState.value is RewardedAdState.Showing) {
                _adState.value = RewardedAdState.Ready
            }
            if (activeDeferred === deferred) {
                activeDeferred = null
            }
        }
    }

    override fun dismissActiveAd() {
        timerJob?.cancel()
        timerJob = null
        _adState.value = RewardedAdState.Ready
        activeDeferred?.let { deferred ->
            if (!deferred.isCompleted) {
                deferred.complete(RewardedAdOutcome.Dismissed)
            }
        }
        activeDeferred = null
    }
}

sealed interface BillingPurchaseResult {
    data object Purchased : BillingPurchaseResult
    data object AlreadyOwned : BillingPurchaseResult
    data object Cancelled : BillingPurchaseResult
    data class Error(val message: String) : BillingPurchaseResult
}

/**
 * Clean abstraction for Google Play Billing one-time "World Pass" (Remove Ads) purchase.
 */
interface BillingController {
    val worldPassOwned: StateFlow<Boolean>
    val worldPassPriceLabel: StateFlow<String>
    val purchaseInProgress: StateFlow<Boolean>
    val isTestMode: Boolean
    fun syncFromSaved(owned: Boolean)
    suspend fun purchaseWorldPass(): BillingPurchaseResult
    suspend fun restorePurchases(): Boolean
}

/**
 * Local test-mode Play Billing controller matching Google Play Billing SKU semantics.
 * Swap with a Play Billing Library implementation behind [BillingController] at store launch.
 */
class TestBillingController(
    initialOwned: Boolean = false,
    priceLabel: String = MonetizationConfig.DEFAULT_WORLD_PASS_PRICE
) : BillingController {

    private val _worldPassOwned = MutableStateFlow(initialOwned)
    override val worldPassOwned: StateFlow<Boolean> = _worldPassOwned.asStateFlow()

    private val _worldPassPriceLabel = MutableStateFlow(priceLabel)
    override val worldPassPriceLabel: StateFlow<String> = _worldPassPriceLabel.asStateFlow()

    private val _purchaseInProgress = MutableStateFlow(false)
    override val purchaseInProgress: StateFlow<Boolean> = _purchaseInProgress.asStateFlow()

    override val isTestMode: Boolean = true

    override fun syncFromSaved(owned: Boolean) {
        if (owned) {
            _worldPassOwned.value = true
        }
    }

    override suspend fun purchaseWorldPass(): BillingPurchaseResult {
        if (_worldPassOwned.value) return BillingPurchaseResult.AlreadyOwned
        _purchaseInProgress.value = true
        return try {
            delay(450.milliseconds)
            _worldPassOwned.value = true
            BillingPurchaseResult.Purchased
        } finally {
            _purchaseInProgress.value = false
        }
    }

    override suspend fun restorePurchases(): Boolean {
        _purchaseInProgress.value = true
        return try {
            delay(300.milliseconds)
            _worldPassOwned.value
        } finally {
            _purchaseInProgress.value = false
        }
    }
}
