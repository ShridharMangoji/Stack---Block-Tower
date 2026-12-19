package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LevelProgressEntity
import com.example.data.model.GameCatalog
import com.example.data.model.GraphicsQuality
import com.example.data.model.LevelConfig
import com.example.ui.components.ArcadeSkyBackdrop
import com.example.ui.components.BlockStackIllustration
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.components.StarBadgeRow
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.GoldBottom
import com.example.ui.theme.GoldTop
import com.example.ui.theme.LevelBlueBottom
import com.example.ui.theme.LevelBlueTop
import com.example.ui.theme.LockedSlate
import com.example.ui.theme.LockedSlateDark
import com.example.ui.theme.MenuIndigoBottom
import com.example.ui.theme.MenuIndigoTop
import com.example.ui.theme.PanelNavyAlpha
import com.example.ui.theme.PoppinsBodyFont

@Composable
fun LevelSelectionScreen(
    unlockedLevelsCount: Int,
    progressMap: Map<Int, LevelProgressEntity>,
    onSelectLevel: (LevelConfig) -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MenuIndigoTop, MenuIndigoBottom, DarkNavy))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundHeaderIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = Color(0x33FFFFFF),
                    testTag = "levels_back_button",
                )
                Text(
                    text = "Levels",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(end = 48.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(GameCatalog.levels, key = { it.levelNumber }) { level ->
                    val progress = progressMap[level.levelNumber]
                    val unlocked = level.levelNumber <= unlockedLevelsCount
                    val completed = progress?.completed == true
                    val stars = progress?.stars ?: 0

                    LevelTileCard(
                        levelNumber = level.levelNumber,
                        unlocked = unlocked,
                        completed = completed,
                        stars = stars,
                        onClick = { if (unlocked) onSelectLevel(level) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom crown banner matching mockup panel 5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PanelNavyAlpha)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = ArcadeYellow,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Earn 3 stars on every level\nto master Stack - Block Tower!",
                    color = Color.White,
                    fontFamily = PoppinsBodyFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LevelTileCard(
    levelNumber: Int,
    unlocked: Boolean,
    completed: Boolean,
    stars: Int,
    onClick: () -> Unit,
) {
    val bgBrush = when {
        completed -> Brush.verticalGradient(listOf(GoldTop, GoldBottom))
        unlocked -> Brush.verticalGradient(listOf(LevelBlueTop, LevelBlueBottom))
        else -> Brush.verticalGradient(listOf(LockedSlate, LockedSlateDark))
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.95f)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(
                width = 1.5.dp,
                color = if (unlocked) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("level_tile_$levelNumber"),
        contentAlignment = Alignment.Center,
    ) {
        if (unlocked) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = levelNumber.toString(),
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                )
                Spacer(Modifier.height(2.dp))
                StarBadgeRow(earned = stars, total = 3, starSize = 16.dp)
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Locked level $levelNumber",
                tint = Color.White.copy(alpha = 0.58f),
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

@Composable
fun EndlessModeScreen(
    skinId: String,
    endlessBest: Int,
    quality: GraphicsQuality,
    onPlayEndless: () -> Unit,
    onBack: () -> Unit,
) {
    val cosmicTheme = GameCatalog.themeSpec("cosmic_night")
    Box(modifier = Modifier.fillMaxSize()) {
        ArcadeSkyBackdrop(
            theme = cosmicTheme,
            quality = quality,
            showCity = true,
            showSparkles = true,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(26.dp))
            Icon(
                imageVector = Icons.Rounded.AllInclusive,
                contentDescription = null,
                tint = Color(0xFFB56CFF),
                modifier = Modifier.size(56.dp),
            )
            Text(
                text = "Endless Mode",
                color = Color.White,
                fontFamily = BalooDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
            )
            Text(
                text = "How high can you stack?",
                color = Color.White.copy(alpha = 0.85f),
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
            )
            if (endlessBest > 0) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DarkNavy.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.EmojiEvents, null, tint = ArcadeYellow, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Personal Best: $endlessBest",
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(Modifier.weight(0.5f))
            BlockStackIllustration(
                colors = GameCatalog.skinColors(skinId),
                blockCount = 9,
                tiltPattern = false,
                modifier = Modifier.size(210.dp, 285.dp),
            )
            Spacer(Modifier.weight(0.6f))

            GlossyPillButton(
                text = "Play",
                isPrimaryYellow = true,
                height = 60.dp,
                fontSize = 26.sp,
                onClick = onPlayEndless,
                modifier = Modifier.fillMaxWidth(0.86f),
                testTag = "endless_play_button",
            )
            Spacer(Modifier.height(12.dp))
            GlossyPillButton(
                text = "Back",
                height = 48.dp,
                fontSize = 18.sp,
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(0.86f),
                testTag = "endless_back_button",
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
