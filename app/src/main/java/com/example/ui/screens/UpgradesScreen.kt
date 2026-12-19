package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameUiState
import com.example.game.UpgradeType
import com.example.ui.components.ArcadeButton
import com.example.ui.components.HudPill
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DiamondBlue
import com.example.ui.theme.DiamondDark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMine
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SoftSlateText
import com.example.ui.theme.WarmCream

private data class AchievementBadge(
    val emoji: String,
    val titleRu: String,
    val unlocked: Boolean
)

@Composable
fun UpgradesScreen(
    state: GameUiState,
    onBuyUpgrade: (UpgradeType) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    BackHandler(onBack = onBack)

    val badges = listOf(
        AchievementBadge("🥷", "Первый захват", state.totalWins >= 1),
        AchievementBadge("⛏️", "Копатель (25)", state.totalBlocksBroken >= 25),
        AchievementBadge("👑", "Гроза брата", state.bestStarsByDay.values.count { it >= 3 } >= 1),
        AchievementBadge("💎", "Охотник (20)", state.totalDiamonds >= 20 || state.upgrades.values.sum() >= 3)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF192440), NightIndigo))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = SlateCard,
                    border = BorderStroke(1.5.dp, SlateCardBorder)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("upgrades_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_menu),
                            tint = WarmCream
                        )
                    }
                }
                Text(
                    text = "УЛУЧШЕНИЯ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmCream
                )
                HudPill(borderColor = DiamondBlue) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = DiamondBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${state.totalDiamonds}",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmCream
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick stats & medals strip
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SlateCard.copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, SlateCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Побед: ${state.totalWins}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmCream
                            )
                        }
                        Text(
                            text = "Сломано блоков: ${state.totalBlocksBroken}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftSlateText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (badge.unlocked) EmeraldMine.copy(alpha = 0.2f) else NightIndigo.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, if (badge.unlocked) EmeraldMine else SlateCardBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = badge.emoji, style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = badge.titleRu,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (badge.unlocked) EmeraldMine else SoftSlateText.copy(alpha = 0.5f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(UpgradeType.entries, key = { it.name }) { type ->
                    val currentLvl = state.upgradeLevel(type)
                    val isMax = currentLvl >= type.maxLevel
                    val cost = type.costForNext(currentLvl)
                    val canAfford = !isMax && state.totalDiamonds >= cost

                    UpgradeCard(
                        type = type,
                        currentLevel = currentLvl,
                        cost = cost,
                        isMax = isMax,
                        canAfford = canAfford,
                        onBuy = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBuyUpgrade(type)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UpgradeCard(
    type: UpgradeType,
    currentLevel: Int,
    cost: Int,
    isMax: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val accent = when {
        isMax -> EmeraldMine
        canAfford -> DiamondBlue
        else -> SlateCardBorder
    }

    Surface(
        shape = shape,
        color = SlateCard,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NightIndigo)
                    .border(2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = type.emoji, style = MaterialTheme.typography.headlineMedium)
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = type.titleRu,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmCream
                )
                Text(
                    text = type.descRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftSlateText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(type.maxLevel) { idx ->
                        val filled = idx < currentLevel
                        Box(
                            modifier = Modifier
                                .size(width = 22.dp, height = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (filled) EmeraldMine else NightIndigo)
                                .border(1.dp, if (filled) WarmCream.copy(alpha = 0.6f) else SlateCardBorder, RoundedCornerShape(4.dp))
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$currentLevel/${type.maxLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMax) EmeraldMine else AmberGold
                    )
                }
            }

            ArcadeButton(
                text = if (isMax) "МАКС" else "$cost 💎",
                onClick = onBuy,
                enabled = canAfford,
                containerColor = if (isMax) EmeraldMine else DiamondBlue,
                shadowColor = if (isMax) EmeraldDark else DiamondDark,
                contentColor = DarkInk,
                height = 48.dp,
                modifier = Modifier.width(102.dp),
                testTag = "buy_upgrade_${type.name.lowercase()}"
            )
        }
    }
}
