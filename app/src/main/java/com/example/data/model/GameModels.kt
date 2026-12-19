package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class AppScreen {
    SPLASH,
    MAIN_MENU,
    GAMEPLAY,
    GAME_OVER,
    LEVELS,
    SHOP,
    SETTINGS,
    ENDLESS_INTRO,
    LEADERBOARD,
}

enum class GameMode(val label: String) {
    CLASSIC("Classic"),
    ENDLESS("Endless"),
    LEVEL("Level"),
}

enum class GraphicsQuality(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

enum class ShopCategory(val label: String) {
    BLOCKS("Blocks"),
    THEMES("Themes"),
    EFFECTS("Effects"),
}

data class ScoreConfig(
    val normalPoints: Int = 1,
    val perfectPoints: Int = 5,
    val combo3Bonus: Int = 10,
    val combo5Bonus: Int = 25,
    val combo10Bonus: Int = 50,
    val perfectToleranceRatio: Float = 0.055f,
    val minPerfectTolerancePx: Float = 0.032f,
    val coinsPerPerfect: Int = 2,
    val coinsPerMilestone: Int = 15,
    val bonusAdCoins: Int = 100,
)

data class ShopItem(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val price: Int,
    val requiredLevel: Int = 0,
    val previewColors: List<Color>,
    val description: String = "",
)

data class BackgroundThemeSpec(
    val id: String,
    val name: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val cityFar: Color,
    val cityNear: Color,
    val cloudColor: Color,
    val accentGlow: Color,
    val isDark: Boolean = false,
)

data class LevelConfig(
    val levelNumber: Int,
    val targetBlocks: Int,
    val baseSpeed: Float,
    val speedStep: Float,
    val initialWidthRatio: Float,
    val twoStarPerfects: Int,
    val threeStarPerfects: Int,
    val coinReward: Int,
    val challengeLabel: String = "",
)

data class DailyReward(
    val day: Int,
    val coins: Int,
    val bonusLabel: String? = null,
)

data class GameSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val language: String = "English",
    val adsConsentAccepted: Boolean = true,
)

data class AdBannerState(
    val visible: Boolean = false,
    val title: String = "",
    val rewardType: RewardType? = null,
    val secondsRemaining: Int = 0,
    val completed: Boolean = false,
)

enum class RewardType {
    BONUS_COINS,
    REVIVE,
    DOUBLE_COINS,
}

object GameCatalog {
    val languages = listOf("English", "Español", "Français", "Deutsch", "हिन्दी")

    val blockSkins = listOf(
        ShopItem(
            id = "classic_pop",
            name = "Classic",
            category = ShopCategory.BLOCKS,
            price = 0,
            previewColors = listOf(
                Color(0xFF38D66B),
                Color(0xFFFFC52F),
                Color(0xFF2878F0),
                Color(0xFFFF743E),
                Color(0xFF9C4DF4),
                Color(0xFFEC47B8),
            ),
            description = "Vibrant glossy arcade blocks",
        ),
        ShopItem(
            id = "azure_ice",
            name = "Frost Blue",
            category = ShopCategory.BLOCKS,
            price = 100,
            previewColors = listOf(
                Color(0xFF2B8DFF),
                Color(0xFF56C2FF),
                Color(0xFF1F65E0),
                Color(0xFF8BE0FF),
                Color(0xFF389CFF),
            ),
            description = "Crisp icy sapphire sheen",
        ),
        ShopItem(
            id = "meadow_mint",
            name = "Emerald",
            category = ShopCategory.BLOCKS,
            price = 200,
            previewColors = listOf(
                Color(0xFF28C76F),
                Color(0xFF63E683),
                Color(0xFF16A085),
                Color(0xFFA8F07A),
                Color(0xFF21B573),
            ),
            description = "Fresh glossy forest tones",
        ),
        ShopItem(
            id = "royal_amethyst",
            name = "Royal",
            category = ShopCategory.BLOCKS,
            price = 300,
            previewColors = listOf(
                Color(0xFF9C4DF4),
                Color(0xFFC06BFF),
                Color(0xFF6D3CE8),
                Color(0xFFDF8CFF),
                Color(0xFF7B4BFF),
            ),
            description = "Vibrant crystal amethyst set",
        ),
        ShopItem(
            id = "solar_flare",
            name = "Sunset",
            category = ShopCategory.BLOCKS,
            price = 400,
            previewColors = listOf(
                Color(0xFFFF6B35),
                Color(0xFFFFA630),
                Color(0xFFFF4D6D),
                Color(0xFFFFD166),
                Color(0xFFFF8243),
            ),
            description = "Warm golden coral blocks",
        ),
        ShopItem(
            id = "candy_pop",
            name = "Candy",
            category = ShopCategory.BLOCKS,
            price = 500,
            previewColors = listOf(
                Color(0xFFFF4DA6),
                Color(0xFFFF85C8),
                Color(0xFF8A5CFF),
                Color(0xFF4ADEDE),
                Color(0xFFFFC233),
            ),
            description = "Sweet pastel bubblegum gloss",
        ),
        ShopItem(
            id = "rainbow_prism",
            name = "Rainbow",
            category = ShopCategory.BLOCKS,
            price = 0,
            requiredLevel = 10,
            previewColors = listOf(
                Color(0xFFFF4757),
                Color(0xFFFF9F1A),
                Color(0xFFFFEA00),
                Color(0xFF2ED573),
                Color(0xFF1E90FF),
                Color(0xFF9B59B6),
            ),
            description = "Unlock at Level 10",
        ),
    )

    val themes = listOf(
        ShopItem(
            id = "sky_city",
            name = "Sky City",
            category = ShopCategory.THEMES,
            price = 0,
            previewColors = listOf(Color(0xFF53B4FF), Color(0xFF2F78F0), Color(0xFF84CAFF)),
            description = "Bright blue sky & clouds",
        ),
        ShopItem(
            id = "cosmic_night",
            name = "Cosmic",
            category = ShopCategory.THEMES,
            price = 250,
            previewColors = listOf(Color(0xFF1D1D66), Color(0xFF3E3AA8), Color(0xFF9C4DF4)),
            description = "Deep indigo twilight city",
        ),
        ShopItem(
            id = "sunset_bay",
            name = "Sunset Bay",
            category = ShopCategory.THEMES,
            price = 350,
            previewColors = listOf(Color(0xFFFF7A59), Color(0xFF8F3CC8), Color(0xFFFFC55C)),
            description = "Golden hour purple horizon",
        ),
        ShopItem(
            id = "mint_clouds",
            name = "Aurora",
            category = ShopCategory.THEMES,
            price = 450,
            previewColors = listOf(Color(0xFF126E82), Color(0xFF28C76F), Color(0xFF82E9DE)),
            description = "Fresh teal aurora skyline",
        ),
    )

    val effects = listOf(
        ShopItem(
            id = "sparkles",
            name = "Sparkles",
            category = ShopCategory.EFFECTS,
            price = 0,
            previewColors = listOf(Color(0xFFFFE169), Color(0xFFFFFFFF), Color(0xFFFFC52F)),
            description = "Golden star burst particles",
        ),
        ShopItem(
            id = "confetti",
            name = "Confetti",
            category = ShopCategory.EFFECTS,
            price = 200,
            previewColors = listOf(Color(0xFFFF4DA6), Color(0xFF38D66B), Color(0xFFFFC52F)),
            description = "Colorful arcade celebration",
        ),
        ShopItem(
            id = "nova_ring",
            name = "Nova Ring",
            category = ShopCategory.EFFECTS,
            price = 350,
            previewColors = listOf(Color(0xFF29C2FF), Color(0xFF9C4DF4), Color(0xFFFFFFFF)),
            description = "Glowing neon shockwave ring",
        ),
    )

    val allShopItems: List<ShopItem> = blockSkins + themes + effects

    val themeSpecs = mapOf(
        "sky_city" to BackgroundThemeSpec(
            id = "sky_city",
            name = "Sky City",
            skyTop = Color(0xFF3A8CF7),
            skyMid = Color(0xFF5FB8FF),
            skyBottom = Color(0xFF9BD9FF),
            cityFar = Color(0x4D4D93F0),
            cityNear = Color(0x733172DA),
            cloudColor = Color(0xD8FFFFFF),
            accentGlow = Color(0xFFFFE680),
        ),
        "cosmic_night" to BackgroundThemeSpec(
            id = "cosmic_night",
            name = "Cosmic",
            skyTop = Color(0xFF1A1B5E),
            skyMid = Color(0xFF2B318F),
            skyBottom = Color(0xFF4251B5),
            cityFar = Color(0x661C2569),
            cityNear = Color(0xAA161D57),
            cloudColor = Color(0x33A4B6FF),
            accentGlow = Color(0xFF9C4DF4),
            isDark = true,
        ),
        "sunset_bay" to BackgroundThemeSpec(
            id = "sunset_bay",
            name = "Sunset Bay",
            skyTop = Color(0xFF472583),
            skyMid = Color(0xFF9F449B),
            skyBottom = Color(0xFFFF965E),
            cityFar = Color(0x555E277C),
            cityNear = Color(0x8835195B),
            cloudColor = Color(0x55FFE0B2),
            accentGlow = Color(0xFFFFC52F),
            isDark = true,
        ),
        "mint_clouds" to BackgroundThemeSpec(
            id = "mint_clouds",
            name = "Aurora",
            skyTop = Color(0xFF0F3C6E),
            skyMid = Color(0xFF1A7FA3),
            skyBottom = Color(0xFF4CE0B3),
            cityFar = Color(0x4D134B72),
            cityNear = Color(0x7A0C3559),
            cloudColor = Color(0x66D9FFF5),
            accentGlow = Color(0xFF72FFCC),
            isDark = true,
        ),
    )

    val levels: List<LevelConfig> = (1..24).map { n ->
        val target = 8 + (n * 2).coerceAtMost(32)
        val speed = 0.56f + (n - 1) * 0.032f
        val step = 0.012f + (n / 6) * 0.004f
        val width = (0.64f - (n / 8) * 0.04f).coerceAtLeast(0.48f)
        val challenge = when {
            n % 6 == 0 -> "Speed Boost"
            n % 4 == 0 -> "Narrow Start"
            n % 3 == 0 -> "Combo Bonus"
            else -> ""
        }
        LevelConfig(
            levelNumber = n,
            targetBlocks = target,
            baseSpeed = speed,
            speedStep = step,
            initialWidthRatio = width,
            twoStarPerfects = (target / 5).coerceAtLeast(2),
            threeStarPerfects = (target / 3).coerceAtLeast(3),
            coinReward = 25 + n * 5,
            challengeLabel = challenge,
        )
    }

    val dailyRewards = listOf(
        DailyReward(1, 30),
        DailyReward(2, 50),
        DailyReward(3, 75),
        DailyReward(4, 100),
        DailyReward(5, 130),
        DailyReward(6, 175),
        DailyReward(7, 300, "Mega Bonus"),
    )

    fun skinColors(skinId: String): List<Color> {
        return blockSkins.find { it.id == skinId }?.previewColors
            ?: blockSkins.first().previewColors
    }

    fun themeSpec(themeId: String): BackgroundThemeSpec {
        return themeSpecs[themeId] ?: themeSpecs.getValue("sky_city")
    }
}
