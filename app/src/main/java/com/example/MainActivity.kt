package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppScreen
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.ui.MainViewModel
import com.example.ui.components.AdMobBannerSlot
import com.example.ui.screens.DailyRewardsDialog
import com.example.ui.screens.EndlessModeScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.StackBlockTowerTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var wentToBackground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.initializeAds(this)
        setContent {
            StackBlockTowerTheme {
                StackBlockTowerApp(viewModel = viewModel)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        wentToBackground = true
    }

    override fun onStart() {
        super.onStart()
        if (wentToBackground) {
            wentToBackground = false
            viewModel.onAppForegrounded(this)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun StackBlockTowerApp(
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val adStatus by viewModel.adStatus.collectAsStateWithLifecycle()
    val frame by viewModel.gameFrame.collectAsStateWithLifecycle()
    val records by viewModel.topRecords.collectAsStateWithLifecycle()
    val levelProgress by viewModel.levelProgressMap.collectAsStateWithLifecycle()

    val activeTheme = GameCatalog.themeSpec(ui.equippedTheme)

    val showBannerOnCurrentScreen = when (ui.screen) {
        AppScreen.MAIN_MENU,
        AppScreen.LEVELS,
        AppScreen.SHOP,
        AppScreen.SETTINGS,
        AppScreen.LEADERBOARD,
        -> true
        else -> false
    }

    LaunchedEffect(ui.toastMessage) {
        ui.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    LaunchedEffect(ui.screen, frame.isPaused) {
        if (ui.screen == AppScreen.GAMEPLAY) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { nanos ->
                    if (lastNanos != 0L) {
                        val dt = (nanos - lastNanos) / 1_000_000_000f
                        viewModel.stepSimulation(dt)
                    }
                    lastNanos = nanos
                }
            }
        }
    }

    BackHandler(
        enabled = (ui.screen != AppScreen.MAIN_MENU && ui.screen != AppScreen.SPLASH) ||
            ui.showDailyRewardsDialog
    ) {
        viewModel.handleBackPress()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (ui.screen) {
                AppScreen.SPLASH -> SplashScreen(
                    theme = activeTheme,
                    skinId = ui.equippedSkin,
                    quality = ui.settings.graphicsQuality,
                    onContinue = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )

                AppScreen.MAIN_MENU -> MainMenuScreen(
                    theme = activeTheme,
                    skinId = ui.equippedSkin,
                    quality = ui.settings.graphicsQuality,
                    coins = ui.coins,
                    bestScore = ui.bestScore,
                    dailyRewardAvailable = ui.canClaimDailyToday,
                    onPlayClassic = { viewModel.startClassicGame() },
                    onOpenEndless = { viewModel.navigateTo(AppScreen.ENDLESS_INTRO) },
                    onOpenLevels = { viewModel.navigateTo(AppScreen.LEVELS) },
                    onOpenShop = { viewModel.navigateTo(AppScreen.SHOP) },
                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    onOpenLeaderboard = { viewModel.navigateTo(AppScreen.LEADERBOARD) },
                    onOpenDailyRewards = { viewModel.openDailyRewards() },
                )

                AppScreen.GAMEPLAY -> GameplayScreen(
                    frame = frame,
                    bestScore = if (frame.mode == GameMode.ENDLESS) ui.endlessBest else ui.bestScore,
                    theme = activeTheme,
                    quality = ui.settings.graphicsQuality,
                    effectId = ui.equippedEffect,
                    settings = ui.settings,
                    onTapDrop = { viewModel.onTapDrop() },
                    onPause = { viewModel.togglePause(true) },
                    onResume = { viewModel.togglePause(false) },
                    onRestart = { viewModel.retryCurrentMode() },
                    onHome = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                    onToggleMusic = { viewModel.updateSettings(ui.settings.copy(musicEnabled = it)) },
                    onToggleSfx = { viewModel.updateSettings(ui.settings.copy(sfxEnabled = it)) },
                )

                AppScreen.GAME_OVER -> GameOverScreen(
                    frame = frame,
                    bestScore = if (frame.mode == GameMode.ENDLESS) ui.endlessBest else ui.bestScore,
                    skinId = ui.equippedSkin,
                    onRetry = { viewModel.retryWithInterstitial(activity) },
                    onNextLevel = { viewModel.nextLevelWithInterstitial(activity) },
                    onHome = { viewModel.goHomeWithInterstitial(activity) },
                    onShare = {
                        val shareIntent = viewModel.createShareIntent()
                        context.startActivity(Intent.createChooser(shareIntent, "Share your score"))
                    },
                    onWatchAdRevive = { viewModel.watchRewardedAdForRevive(activity) },
                    onWatchAdBonusCoins = { viewModel.watchRewardedInterstitialForCoins(activity) },
                )

                AppScreen.LEVELS -> LevelSelectionScreen(
                    unlockedLevelsCount = ui.unlockedLevelsCount,
                    progressMap = levelProgress,
                    onSelectLevel = { level -> viewModel.startLevelGame(level) },
                    onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )

                AppScreen.SHOP -> ShopScreen(
                    coins = ui.coins,
                    unlockedLevelsCount = ui.unlockedLevelsCount,
                    ownedItems = ui.ownedItems,
                    equippedSkin = ui.equippedSkin,
                    equippedTheme = ui.equippedTheme,
                    equippedEffect = ui.equippedEffect,
                    onPurchaseItem = { viewModel.purchaseItem(it) },
                    onEquipItem = { viewModel.equipItem(it) },
                    onWatchAdCoins = { viewModel.watchRewardedAdForCoins(activity) },
                    onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    settings = ui.settings,
                    adModeLabel = ui.adModeLabel,
                    privacyOptionsRequired = adStatus.privacyOptionsRequired,
                    onOpenAdPrivacy = {
                        if (activity != null) viewModel.openAdPrivacyOptions(activity)
                    },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onResetData = { viewModel.resetAllData() },
                    onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )

                AppScreen.ENDLESS_INTRO -> EndlessModeScreen(
                    skinId = ui.equippedSkin,
                    endlessBest = ui.endlessBest,
                    quality = ui.settings.graphicsQuality,
                    onPlayEndless = { viewModel.startEndlessGame() },
                    onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )

                AppScreen.LEADERBOARD -> LeaderboardScreen(
                    bestClassic = ui.bestScore,
                    bestEndless = ui.endlessBest,
                    records = records,
                    onBack = { viewModel.navigateTo(AppScreen.MAIN_MENU) },
                )
            }

            if (ui.showDailyRewardsDialog) {
                DailyRewardsDialog(
                    currentStreakDay = ui.dailyStreakDay,
                    nextDayToClaim = ui.nextDailyDay,
                    canClaimToday = ui.canClaimDailyToday,
                    onClaim = { viewModel.claimDailyReward() },
                    onDismiss = { viewModel.closeDailyRewards() },
                )
            }
        }

        // Anchored Adaptive Banner Ad strictly on non-gameplay screens
        if (showBannerOnCurrentScreen) {
            AdMobBannerSlot(canRequestAds = adStatus.canRequestAds)
        }
    }
}
