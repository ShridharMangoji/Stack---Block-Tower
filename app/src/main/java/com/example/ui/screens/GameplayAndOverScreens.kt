package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.BackgroundThemeSpec
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import com.example.game.GameFrameState
import com.example.ui.components.ArcadeSkyBackdrop
import com.example.ui.components.CoinPill
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.components.StarBadgeRow
import com.example.ui.components.TowerGameCanvas
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.EndlessBottom
import com.example.ui.theme.EndlessMid
import com.example.ui.theme.EndlessTop
import com.example.ui.theme.GiftPink
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyAlpha
import com.example.ui.theme.PoppinsBodyFont

@Composable
fun GameplayScreen(
    frame: GameFrameState,
    bestScore: Int,
    theme: BackgroundThemeSpec,
    quality: GraphicsQuality,
    effectId: String,
    settings: GameSettings,
    onTapDrop: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (!frame.isPaused && !frame.isGameOver && !frame.isLevelComplete) {
                        onTapDrop()
                    }
                },
            )
            .testTag("gameplay_touch_area"),
    ) {
        ArcadeSkyBackdrop(theme = theme, quality = quality, showCity = true)

        TowerGameCanvas(
            state = frame,
            quality = quality,
            effectId = effectId,
        )

        // Clean top HUD (matches mockup panel 3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                RoundHeaderIconButton(
                    icon = Icons.Rounded.Pause,
                    contentDescription = "Pause game",
                    onClick = onPause,
                    testTag = "gameplay_pause_button",
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (frame.mode == GameMode.LEVEL) "Level ${frame.activeLevel?.levelNumber ?: 1}" else "Score",
                        color = Color.White.copy(alpha = 0.88f),
                        fontFamily = PoppinsBodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = frame.score.toString(),
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp,
                        modifier = Modifier.testTag("gameplay_score_text"),
                    )
                }

                Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(min = 56.dp)) {
                    Text(
                        text = if (frame.mode == GameMode.LEVEL) "Goal" else "Best",
                        color = Color.White.copy(alpha = 0.88f),
                        fontFamily = PoppinsBodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = if (frame.mode == GameMode.LEVEL) {
                            "${frame.blocksStacked}/${frame.activeLevel?.targetBlocks ?: 10}"
                        } else {
                            maxOf(bestScore, frame.score).toString()
                        },
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    )
                }
            }

            // Level progress bar or active combo pill
            if (frame.mode == GameMode.LEVEL && frame.activeLevel != null) {
                val frac = (frame.blocksStacked.toFloat() / frame.activeLevel.targetBlocks).coerceIn(0f, 1f)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(9.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(DarkNavy.copy(alpha = 0.45f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac)
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(ArcadeGreen, ArcadeYellow))),
                    )
                }
            } else if (frame.combo >= 2) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(ArcadeYellow)
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "COMBO x${frame.combo}",
                        color = DarkNavy,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        // First-drop gentle hint
        if (frame.blocksStacked == 0 && !frame.isPaused && !frame.isGameOver) {
            Text(
                text = "Tap anywhere to drop",
                color = Color.White.copy(alpha = 0.85f),
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(bottom = 28.dp),
            )
        }

        // Pause Menu Overlay
        if (frame.isPaused) {
            PauseOverlay(
                settings = settings,
                onResume = onResume,
                onRestart = onRestart,
                onHome = onHome,
                onToggleMusic = onToggleMusic,
                onToggleSfx = onToggleSfx,
            )
        }
    }
}

@Composable
private fun PauseOverlay(
    settings: GameSettings,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA101742))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(EndlessMid, PanelNavy)))
                .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Paused",
                color = Color.White,
                fontFamily = BalooDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkNavy.copy(alpha = 0.45f))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text("Music", color = Color.White, fontFamily = PoppinsBodyFont, fontWeight = FontWeight.SemiBold)
                }
                Switch(
                    checked = settings.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArcadeGreen),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkNavy.copy(alpha = 0.45f))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, null, tint = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text("SFX", color = Color.White, fontFamily = PoppinsBodyFont, fontWeight = FontWeight.SemiBold)
                }
                Switch(
                    checked = settings.sfxEnabled,
                    onCheckedChange = onToggleSfx,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ArcadeGreen),
                )
            }

            Spacer(Modifier.height(20.dp))
            GlossyPillButton(
                text = "Resume",
                icon = Icons.Rounded.PlayArrow,
                isPrimaryYellow = true,
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pause_resume_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyPillButton(
                text = "Restart",
                icon = Icons.Rounded.Refresh,
                height = 48.dp,
                fontSize = 18.sp,
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pause_restart_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyPillButton(
                text = "Home",
                icon = Icons.Rounded.Home,
                height = 48.dp,
                fontSize = 18.sp,
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pause_home_button",
            )
        }
    }
}

@Composable
fun GameOverScreen(
    frame: GameFrameState,
    bestScore: Int,
    skinId: String,
    onRetry: () -> Unit,
    onNextLevel: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit,
    onWatchAdRevive: () -> Unit,
    onWatchAdBonusCoins: () -> Unit,
) {
    val isVictory = frame.isLevelComplete
    val palette = GameCatalog.skinColors(skinId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EndlessTop, EndlessMid, EndlessBottom))),
    ) {
        // Scattered fallen blocks art at bottom matching mockup panel 4
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rubble = listOf(
                Triple(0.14f, 0.90f, -22f),
                Triple(0.32f, 0.93f, 16f),
                Triple(0.50f, 0.88f, -12f),
                Triple(0.68f, 0.92f, 24f),
                Triple(0.86f, 0.89f, -18f),
                Triple(0.24f, 0.97f, 10f),
                Triple(0.60f, 0.97f, -8f),
                Triple(0.79f, 0.96f, 19f),
            )
            rubble.forEachIndexed { idx, (fx, fy, deg) ->
                val c = palette[idx % palette.size]
                val bw = w * 0.20f
                val bh = w * 0.11f
                rotate(deg, pivot = Offset(w * fx, h * fy)) {
                    drawRoundRect(
                        color = c.copy(alpha = 0.88f),
                        topLeft = Offset(w * fx - bw / 2f, h * fy - bh / 2f),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.35f),
                        start = Offset(w * fx - bw / 2f + 10f, h * fy - bh / 2f + 6f),
                        end = Offset(w * fx + bw / 2f - 10f, h * fy - bh / 2f + 6f),
                        strokeWidth = 4f,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(22.dp))

            // Outlined bubbly Game Over / Level Complete header
            val titleText = if (isVictory) "Level Clear!" else "Game Over!"
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = titleText,
                    style = TextStyle(
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 42.sp,
                        drawStyle = Stroke(width = 14f, join = StrokeJoin.Round),
                    ),
                    color = DarkNavy,
                )
                Text(
                    text = titleText,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 42.sp,
                    color = if (isVictory) ArcadeYellow else Color.White,
                )
            }

            if (isVictory) {
                Spacer(Modifier.height(8.dp))
                StarBadgeRow(earned = frame.starsEarned, total = 3, starSize = 36.dp)
            }

            Spacer(Modifier.height(20.dp))

            // Translucent dark navy summary card matching mockup panel 4
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PanelNavyAlpha)
                    .border(1.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Score",
                    color = Color.White.copy(alpha = 0.85f),
                    fontFamily = PoppinsBodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Text(
                    text = frame.score.toString(),
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 54.sp,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = ArcadeYellow,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text("Best", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                            Text(
                                text = maxOf(bestScore, frame.score).toString(),
                                color = Color.White,
                                fontFamily = BalooDisplayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                            )
                        }
                    }
                    CoinPill(coins = frame.coinsEarnedThisRun)
                }
            }

            Spacer(Modifier.height(20.dp))

            if (!isVictory && frame.canRevive) {
                GlossyPillButton(
                    text = "Revive (Watch Ad)",
                    icon = Icons.Rounded.PlayCircle,
                    height = 48.dp,
                    fontSize = 17.sp,
                    onClick = onWatchAdRevive,
                    modifier = Modifier.fillMaxWidth(0.84f),
                    testTag = "gameover_revive_button",
                )
                Spacer(Modifier.height(10.dp))
            }

            if (isVictory) {
                GlossyPillButton(
                    text = "Next Level",
                    icon = Icons.Rounded.ArrowForward,
                    isPrimaryYellow = true,
                    height = 56.dp,
                    fontSize = 22.sp,
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth(0.84f),
                    testTag = "gameover_next_level_button",
                )
            } else {
                GlossyPillButton(
                    text = "Retry",
                    icon = Icons.Rounded.Replay,
                    isPrimaryYellow = true,
                    height = 56.dp,
                    fontSize = 23.sp,
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(0.84f),
                    testTag = "gameover_retry_button",
                )
            }

            Spacer(Modifier.height(10.dp))

            GlossyPillButton(
                text = "Home",
                icon = Icons.Rounded.Home,
                height = 50.dp,
                fontSize = 19.sp,
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(0.84f),
                testTag = "gameover_home_button",
            )
            Spacer(Modifier.height(10.dp))
            GlossyPillButton(
                text = "Share",
                icon = Icons.Rounded.Share,
                height = 50.dp,
                fontSize = 19.sp,
                onClick = onShare,
                modifier = Modifier.fillMaxWidth(0.84f),
                testTag = "gameover_share_button",
            )
            Spacer(Modifier.height(12.dp))

            // Compact optional bonus coins button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GiftPink.copy(alpha = 0.88f))
                    .clickable(onClick = onWatchAdBonusCoins)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .testTag("gameover_bonus_ad_button"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.PlayCircle, null, tint = ArcadeYellow, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Watch Ad • +100 Coins",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }
        }
    }
}
