package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BlockType
import com.example.game.CAMPAIGN_DAYS
import com.example.game.DefeatReason
import com.example.game.GameUiState
import com.example.game.UpgradeType
import com.example.game.VoxelBlock
import com.example.ui.components.ArcadeButton
import com.example.ui.components.HudPill
import com.example.ui.components.StarBadge
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CoralDark
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DiamondBlue
import com.example.ui.theme.DiamondDark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMine
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftSlateText
import com.example.ui.theme.WarmCream
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun BonusMineScreen(
    state: GameUiState,
    onHitBlock: (Int) -> Unit,
    onFinishEarly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    BackHandler(onBack = onFinishEarly)

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.mineShakeTick) {
        if (state.mineShakeTick > 0) {
            for (v in listOf(16f, -14f, 10f, -6f, 0f)) {
                shake.animateTo(v, tween(34, easing = LinearEasing))
            }
        }
    }

    val secs = ceil(state.mineTimeLeftSec).toInt()
    val footstepsWarning = secs <= 4
    val comboMult = when {
        state.mineCombo >= 12 -> 4
        state.mineCombo >= 7 -> 3
        state.mineCombo >= 3 -> 2
        else -> 1
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_voxel_win),
            contentDescription = stringResource(R.string.cd_voxel_win),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightIndigo.copy(alpha = 0.82f),
                            NightIndigo.copy(alpha = 0.56f),
                            NightIndigo.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (footstepsWarning) CoralDanger else EmeraldMine,
                border = BorderStroke(2.dp, WarmCream.copy(alpha = 0.8f))
            ) {
                Text(
                    text = if (footstepsWarning) "👣 ШАГИ ЗА ДВЕРЬЮ! ДОБИВАЙ!" else "ПК ТВОЙ! УСПЕЙ ПОИГРАТЬ В МАЙН!",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (footstepsWarning) WarmCream else DarkInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill(borderColor = if (footstepsWarning) CoralDanger else AmberGold) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (footstepsWarning) CoralDanger else AmberGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Брат: ${secs}с",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (footstepsWarning) CoralDanger else WarmCream
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HudPill(borderColor = DiamondBlue) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = DiamondBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "+${state.mineSessionDiamonds}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream
                        )
                    }
                    HudPill(borderColor = EmeraldMine) {
                        Text(
                            text = "${state.mineSessionScore}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldMine
                        )
                    }
                }
            }

            // Combo bar + Pickaxe level indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill(borderColor = if (comboMult > 1) AmberGold else SlateCardBorder) {
                    Text(
                        text = if (comboMult > 1) "🔥 КОМБО ×$comboMult (${state.mineCombo})" else "⛏ Кирка ур. ${state.upgradeLevel(UpgradeType.PICKAXE) + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (comboMult > 1) AmberGold else SoftSlateText
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkInk.copy(alpha = 0.72f))
                        .border(1.dp, SlateCardBorder, RoundedCornerShape(6.dp))
                ) {
                    val fill = (state.mineComboTimer / 1.6f).coerceIn(0f, 1f)
                    if (fill > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fill)
                                .height(10.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(AmberGold, CoralDanger))
                                )
                        )
                    }
                }
            }

            // Monitor bezel around 4x4 voxel block-mining grid
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = DarkInk.copy(alpha = 0.88f),
                border = BorderStroke(
                    4.dp,
                    if (footstepsWarning) CoralDanger else SlateCardBorder
                ),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shake.value.roundToInt(), 0) }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0 until 4) {
                                val idx = row * 4 + col
                                val block = state.mineBlocks.getOrNull(idx)
                                val cellPopup = state.minePopups.lastOrNull { it.cellIndex == idx }
                                if (block != null) {
                                    VoxelBlockCell(
                                        block = block,
                                        popupText = cellPopup?.text,
                                        popupRare = cellPopup?.isRare == true,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onHitBlock(idx)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            ArcadeButton(
                text = "ЗАВЕРШИТЬ СЕССИЮ (${state.mineBlocksBroken} блоков)",
                onClick = onFinishEarly,
                containerColor = AmberGold,
                shadowColor = AmberDark,
                contentColor = DarkInk,
                height = 52.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "finish_mine_button"
            )
        }
    }
}

@Composable
private fun VoxelBlockCell(
    block: VoxelBlock,
    popupText: String?,
    popupRare: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (topColor, sideColor, emoji) = when (block.type) {
        BlockType.GRASS -> Triple(Color(0xFF4AD66D), Color(0xFF7B502B), "🌿")
        BlockType.WOOD -> Triple(Color(0xFFC28E56), Color(0xFF7E552B), "🪵")
        BlockType.STONE -> Triple(Color(0xFF9AA3B2), Color(0xFF5D6676), "🪨")
        BlockType.GOLD -> Triple(Color(0xFFFFD14D), Color(0xFFB87F14), "✨")
        BlockType.DIAMOND -> Triple(Color(0xFF53F3FF), Color(0xFF148BA3), "💎")
        BlockType.TNT -> Triple(Color(0xFFFF5263), Color(0xFF9D1B2A), "🧨")
    }
    val cracked = block.hp < block.type.maxHp
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(sideColor)
            .border(
                width = 2.dp,
                color = if (cracked) WarmCream else Color.White.copy(alpha = 0.25f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("mine_block_${block.index}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(topColor, topColor.copy(alpha = 0.84f)))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        if (cracked) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = DarkInk.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Text(
                    text = "!",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
        if (popupText != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (popupRare) AmberGold else WarmCream,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
            ) {
                Text(
                    text = popupText,
                    style = MaterialTheme.typography.labelSmall,
                    color = DarkInk,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun VictoryScreen(
    state: GameUiState,
    onNextDay: () -> Unit,
    onUpgrades: () -> Unit,
    onRetry: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onMenu)
    val hasNextDay = state.currentDay.dayNumber < CAMPAIGN_DAYS.size

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_voxel_win),
            contentDescription = stringResource(R.string.cd_voxel_win),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightIndigo.copy(alpha = 0.65f),
                            NightIndigo.copy(alpha = 0.45f),
                            NightIndigo.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (state.isNewRecord) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberGold
                ) {
                    Text(
                        text = "🏆 НОВЫЙ РЕКОРД!",
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            Text(
                text = "ПОБЕДА!",
                style = MaterialTheme.typography.displayLarge,
                color = EmeraldMine
            )
            Text(
                text = "${state.currentDay.titleRu} — ты успел в Майн!",
                style = MaterialTheme.typography.titleMedium,
                color = WarmCream,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(3) { i ->
                    StarBadge(filled = i < state.roundStars, size = 44.dp)
                }
            }

            Spacer(Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SlateSurface.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, EmeraldMine.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResultStatRow(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Итоговый счёт",
                        value = "${state.roundScore}",
                        valueColor = AmberGold
                    )
                    ResultStatRow(
                        icon = Icons.Rounded.Diamond,
                        label = "Добыто алмазов",
                        value = "+${state.mineSessionDiamonds}",
                        valueColor = DiamondBlue
                    )
                    ResultStatRow(
                        icon = Icons.Rounded.PlayArrow,
                        label = "Сломано блоков",
                        value = "${state.mineBlocksBroken}",
                        valueColor = EmeraldMine
                    )
                    ResultStatRow(
                        icon = Icons.Rounded.Timer,
                        label = "Попыток потрачено",
                        value = "${state.stealthHitsTaken}",
                        valueColor = if (state.stealthHitsTaken == 0) EmeraldMine else WarmCream
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (hasNextDay) {
                ArcadeButton(
                    text = stringResource(R.string.action_next_day),
                    onClick = onNextDay,
                    icon = Icons.Rounded.PlayArrow,
                    containerColor = EmeraldMine,
                    shadowColor = EmeraldDark,
                    contentColor = DarkInk,
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "next_day_button"
                )
                Spacer(Modifier.height(10.dp))
            }

            ArcadeButton(
                text = "ПОТРАТИТЬ АЛМАЗЫ В АПГРЕЙДАХ",
                onClick = onUpgrades,
                icon = Icons.Rounded.AutoAwesome,
                containerColor = DiamondBlue,
                shadowColor = DiamondDark,
                contentColor = DarkInk,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "victory_upgrades_button"
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArcadeButton(
                    text = stringResource(R.string.action_retry),
                    onClick = onRetry,
                    icon = Icons.Rounded.Replay,
                    containerColor = AmberGold,
                    shadowColor = AmberDark,
                    contentColor = DarkInk,
                    modifier = Modifier.weight(1f),
                    testTag = "victory_retry_button"
                )
                ArcadeButton(
                    text = stringResource(R.string.action_menu),
                    onClick = onMenu,
                    icon = Icons.Rounded.Home,
                    containerColor = SlateCard,
                    shadowColor = DarkInk,
                    contentColor = WarmCream,
                    modifier = Modifier.weight(1f),
                    testTag = "victory_menu_button"
                )
            }
        }
    }
}

@Composable
fun DefeatScreen(
    state: GameUiState,
    onRetry: () -> Unit,
    onDays: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onMenu)
    val reason = state.defeatReason ?: DefeatReason.CAUGHT_ALL_LIVES

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_busted_bg),
            contentDescription = stringResource(R.string.cd_busted_scene),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightIndigo.copy(alpha = 0.72f),
                            NightIndigo.copy(alpha = 0.42f),
                            NightIndigo.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SlateSurface.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, CoralDanger),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = reason.titleRu,
                        style = MaterialTheme.typography.displayMedium,
                        color = CoralDanger,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = reason.messageRu,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmCream,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Захват ПК дошёл до ${state.captureProgress.toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            ArcadeButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
                icon = Icons.Rounded.Replay,
                containerColor = CoralDanger,
                shadowColor = CoralDark,
                contentColor = WarmCream,
                height = 58.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "defeat_retry_button"
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArcadeButton(
                    text = stringResource(R.string.action_days),
                    onClick = onDays,
                    icon = Icons.Rounded.CalendarMonth,
                    containerColor = AmberGold,
                    shadowColor = AmberDark,
                    contentColor = DarkInk,
                    modifier = Modifier.weight(1f),
                    testTag = "defeat_days_button"
                )
                ArcadeButton(
                    text = stringResource(R.string.action_menu),
                    onClick = onMenu,
                    icon = Icons.Rounded.Home,
                    containerColor = SlateCard,
                    shadowColor = DarkInk,
                    contentColor = WarmCream,
                    modifier = Modifier.weight(1f),
                    testTag = "defeat_menu_button"
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ResultStatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = valueColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = SoftSlateText
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = valueColor
        )
    }
}
