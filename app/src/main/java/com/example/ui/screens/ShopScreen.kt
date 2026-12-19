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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameCatalog
import com.example.data.model.ShopCategory
import com.example.data.model.ShopItem
import com.example.ui.components.CoinPill
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.components.SingleBlockPreview
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.ArcadeYellowDark
import com.example.ui.theme.ArcadeYellowLight
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinRim
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.GiftPink
import com.example.ui.theme.GiftPurple
import com.example.ui.theme.MenuIndigoBottom
import com.example.ui.theme.MenuIndigoTop
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PoppinsBodyFont
import com.example.ui.theme.PrimaryPurple

@Composable
fun ShopScreen(
    coins: Int,
    unlockedLevelsCount: Int,
    ownedItems: Set<String>,
    equippedSkin: String,
    equippedTheme: String,
    equippedEffect: String,
    onPurchaseItem: (ShopItem) -> Unit,
    onEquipItem: (ShopItem) -> Unit,
    onWatchAdCoins: () -> Unit,
    onBack: () -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(ShopCategory.BLOCKS) }
    var pendingPurchase by remember { mutableStateOf<ShopItem?>(null) }

    val items = when (selectedCategory) {
        ShopCategory.BLOCKS -> GameCatalog.blockSkins
        ShopCategory.THEMES -> GameCatalog.themes
        ShopCategory.EFFECTS -> GameCatalog.effects
    }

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
            // Top bar with back, title, and coin balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                RoundHeaderIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = Color(0x33FFFFFF),
                    testTag = "shop_back_button",
                )
                Text(
                    text = "Shop",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                )
                CoinPill(coins = coins)
            }

            Spacer(Modifier.height(16.dp))

            // Category Tabs (Blocks | Themes | Effects) matching mockup panel 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(PanelNavy.copy(alpha = 0.72f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ShopCategory.entries.forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(listOf(ArcadeYellowLight, ArcadeYellow))
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedCategory = cat }
                            .testTag("shop_tab_${cat.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cat.label,
                            color = if (isSelected) DarkNavy else Color.White,
                            fontFamily = BalooDisplayFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(items, key = { it.id }) { item ->
                    val levelLocked = item.requiredLevel > unlockedLevelsCount
                    val isOwned = ownedItems.contains(item.id) || (item.price == 0 && !levelLocked)
                    val isEquipped = when (item.category) {
                        ShopCategory.BLOCKS -> equippedSkin == item.id
                        ShopCategory.THEMES -> equippedTheme == item.id
                        ShopCategory.EFFECTS -> equippedEffect == item.id
                    }

                    ShopItemCard(
                        item = item,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        isLevelLocked = levelLocked,
                        canAfford = coins >= item.price,
                        onClick = {
                            if (levelLocked) return@ShopItemCard
                            if (isOwned) {
                                onEquipItem(item)
                            } else {
                                pendingPurchase = item
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Promotional Gift Box Watch Ad +100 Coins banner matching mockup panel 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(GiftPink, GiftPurple)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onWatchAdCoins)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("shop_watch_ad_banner"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = ArcadeYellowLight,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Watch Ad",
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                    )
                    Text(
                        text = "+100 Coins",
                        color = ArcadeYellowLight,
                        fontFamily = PoppinsBodyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(ArcadeYellowLight, ArcadeYellow)))
                        .border(2.dp, ArcadeYellowDark, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Watch ad for coins",
                        tint = DarkNavy,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }

    pendingPurchase?.let { item ->
        val affordable = coins >= item.price
        AlertDialog(
            onDismissRequest = { pendingPurchase = null },
            containerColor = PanelNavy,
            title = {
                Text(
                    text = if (affordable) "Unlock ${item.name}?" else "Not Enough Coins",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (affordable) {
                            "${item.description}\nPrice: ${item.price} coins"
                        } else {
                            "You need ${item.price - coins} more coins to unlock ${item.name}. Watch an ad or play more rounds!"
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PoppinsBodyFont,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (affordable) {
                            onPurchaseItem(item)
                        } else {
                            onWatchAdCoins()
                        }
                        pendingPurchase = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArcadeYellow,
                        contentColor = DarkNavy,
                    ),
                ) {
                    Text(
                        text = if (affordable) "Buy ${item.price}" else "Watch Ad +100",
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPurchase = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.8f))
                }
            },
        )
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    isLevelLocked: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(0.86f)
            .clip(RoundedCornerShape(18.dp))
            .background(PanelNavy.copy(alpha = 0.85f))
            .border(
                width = if (isEquipped) 2.5.dp else 1.2.dp,
                color = when {
                    isEquipped -> ArcadeYellow
                    isLevelLocked -> Color.White.copy(alpha = 0.1f)
                    else -> Color.White.copy(alpha = 0.18f)
                },
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(enabled = !isLevelLocked, onClick = onClick)
            .padding(8.dp)
            .testTag("shop_item_${item.id}"),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLevelLocked -> {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    item.category == ShopCategory.BLOCKS -> {
                        SingleBlockPreview(
                            color = item.previewColors.first(),
                            modifier = Modifier.size(64.dp),
                        )
                    }
                    item.category == ShopCategory.THEMES -> {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.verticalGradient(item.previewColors))
                                .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(item.previewColors)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = DarkNavy,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            if (isLevelLocked) {
                Text(
                    text = "Lvl ${item.requiredLevel}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = PoppinsBodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                )
            } else if (isEquipped) {
                Text(
                    text = "Equipped",
                    color = ArcadeYellow,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            } else if (isOwned) {
                Text(
                    text = "Equip",
                    color = Color.White.copy(alpha = 0.9f),
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(CoinGold)
                            .border(1.5.dp, CoinRim, CircleShape),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = item.price.toString(),
                        color = if (canAfford) Color.White else Color(0xFFFFA8A8),
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        if (isEquipped) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ArcadeYellow),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Equipped",
                    tint = DarkNavy,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
