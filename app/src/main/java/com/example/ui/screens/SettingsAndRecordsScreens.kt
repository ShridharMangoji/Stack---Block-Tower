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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GameRecordEntity
import com.example.data.model.GameCatalog
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsQuality
import com.example.ui.components.RoundHeaderIconButton
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.ArcadeYellowLight
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.MenuIndigoBottom
import com.example.ui.theme.MenuIndigoTop
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyAlpha
import com.example.ui.theme.PoppinsBodyFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: GameSettings,
    adModeLabel: String,
    privacyOptionsRequired: Boolean,
    onOpenAdPrivacy: () -> Unit,
    onUpdateSettings: (GameSettings) -> Unit,
    onResetData: () -> Unit,
    onBack: () -> Unit,
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MenuIndigoTop, MenuIndigoBottom, DarkNavy))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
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
                    testTag = "settings_back_button",
                )
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(end = 48.dp),
                )
            }

            Spacer(Modifier.height(18.dp))

            // Audio & Vibration Card matching mockup panel 6
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PanelNavyAlpha)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                SettingsToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    label = "Music",
                    checked = settings.musicEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(musicEnabled = it)) },
                    testTag = "settings_music_toggle",
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                SettingsToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    label = "SFX",
                    checked = settings.sfxEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(sfxEnabled = it)) },
                    testTag = "settings_sfx_toggle",
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                SettingsToggleRow(
                    icon = Icons.Rounded.Smartphone,
                    label = "Vibration",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(vibrationEnabled = it)) },
                    testTag = "settings_vibration_toggle",
                )
            }

            Spacer(Modifier.height(14.dp))

            // Graphics Quality Segmented Control matching mockup panel 6
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PanelNavyAlpha)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Graphics Quality",
                    color = Color.White,
                    fontFamily = PoppinsBodyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(DarkNavy.copy(alpha = 0.55f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    GraphicsQuality.entries.forEach { quality ->
                        val selected = settings.graphicsQuality == quality
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) {
                                        Brush.verticalGradient(listOf(ArcadeYellowLight, ArcadeYellow))
                                    } else {
                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .clickable { onUpdateSettings(settings.copy(graphicsQuality = quality)) }
                                .testTag("settings_quality_${quality.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = quality.label,
                                color = if (selected) DarkNavy else Color.White,
                                fontFamily = BalooDisplayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Language, Privacy Policy, Terms & Ad Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PanelNavyAlpha)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 6.dp),
            ) {
                SettingsActionRow(
                    icon = Icons.Rounded.Language,
                    label = "Language",
                    value = settings.language,
                    onClick = { showLanguageDialog = true },
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                if (privacyOptionsRequired) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Policy,
                        label = "Ad Privacy Choices",
                        value = "Manage",
                        onClick = onOpenAdPrivacy,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                }
                SettingsActionRow(
                    icon = Icons.Rounded.Policy,
                    label = "Privacy Policy",
                    value = "",
                    onClick = {
                        showInfoDialog = "Privacy Policy" to
                            "Stack - Block Tower stores all game progress, scores, coins, and preferences locally on your device. Optional AdMob advertising uses standard device ad identifiers when enabled in release builds ($adModeLabel). No account or personal contact details are required to play."
                    },
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                SettingsActionRow(
                    icon = Icons.Rounded.Policy,
                    label = "Terms & Conditions",
                    value = "",
                    onClick = {
                        showInfoDialog = "Terms & Conditions" to
                            "Stack - Block Tower is provided for casual entertainment. Virtual coins and cosmetic skins have no real-world monetary value and cannot be exchanged for cash. Optional rewarded ads are always user-initiated."
                    },
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    label = "Reset Local Data",
                    value = "",
                    tint = ArcadeOrange,
                    onClick = { showResetConfirm = true },
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Stack - Block Tower v1.0.0 • $adModeLabel",
                color = Color.White.copy(alpha = 0.6f),
                fontFamily = PoppinsBodyFont,
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = PanelNavy,
            title = { Text("Select Language", color = Color.White, fontFamily = BalooDisplayFont) },
            text = {
                Column {
                    GameCatalog.languages.forEach { lang ->
                        Text(
                            text = lang,
                            color = if (lang == settings.language) ArcadeYellow else Color.White,
                            fontFamily = PoppinsBodyFont,
                            fontWeight = if (lang == settings.language) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateSettings(settings.copy(language = lang))
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = ArcadeYellow)
                }
            },
        )
    }

    showInfoDialog?.let { (title, message) ->
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            containerColor = PanelNavy,
            title = { Text(title, color = Color.White, fontFamily = BalooDisplayFont) },
            text = { Text(message, color = Color.White.copy(alpha = 0.85f), fontFamily = PoppinsBodyFont) },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = null }) {
                    Text("OK", color = ArcadeYellow)
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PanelNavy,
            title = { Text("Reset All Progress?", color = Color.White, fontFamily = BalooDisplayFont) },
            text = {
                Text(
                    "This clears your local scores, stars, unlocked items, and settings.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontFamily = PoppinsBodyFont,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onResetData()
                    showResetConfirm = false
                }) {
                    Text("Reset", color = ArcadeOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                color = Color.White,
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ArcadeGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = DarkNavy,
            ),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color = Color.White,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                color = tint,
                fontFamily = PoppinsBodyFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value.isNotEmpty()) {
                Text(
                    text = value,
                    color = Color.White.copy(alpha = 0.8f),
                    fontFamily = PoppinsBodyFont,
                    fontSize = 14.sp,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
fun LeaderboardScreen(
    bestClassic: Int,
    bestEndless: Int,
    records: List<GameRecordEntity>,
    onBack: () -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filtered = remember(records, selectedFilter) {
        if (selectedFilter == "ALL") records
        else records.filter { it.mode.equals(selectedFilter, ignoreCase = true) }
    }
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundHeaderIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = Color(0x33FFFFFF),
                    testTag = "leaderboard_back_button",
                )
                Text(
                    text = "Local Records",
                    color = Color.White,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(end = 48.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            // Personal Best summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PersonalBestMiniCard(
                    label = "Classic Best",
                    score = bestClassic,
                    modifier = Modifier.weight(1f),
                )
                PersonalBestMiniCard(
                    label = "Endless Best",
                    score = bestEndless,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(PanelNavy.copy(alpha = 0.72f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("ALL" to "All", "CLASSIC" to "Classic", "ENDLESS" to "Endless", "LEVEL" to "Levels")
                    .forEach { (key, label) ->
                        val active = selectedFilter == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) ArcadeYellow else Color.Transparent)
                                .clickable { selectedFilter = key },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) DarkNavy else Color.White,
                                fontFamily = BalooDisplayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                        }
                    }
            }

            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(PanelNavyAlpha)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = ArcadeYellow.copy(alpha = 0.75f),
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No runs yet!",
                            color = Color.White,
                            fontFamily = BalooDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Stack your first tower to save your personal records here.",
                            color = Color.White.copy(alpha = 0.76f),
                            fontFamily = PoppinsBodyFont,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(filtered) { idx, record ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(PanelNavyAlpha)
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) ArcadeYellow else Color(0x33FFFFFF)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = if (idx == 0) DarkNavy else Color.White,
                                    fontFamily = BalooDisplayFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val modeTitle = if (record.levelNumber > 0) {
                                    "Level ${record.levelNumber}"
                                } else {
                                    record.mode.lowercase().replaceFirstChar { it.uppercase() }
                                }
                                Text(
                                    text = "$modeTitle • ${record.blocksStacked} blocks",
                                    color = Color.White,
                                    fontFamily = PoppinsBodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                )
                                Text(
                                    text = "${dateFmt.format(Date(record.timestampMs))} • Max combo x${record.maxCombo}",
                                    color = Color.White.copy(alpha = 0.68f),
                                    fontFamily = PoppinsBodyFont,
                                    fontSize = 11.sp,
                                )
                            }
                            Text(
                                text = record.score.toString(),
                                color = ArcadeYellow,
                                fontFamily = BalooDisplayFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Online Google Play Games global rankings require Play Console sign-in configuration.",
                color = Color.White.copy(alpha = 0.58f),
                fontFamily = PoppinsBodyFont,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PersonalBestMiniCard(
    label: String,
    score: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(PanelNavyAlpha)
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.78f),
            fontFamily = PoppinsBodyFont,
            fontSize = 12.sp,
        )
        Text(
            text = score.toString(),
            color = ArcadeYellow,
            fontFamily = BalooDisplayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
        )
    }
}
