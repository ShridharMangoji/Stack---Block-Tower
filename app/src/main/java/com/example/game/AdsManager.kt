package com.example.game

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Centralized Google AdMob configuration.
 * Debug builds automatically use Google's official test ad unit IDs.
 * Release builds use the configured production unit IDs for com.minutetoplay.stack_blocktower.
 */
object AdConfig {
    const val APP_ID = "ca-app-pub-6160291948538914~4479504624"

    const val PROD_BANNER = "ca-app-pub-6160291948538914/2009932575"
    const val PROD_APP_OPEN = "ca-app-pub-6160291948538914/9696850904"
    const val PROD_INTERSTITIAL = "ca-app-pub-6160291948538914/6133010418"
    const val PROD_REWARDED_INTERSTITIAL = "ca-app-pub-6160291948538914/7254520390"
    const val PROD_REWARDED = "ca-app-pub-6160291948538914/4287932931"

    // Official Google AdMob test unit IDs for safe development & QA
    const val TEST_BANNER = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
    const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_REWARDED_INTERSTITIAL = "ca-app-pub-3940256099942544/5354046379"
    const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"

    fun bannerUnitId(isDebug: Boolean = BuildConfig.DEBUG): String =
        if (isDebug) TEST_BANNER else PROD_BANNER

    fun appOpenUnitId(isDebug: Boolean = BuildConfig.DEBUG): String =
        if (isDebug) TEST_APP_OPEN else PROD_APP_OPEN

    fun interstitialUnitId(isDebug: Boolean = BuildConfig.DEBUG): String =
        if (isDebug) TEST_INTERSTITIAL else PROD_INTERSTITIAL

    fun rewardedInterstitialUnitId(isDebug: Boolean = BuildConfig.DEBUG): String =
        if (isDebug) TEST_REWARDED_INTERSTITIAL else PROD_REWARDED_INTERSTITIAL

    fun rewardedUnitId(isDebug: Boolean = BuildConfig.DEBUG): String =
        if (isDebug) TEST_REWARDED else PROD_REWARDED

    const val INTERSTITIAL_MIN_GAMES = 3
    const val INTERSTITIAL_COOLDOWN_MS = 90_000L
    const val APP_OPEN_EXPIRY_MS = 4 * 60 * 60 * 1000L
}

data class AdSdkStatus(
    val sdkInitialized: Boolean = false,
    val canRequestAds: Boolean = false,
    val privacyOptionsRequired: Boolean = false,
    val appOpenReady: Boolean = false,
    val interstitialReady: Boolean = false,
    val rewardedReady: Boolean = false,
    val rewardedInterstitialReady: Boolean = false,
    val lastError: String? = null,
)

/**
 * Pure frequency-capping policy helper for interstitial ads so it can be unit tested cleanly.
 */
class InterstitialFrequencyPolicy(
    private val minGamesBetweenAds: Int = AdConfig.INTERSTITIAL_MIN_GAMES,
    private val cooldownMs: Long = AdConfig.INTERSTITIAL_COOLDOWN_MS,
) {
    private var gamesSinceLastShown = 0
    private var lastShownAtMs = 0L

    fun recordSessionEnded(): Int {
        gamesSinceLastShown++
        return gamesSinceLastShown
    }

    fun shouldShow(nowMs: Long): Boolean {
        val enoughGames = gamesSinceLastShown >= minGamesBetweenAds
        val cooledDown = lastShownAtMs == 0L || (nowMs - lastShownAtMs) >= cooldownMs
        return enoughGames && cooledDown
    }

    fun markShown(nowMs: Long) {
        gamesSinceLastShown = 0
        lastShownAtMs = nowMs
    }
}

class AdsManager(private val appContext: Context) {
    private val tag = "StackAdsManager"
    private val mobileAdsInitialized = AtomicBoolean(false)
    private val frequencyPolicy = InterstitialFrequencyPolicy()

    private val _status = MutableStateFlow(AdSdkStatus())
    val status: StateFlow<AdSdkStatus> = _status.asStateFlow()

    private var consentInformation: ConsentInformation? = null

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs: Long = 0L
    private var isLoadingAppOpen = false

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewardedInterstitial = false

    private var isShowingFullScreenAd = false

    fun activeModeLabel(): String = if (BuildConfig.DEBUG) "AdMob Test Ads" else "AdMob Live"

    /**
     * Requests Google UMP consent information, shows the consent form if required,
     * and initializes MobileAds once consent permits requesting ads.
     */
    fun initializeWithConsent(activity: Activity) {
        try {
            val info = UserMessagingPlatform.getConsentInformation(activity)
            consentInformation = info
            val params = ConsentRequestParameters.Builder().build()

            info.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(tag, "UMP form error: ${formError.message}")
                        }
                        syncConsentAndInit(info)
                    }
                },
                { requestError ->
                    Log.w(tag, "UMP consent update failed: ${requestError.message}")
                    syncConsentAndInit(info)
                },
            )

            // Also initialize immediately if previous consent already allows requests
            if (info.canRequestAds()) {
                syncConsentAndInit(info)
            }
        } catch (t: Throwable) {
            Log.w(tag, "UMP initialization skipped: ${t.message}")
            _status.update { it.copy(canRequestAds = false, lastError = t.message) }
        }
    }

    private fun syncConsentAndInit(info: ConsentInformation) {
        val canRequest = info.canRequestAds()
        val privacyRequired =
            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        _status.update {
            it.copy(
                canRequestAds = canRequest,
                privacyOptionsRequired = privacyRequired,
            )
        }
        if (canRequest) {
            initializeMobileAds()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit = {}) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    Log.w(tag, "Privacy options form error: ${formError.message}")
                }
                consentInformation?.let { syncConsentAndInit(it) }
                onDismissed()
            }
        } catch (t: Throwable) {
            Log.w(tag, "Failed to open privacy options form: ${t.message}")
            onDismissed()
        }
    }

    private fun initializeMobileAds() {
        if (!mobileAdsInitialized.compareAndSet(false, true)) return
        try {
            MobileAds.initialize(appContext) {
                Log.d(tag, "MobileAds initialized (${activeModeLabel()})")
                _status.update { it.copy(sdkInitialized = true, lastError = null) }
                preloadAllFormats()
            }
        } catch (t: Throwable) {
            mobileAdsInitialized.set(false)
            Log.e(tag, "MobileAds initialization failed: ${t.message}")
            _status.update { it.copy(sdkInitialized = false, lastError = t.message) }
        }
    }

    fun preloadAllFormats() {
        if (!_status.value.canRequestAds) return
        loadAppOpenAd()
        loadInterstitialAd()
        loadRewardedAd()
        loadRewardedInterstitialAd()
    }

    fun recordSessionEnded() {
        frequencyPolicy.recordSessionEnded()
    }

    // -------------------------------------------------------------------------
    // App Open Ad
    // -------------------------------------------------------------------------
    fun loadAppOpenAd() {
        if (!_status.value.canRequestAds || isLoadingAppOpen || isAppOpenAdValid()) return
        isLoadingAppOpen = true
        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            appContext,
            AdConfig.appOpenUnitId(),
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    appOpenLoadTimeMs = System.currentTimeMillis()
                    isLoadingAppOpen = false
                    _status.update { it.copy(appOpenReady = true, lastError = null) }
                    Log.d(tag, "AppOpenAd loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    appOpenAd = null
                    isLoadingAppOpen = false
                    _status.update { it.copy(appOpenReady = false, lastError = error.message) }
                    Log.w(tag, "AppOpenAd failed: ${error.message}")
                }
            },
        )
    }

    private fun isAppOpenAdValid(): Boolean {
        val ad = appOpenAd ?: return false
        val ageMs = System.currentTimeMillis() - appOpenLoadTimeMs
        return ageMs < AdConfig.APP_OPEN_EXPIRY_MS && ad != null
    }

    fun showAppOpenAdIfAvailable(activity: Activity, onComplete: () -> Unit = {}) {
        if (isShowingFullScreenAd || !isAppOpenAdValid()) {
            loadAppOpenAd()
            onComplete()
            return
        }
        val ad = appOpenAd ?: run {
            onComplete()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullScreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(appOpenReady = false) }
                loadAppOpenAd()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(appOpenReady = false, lastError = error.message) }
                loadAppOpenAd()
                onComplete()
            }
        }
        ad.show(activity)
    }

    // -------------------------------------------------------------------------
    // Interstitial Ad (strictly frequency-capped, never during active gameplay)
    // -------------------------------------------------------------------------
    fun loadInterstitialAd() {
        if (!_status.value.canRequestAds || isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(
            appContext,
            AdConfig.interstitialUnitId(),
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                    _status.update { it.copy(interstitialReady = true, lastError = null) }
                    Log.d(tag, "InterstitialAd loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isLoadingInterstitial = false
                    _status.update { it.copy(interstitialReady = false, lastError = error.message) }
                    Log.w(tag, "InterstitialAd failed: ${error.message}")
                }
            },
        )
    }

    fun showInterstitialIfEligible(activity: Activity, onContinue: () -> Unit) {
        val now = System.currentTimeMillis()
        if (isShowingFullScreenAd || !frequencyPolicy.shouldShow(now)) {
            onContinue()
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitialAd()
            onContinue()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullScreenAd = true
                frequencyPolicy.markShown(System.currentTimeMillis())
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(interstitialReady = false) }
                loadInterstitialAd()
                onContinue()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(interstitialReady = false, lastError = error.message) }
                loadInterstitialAd()
                onContinue()
            }
        }
        ad.show(activity)
    }

    // -------------------------------------------------------------------------
    // Rewarded Ad (Revive & Shop +100 Coins)
    // -------------------------------------------------------------------------
    fun loadRewardedAd() {
        if (!_status.value.canRequestAds || isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        RewardedAd.load(
            appContext,
            AdConfig.rewardedUnitId(),
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoadingRewarded = false
                    _status.update { it.copy(rewardedReady = true, lastError = null) }
                    Log.d(tag, "RewardedAd loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isLoadingRewarded = false
                    _status.update { it.copy(rewardedReady = false, lastError = error.message) }
                    Log.w(tag, "RewardedAd failed: ${error.message}")
                }
            },
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        if (isShowingFullScreenAd) {
            onUnavailable("An ad is already open.")
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            loadRewardedAd()
            onUnavailable("Ad is loading. Please try again in a moment.")
            return
        }
        var rewardEarned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullScreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(rewardedReady = false) }
                loadRewardedAd()
                if (rewardEarned) {
                    onUserEarnedReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(rewardedReady = false, lastError = error.message) }
                loadRewardedAd()
                onUnavailable("Unable to show ad right now. Please try again.")
            }
        }
        ad.show(activity) { _ ->
            rewardEarned = true
        }
    }

    // -------------------------------------------------------------------------
    // Rewarded Interstitial Ad (Game Over Bonus Coins with RewardedAd fallback)
    // -------------------------------------------------------------------------
    fun loadRewardedInterstitialAd() {
        if (!_status.value.canRequestAds || isLoadingRewardedInterstitial || rewardedInterstitialAd != null) return
        isLoadingRewardedInterstitial = true
        RewardedInterstitialAd.load(
            appContext,
            AdConfig.rewardedInterstitialUnitId(),
            AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    isLoadingRewardedInterstitial = false
                    _status.update { it.copy(rewardedInterstitialReady = true, lastError = null) }
                    Log.d(tag, "RewardedInterstitialAd loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    isLoadingRewardedInterstitial = false
                    _status.update { it.copy(rewardedInterstitialReady = false, lastError = error.message) }
                    Log.w(tag, "RewardedInterstitialAd failed: ${error.message}")
                }
            },
        )
    }

    fun showRewardedInterstitialOrFallback(
        activity: Activity,
        onUserEarnedReward: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        if (isShowingFullScreenAd) {
            onUnavailable("An ad is already open.")
            return
        }
        val ad = rewardedInterstitialAd
        if (ad == null) {
            loadRewardedInterstitialAd()
            // Seamless fallback to standard RewardedAd if loaded
            if (rewardedAd != null) {
                showRewardedAd(activity, onUserEarnedReward, onUnavailable)
            } else {
                onUnavailable("Bonus ad is loading. Please try again in a moment.")
            }
            return
        }
        var rewardEarned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullScreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(rewardedInterstitialReady = false) }
                loadRewardedInterstitialAd()
                if (rewardEarned) {
                    onUserEarnedReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                isShowingFullScreenAd = false
                _status.update { it.copy(rewardedInterstitialReady = false, lastError = error.message) }
                loadRewardedInterstitialAd()
                onUnavailable("Unable to show bonus ad right now.")
            }
        }
        ad.show(activity) { _ ->
            rewardEarned = true
        }
    }
}
