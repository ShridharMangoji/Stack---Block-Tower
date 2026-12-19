package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameCatalog
import com.example.ui.components.GlossyPillButton
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.EndlessMid
import com.example.ui.theme.GiftPink
import com.example.ui.theme.GiftPurple
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PoppinsBodyFont

@Composable
fun DailyRewardsDialog(
    currentStreakDay: Int,
    nextDayToClaim: Int,
    canClaimToday: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8101742))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 22.dp)
                .widthIn(max = 390.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(EndlessMid, PanelNavy)))
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .clickable(enabled = false, onClick = {})
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CardGiftcard, null, tint = ArcadeYellow, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Daily Rewards",
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                    )
                }
                RoundHeaderIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    containerColor = Color(0x33FFFFFF),
                )
            }

            Spacer(Modifier.height(14.dp))

            val rewards = GameCatalog.dailyRewards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rewards.take(3).forEach { reward ->
                    DayRewardTile(
                        day = reward.day,
                        coins = reward.coins,
                        claimed = reward.day <= currentStreakDay && !(canClaimToday && reward.day >= nextDayToClaim),
                        isCurrent = canClaimToday && reward.day == nextDayToClaim,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rewards.drop(3).take(3).forEach { reward ->
                    DayRewardTile(
                        day = reward.day,
                        coins = reward.coins,
                        claimed = reward.day <= currentStreakDay && !(canClaimToday && reward.day >= nextDayToClaim),
                        isCurrent = canClaimToday && reward.day == nextDayToClaim,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            val day7 = rewards.last()
            val day7Current = canClaimToday && nextDayToClaim == 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(GiftPink, GiftPurple)))
                    .border(
                        width = if (day7Current) 2.5.dp else 1.dp,
                        color = if (day7Current) ArcadeYellow else Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Day 7 • Mega Bonus",
                        color = Color.White,
                        fontFamily = BalooDisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                    )
                    Text(
                        text = "Consecutive streak jackpot",
                        color = Color.White.copy(alpha = 0.85f),
                        fontFamily = PoppinsBodyFont,
                        fontSize = 12.sp,
                    )
                }
                Text(
                    text = "+${day7.coins}",
                    color = ArcadeYellow,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                )
            }

            Spacer(Modifier.height(18.dp))

            if (canClaimToday) {
                val claimCoins = rewards.find { it.day == nextDayToClaim }?.coins ?: 30
                GlossyPillButton(
                    text = "Claim +$claimCoins Coins",
                    isPrimaryYellow = true,
                    height = 52.dp,
                    fontSize = 20.sp,
                    onClick = onClaim,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "daily_claim_button",
                )
            } else {
                Text(
                    text = "Already claimed today! Come back tomorrow for Day ${if (currentStreakDay >= 7) 1 else currentStreakDay + 1}.",
                    color = ArcadeGreen,
                    fontFamily = PoppinsBodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                GlossyPillButton(
                    text = "Done",
                    height = 48.dp,
                    fontSize = 18.sp,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(0.7f),
                )
            }
        }
    }
}

@Composable
private fun DayRewardTile(
    day: Int,
    coins: Int,
    claimed: Boolean,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) Color(0xFF3E4CC0) else DarkNavy.copy(alpha = 0.58f))
            .border(
                width = if (isCurrent) 2.5.dp else 1.dp,
                color = when {
                    isCurrent -> ArcadeYellow
                    claimed -> ArcadeGreen
                    else -> Color.White.copy(alpha = 0.14f)
                },
                shape = RoundedCornerShape(16.dp),
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Day $day",
            color = Color.White.copy(alpha = 0.85f),
            fontFamily = PoppinsBodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(6.dp))
        if (claimed) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Claimed",
                tint = ArcadeGreen,
                modifier = Modifier.size(26.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(CoinGold),
                contentAlignment = Alignment.Center,
            ) {
                Text("$", color = DarkNavy, fontFamily = BalooDisplayFont, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "+$coins",
            color = if (isCurrent) ArcadeYellow else Color.White,
            fontFamily = BalooDisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
        )
    }
}
