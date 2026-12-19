package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BackgroundThemeSpec
import com.example.data.model.GameCatalog
import com.example.data.model.GraphicsQuality
import com.example.ui.components.ArcadeSkyBackdrop
import com.example.ui.components.BlockStackIllustration
import com.example.ui.components.CoinPill
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.components.StackLogoTitle
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.ArcadeYellowLight
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.GiftPink
import com.example.ui.theme.PoppinsBodyFont
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    theme: BackgroundThemeSpec,
    skinId: String,
    quality: GraphicsQuality,
    onContinue: () -> Unit,
) {
    var progress by remember { mutableFloatStateOf(0.1f) }
    val pulse by rememberInfiniteTransition(label = "splashPulse").animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "alpha",
    )

    LaunchedEffect(Unit) {
        val steps = 18
        for (i in 1..steps) {
            progress = (i.toFloat() / steps).coerceIn(0f, 1f)
            delay(55)
        }
        delay(220)
        onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onContinue,
            )
            .testTag("splash_screen"),
    ) {
        ArcadeSkyBackdrop(theme = theme, quality = quality, showCity = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.weight(0.6f))
            BlockStackIllustration(
                colors = GameCatalog.skinColors(skinId),
                blockCount = 6,
                tiltPattern = true,
                modifier = Modifier
                    .size(230.dp, 240.dp)
                    .offset(y = 14.dp),
            )
            StackLogoTitle(titleSize = 62.sp, subtitleSize = 23.sp)
            Spacer(Modifier.weight(1f))
            Text(
                text = "Tap to Start",
                color = Color.White,
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                modifier = Modifier.alpha(pulse),
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.28f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(ArcadeYellowLight, ArcadeYellow))),
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun MainMenuScreen(
    theme: BackgroundThemeSpec,
    skinId: String,
    quality: GraphicsQuality,
    coins: Int,
    bestScore: Int,
    dailyRewardAvailable: Boolean,
    onPlayClassic: () -> Unit,
    onOpenEndless: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenDailyRewards: () -> Unit,
) {
    val floatOffset by rememberInfiniteTransition(label = "towerFloat").animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "floatY",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        ArcadeSkyBackdrop(theme = theme, quality = quality, showCity = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Settings gear, Coin pill, Daily Gift badge, Trophy leaderboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                RoundHeaderIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = onOpenSettings,
                    testTag = "menu_settings_icon",
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CoinPill(coins = coins, onClick = onOpenShop)
                    Box {
                        RoundHeaderIconButton(
                            icon = Icons.Rounded.CardGiftcard,
                            contentDescription = "Daily Rewards",
                            onClick = onOpenDailyRewards,
                            tint = if (dailyRewardAvailable) ArcadeYellow else Color.White,
                            containerColor = if (dailyRewardAvailable) GiftPink.copy(alpha = 0.85f) else Color(0x4DFFFFFF),
                            testTag = "menu_daily_rewards_button",
                        )
                        if (dailyRewardAvailable) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(ArcadeGreen)
                                    .border(1.5.dp, Color.White, CircleShape),
                            )
                        }
                    }
                    RoundHeaderIconButton(
                        icon = Icons.Rounded.EmojiEvents,
                        contentDescription = "Leaderboard and Records",
                        onClick = onOpenLeaderboard,
                        tint = ArcadeYellow,
                        testTag = "menu_leaderboard_button",
                    )
                }
            }

            Spacer(Modifier.weight(0.5f))

            // Animated tower + logo matching mockup panel 2
            BlockStackIllustration(
                colors = GameCatalog.skinColors(skinId),
                blockCount = 5,
                tiltPattern = true,
                modifier = Modifier
                    .size(170.dp, 165.dp)
                    .offset(y = floatOffset.dp),
            )
            StackLogoTitle(titleSize = 52.sp, subtitleSize = 20.sp)

            // Best score pill
            if (bestScore > 0) {
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DarkNavy.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ArcadeYellow,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Best $bestScore",
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(Modifier.weight(0.65f))

            // Primary Golden Yellow PLAY button
            GlossyPillButton(
                text = "Play",
                icon = Icons.Rounded.PlayArrow,
                isPrimaryYellow = true,
                height = 64.dp,
                fontSize = 28.sp,
                onClick = onPlayClassic,
                modifier = Modifier.fillMaxWidth(0.84f),
                testTag = "menu_play_button",
            )

            Spacer(Modifier.height(14.dp))

            // Purple Arcade Menu Pill Buttons
            GlossyPillButton(
                text = "Endless",
                icon = Icons.Rounded.AllInclusive,
                height = 50.dp,
                fontSize = 19.sp,
                onClick = onOpenEndless,
                modifier = Modifier.fillMaxWidth(0.76f),
                testTag = "menu_endless_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyPillButton(
                text = "Levels",
                icon = Icons.Rounded.GridView,
                height = 50.dp,
                fontSize = 19.sp,
                onClick = onOpenLevels,
                modifier = Modifier.fillMaxWidth(0.76f),
                testTag = "menu_levels_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyPillButton(
                text = "Shop",
                icon = Icons.Rounded.ShoppingCart,
                height = 50.dp,
                fontSize = 19.sp,
                onClick = onOpenShop,
                modifier = Modifier.fillMaxWidth(0.76f),
                testTag = "menu_shop_button",
            )

            Spacer(Modifier.weight(0.45f))

            // Clean mode badge caption at bottom (never covers buttons)
            Text(
                text = "Classic • Endless • 24 Levels",
                color = Color.White.copy(alpha = 0.78f),
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
    }
}
