package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.GameRecordEntity
import com.example.data.local.GameRepository
import com.example.data.local.LevelProgressEntity
import com.example.data.local.SaveManager
import com.example.data.model.AppScreen
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.GameSettings
import com.example.data.model.LevelConfig
import com.example.data.model.ShopCategory
import com.example.data.model.ShopItem
import com.example.game.AdSdkStatus
import com.example.game.AdsManager
import com.example.game.ArcadeAudioManager
import com.example.game.GameFrameState
import com.example.game.StackEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val screen: AppScreen = AppScreen.SPLASH,
    val coins: Int = 250,
    val bestScore: Int = 0,
    val endlessBest: Int = 0,
    val unlockedLevelsCount: Int = 1,
    val ownedItems: Set<String> = setOf("classic_pop", "sky_city", "sparkles"),
    val equippedSkin: String = "classic_pop",
    val equippedTheme: String = "sky_city",
    val equippedEffect: String = "sparkles",
    val settings: GameSettings = GameSettings(),
    val dailyStreakDay: Int = 0,
    val lastClaimDate: String = "",
    val canClaimDailyToday: Boolean = true,
    val nextDailyDay: Int = 1,
    val showDailyRewardsDialog: Boolean = false,
    val toastMessage: String? = null,
    val adModeLabel: String = "AdMob Test Ads",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val saveManager = SaveManager(application)
    private val db = AppDatabase.getInstance(application)
    private val repository = GameRepository(db.gameRecordDao(), db.levelProgressDao())
    private val engine = StackEngine()
    val audio = ArcadeAudioManager(application)
    val ads = AdsManager(application)

    private val _uiState = MutableStateFlow(loadInitialUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    val adStatus: StateFlow<AdSdkStatus> = ads.status

    private val _gameFrame = MutableStateFlow(engine.createInitialState(GameMode.CLASSIC, "classic_pop"))
    val gameFrame: StateFlow<GameFrameState> = _gameFrame.asStateFlow()

    val topRecords: StateFlow<List<GameRecordEntity>> = repository.topRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val levelProgressMap: StateFlow<Map<Int, LevelProgressEntity>> = repository.allLevelProgress
        .map { list -> list.associateBy { it.levelNumber } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        val snapshot = saveManager.load()
        audio.musicEnabled = snapshot.settings.musicEnabled
        audio.sfxEnabled = snapshot.settings.sfxEnabled
        audio.vibrationEnabled = snapshot.settings.vibrationEnabled
    }

    private fun loadInitialUiState(): AppUiState {
        val snap = saveManager.load()
        val canClaim = saveManager.canClaimDailyReward(snap.lastClaimDate)
        val nextDay = saveManager.nextDailyStreakDay(snap.dailyStreakDay, snap.lastClaimDate)
        return AppUiState(
            coins = snap.coins,
            bestScore = snap.bestScore,
            endlessBest = snap.endlessBest,
            unlockedLevelsCount = snap.unlockedLevelsCount,
            ownedItems = snap.ownedItems,
            equippedSkin = snap.equippedSkin,
            equippedTheme = snap.equippedTheme,
            equippedEffect = snap.equippedEffect,
            settings = snap.settings,
            dailyStreakDay = snap.dailyStreakDay,
            lastClaimDate = snap.lastClaimDate,
            canClaimDailyToday = canClaim,
            nextDailyDay = nextDay,
            adModeLabel = ads.activeModeLabel(),
        )
    }

    fun initializeAds(activity: Activity) {
        ads.initializeWithConsent(activity)
    }

    fun onAppForegrounded(activity: Activity) {
        // Never interrupt active gameplay with an App Open ad
        val screen = _uiState.value.screen
        if (screen != AppScreen.GAMEPLAY && screen != AppScreen.SPLASH) {
            ads.showAppOpenAdIfAvailable(activity)
        }
    }

    fun openAdPrivacyOptions(activity: Activity) {
        audio.playButtonClick()
        ads.showPrivacyOptionsForm(activity) {
            showToast("Privacy preferences updated")
        }
    }

    fun navigateTo(screen: AppScreen) {
        audio.playButtonClick()
        if (screen == AppScreen.MAIN_MENU) {
            audio.startMusicLoop()
        }
        _uiState.update { it.copy(screen = screen) }
    }

    fun handleBackPress(): Boolean {
        val current = _uiState.value
        if (current.showDailyRewardsDialog) {
            _uiState.update { it.copy(showDailyRewardsDialog = false) }
            return true
        }
        return when (current.screen) {
            AppScreen.SPLASH, AppScreen.MAIN_MENU -> false
            AppScreen.GAMEPLAY -> {
                if (!_gameFrame.value.isPaused) {
                    togglePause(true)
                } else {
                    navigateTo(AppScreen.MAIN_MENU)
                }
                true
            }
            else -> {
                navigateTo(AppScreen.MAIN_MENU)
                true
            }
        }
    }

    fun startClassicGame() {
        audio.playButtonClick()
        val skin = _uiState.value.equippedSkin
        _gameFrame.value = engine.createInitialState(GameMode.CLASSIC, skin)
        _uiState.update { it.copy(screen = AppScreen.GAMEPLAY) }
        audio.startMusicLoop()
    }

    fun startEndlessGame() {
        audio.playButtonClick()
        val skin = _uiState.value.equippedSkin
        _gameFrame.value = engine.createInitialState(GameMode.ENDLESS, skin)
        _uiState.update { it.copy(screen = AppScreen.GAMEPLAY) }
        audio.startMusicLoop()
    }

    fun startLevelGame(level: LevelConfig) {
        audio.playButtonClick()
        val skin = _uiState.value.equippedSkin
        _gameFrame.value = engine.createInitialState(GameMode.LEVEL, skin, level)
        _uiState.update { it.copy(screen = AppScreen.GAMEPLAY) }
        audio.startMusicLoop()
    }

    fun retryWithInterstitial(activity: Activity?) {
        if (activity != null) {
            ads.showInterstitialIfEligible(activity) { retryCurrentMode() }
        } else {
            retryCurrentMode()
        }
    }

    fun goHomeWithInterstitial(activity: Activity?) {
        if (activity != null) {
            ads.showInterstitialIfEligible(activity) { navigateTo(AppScreen.MAIN_MENU) }
        } else {
            navigateTo(AppScreen.MAIN_MENU)
        }
    }

    fun nextLevelWithInterstitial(activity: Activity?) {
        if (activity != null) {
            ads.showInterstitialIfEligible(activity) { startNextLevel() }
        } else {
            startNextLevel()
        }
    }

    fun retryCurrentMode() {
        val current = _gameFrame.value
        when (current.mode) {
            GameMode.CLASSIC -> startClassicGame()
            GameMode.ENDLESS -> startEndlessGame()
            GameMode.LEVEL -> {
                val level = current.activeLevel ?: GameCatalog.levels.first()
                startLevelGame(level)
            }
        }
    }

    fun startNextLevel() {
        val nextNum = ((_gameFrame.value.activeLevel?.levelNumber ?: 1) + 1).coerceAtMost(GameCatalog.levels.size)
        val nextLevel = GameCatalog.levels.find { it.levelNumber == nextNum } ?: GameCatalog.levels.first()
        startLevelGame(nextLevel)
    }

    fun stepSimulation(dt: Float) {
        if (_uiState.value.screen != AppScreen.GAMEPLAY) return
        _gameFrame.update { engine.step(it, dt) }
    }

    fun onTapDrop() {
        val currentUi = _uiState.value
        val (nextFrame, result) = engine.dropActiveBlock(_gameFrame.value, currentUi.equippedEffect)
        _gameFrame.value = nextFrame

        if (!result.landed) {
            audio.playGameOver()
            persistSessionOutcome(nextFrame)
            viewModelScope.launch {
                delay(520)
                if (_gameFrame.value.isGameOver && _uiState.value.screen == AppScreen.GAMEPLAY) {
                    _uiState.update { it.copy(screen = AppScreen.GAME_OVER) }
                }
            }
            return
        }

        if (result.perfect) {
            audio.playPerfectStack(result.combo)
        } else {
            audio.playBlockPlace(result.combo)
            audio.playSliceFall()
        }

        if (result.coinsAwarded > 0) {
            addCoins(result.coinsAwarded)
        }

        if (result.levelCompleted) {
            audio.playLevelComplete()
            persistSessionOutcome(nextFrame)
            viewModelScope.launch {
                delay(550)
                if (_gameFrame.value.isLevelComplete) {
                    _uiState.update { it.copy(screen = AppScreen.GAME_OVER) }
                }
            }
        }
    }

    private fun persistSessionOutcome(frame: GameFrameState) {
        val completionBonus = if (frame.blocksStacked > 0) (frame.blocksStacked / 2).coerceAtLeast(3) else 0
        if (completionBonus > 0 && !frame.isLevelComplete) {
            addCoins(completionBonus)
            _gameFrame.update { it.copy(coinsEarnedThisRun = it.coinsEarnedThisRun + completionBonus) }
        }

        val finalCoins = _gameFrame.value.coinsEarnedThisRun
        saveManager.incrementGamesPlayed()
        ads.recordSessionEnded()

        if (frame.score > _uiState.value.bestScore && frame.mode == GameMode.CLASSIC) {
            saveManager.saveBestScore(frame.score)
            _uiState.update { it.copy(bestScore = frame.score) }
        }
        if (frame.score > _uiState.value.endlessBest && frame.mode == GameMode.ENDLESS) {
            saveManager.saveEndlessBest(frame.score)
            _uiState.update { it.copy(endlessBest = frame.score) }
        }
        if (frame.mode == GameMode.LEVEL && frame.activeLevel != null && frame.isLevelComplete) {
            val lvl = frame.activeLevel.levelNumber
            val nextUnlock = (lvl + 1).coerceAtMost(GameCatalog.levels.size)
            saveManager.saveUnlockedLevelsCount(nextUnlock)
            _uiState.update {
                it.copy(unlockedLevelsCount = maxOf(it.unlockedLevelsCount, nextUnlock))
            }
            viewModelScope.launch {
                repository.saveLevelResult(lvl, frame.score, frame.starsEarned, true)
            }
        }

        if (frame.score > 0) {
            viewModelScope.launch {
                repository.saveGameRecord(
                    GameRecordEntity(
                        mode = frame.mode.name,
                        score = frame.score,
                        blocksStacked = frame.blocksStacked,
                        maxCombo = frame.maxCombo,
                        coinsEarned = finalCoins,
                        levelNumber = frame.activeLevel?.levelNumber ?: 0,
                    )
                )
            }
        }
    }

    fun togglePause(paused: Boolean) {
        audio.playButtonClick()
        _gameFrame.update { it.copy(isPaused = paused) }
    }

    fun addCoins(amount: Int) {
        _uiState.update { state ->
            val updated = (state.coins + amount).coerceAtLeast(0)
            saveManager.saveCoins(updated)
            state.copy(coins = updated)
        }
    }

    fun purchaseItem(item: ShopItem) {
        val state = _uiState.value
        if (state.ownedItems.contains(item.id)) {
            equipItem(item)
            return
        }
        if (state.coins < item.price) {
            showToast("Need ${item.price - state.coins} more coins")
            return
        }
        audio.playCoinCollect()
        val updatedCoins = state.coins - item.price
        val updatedOwned = state.ownedItems + item.id
        saveManager.saveCoins(updatedCoins)
        saveManager.saveOwnedItems(updatedOwned)
        _uiState.update { it.copy(coins = updatedCoins, ownedItems = updatedOwned) }
        equipItem(item)
        showToast("${item.name} unlocked!")
    }

    fun equipItem(item: ShopItem) {
        audio.playButtonClick()
        when (item.category) {
            ShopCategory.BLOCKS -> {
                saveManager.saveEquippedSkin(item.id)
                _uiState.update { it.copy(equippedSkin = item.id) }
            }
            ShopCategory.THEMES -> {
                saveManager.saveEquippedTheme(item.id)
                _uiState.update { it.copy(equippedTheme = item.id) }
            }
            ShopCategory.EFFECTS -> {
                saveManager.saveEquippedEffect(item.id)
                _uiState.update { it.copy(equippedEffect = item.id) }
            }
        }
    }

    fun updateSettings(newSettings: GameSettings) {
        audio.setMusicState(newSettings.musicEnabled)
        audio.sfxEnabled = newSettings.sfxEnabled
        audio.vibrationEnabled = newSettings.vibrationEnabled
        saveManager.saveSettings(newSettings)
        _uiState.update { it.copy(settings = newSettings) }
    }

    fun openDailyRewards() {
        audio.playButtonClick()
        val snap = saveManager.load()
        _uiState.update {
            it.copy(
                showDailyRewardsDialog = true,
                dailyStreakDay = snap.dailyStreakDay,
                lastClaimDate = snap.lastClaimDate,
                canClaimDailyToday = saveManager.canClaimDailyReward(snap.lastClaimDate),
                nextDailyDay = saveManager.nextDailyStreakDay(snap.dailyStreakDay, snap.lastClaimDate),
            )
        }
    }

    fun closeDailyRewards() {
        _uiState.update { it.copy(showDailyRewardsDialog = false) }
    }

    fun claimDailyReward() {
        val state = _uiState.value
        if (!state.canClaimDailyToday) return
        val day = state.nextDailyDay
        val coins = GameCatalog.dailyRewards.find { it.day == day }?.coins ?: 30
        saveManager.recordDailyClaim(day)
        addCoins(coins)
        audio.playCoinCollect()
        _uiState.update {
            it.copy(
                dailyStreakDay = day,
                lastClaimDate = saveManager.todayKey(),
                canClaimDailyToday = false,
                showDailyRewardsDialog = false,
            )
        }
        showToast("Day $day claimed! +$coins coins")
    }

    fun watchRewardedAdForCoins(activity: Activity?) {
        audio.playButtonClick()
        if (activity == null) {
            showToast("Ad unavailable right now.")
            return
        }
        ads.showRewardedAd(
            activity = activity,
            onUserEarnedReward = {
                addCoins(100)
                audio.playCoinCollect()
                showToast("+100 Bonus Coins earned!")
            },
            onUnavailable = { msg -> showToast(msg) },
        )
    }

    fun watchRewardedInterstitialForCoins(activity: Activity?) {
        audio.playButtonClick()
        if (activity == null) {
            showToast("Ad unavailable right now.")
            return
        }
        ads.showRewardedInterstitialOrFallback(
            activity = activity,
            onUserEarnedReward = {
                addCoins(100)
                audio.playCoinCollect()
                showToast("+100 Bonus Coins earned!")
            },
            onUnavailable = { msg -> showToast(msg) },
        )
    }

    fun watchRewardedAdForRevive(activity: Activity?) {
        audio.playButtonClick()
        if (activity == null) {
            showToast("Ad unavailable right now.")
            return
        }
        ads.showRewardedAd(
            activity = activity,
            onUserEarnedReward = {
                audio.playLevelComplete()
                _gameFrame.update { engine.revive(it) }
                _uiState.update { it.copy(screen = AppScreen.GAMEPLAY) }
            },
            onUnavailable = { msg -> showToast(msg) },
        )
    }

    fun createShareIntent(): Intent {
        val score = _gameFrame.value.score
        val best = maxOf(_uiState.value.bestScore, score)
        val text = "I just scored $score points (Best: $best) in Stack - Block Tower! Can you beat my tower?"
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Stack - Block Tower Score")
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    fun resetAllData() {
        audio.playButtonClick()
        saveManager.clearAllData()
        viewModelScope.launch {
            repository.resetAll()
            _uiState.value = loadInitialUiState().copy(screen = AppScreen.SETTINGS)
            showToast("Progress reset")
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
