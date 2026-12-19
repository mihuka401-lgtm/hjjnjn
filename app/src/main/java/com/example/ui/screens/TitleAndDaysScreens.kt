package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.CAMPAIGN_DAYS
import com.example.game.DayConfig
import com.example.game.GameUiState
import com.example.ui.components.ArcadeButton
import com.example.ui.components.HudPill
import com.example.ui.components.StarBadge
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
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

@Composable
fun TitleScreen(
    state: GameUiState,
    onPlayClick: () -> Unit,
    onDaysClick: () -> Unit,
    onUpgradesClick: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_bedroom_bg),
            contentDescription = stringResource(R.string.cd_hero_bedroom),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to NightIndigo.copy(alpha = 0.72f),
                            0.4f to NightIndigo.copy(alpha = 0.28f),
                            0.68f to NightIndigo.copy(alpha = 0.76f),
                            1.0f to NightIndigo.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HudPill(borderColor = AmberGold.copy(alpha = 0.75f)) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${state.bestScore}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream
                        )
                    }
                    HudPill(borderColor = DiamondBlue.copy(alpha = 0.75f)) {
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
                Surface(
                    shape = CircleShape,
                    color = SlateCard.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, SlateCardBorder)
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (state.soundEnabled) EmeraldMine else SoftSlateText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldMine,
                border = BorderStroke(2.dp, WarmCream.copy(alpha = 0.8f)),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = "⛏ МИССИЯ: МАЙН",
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = WarmCream,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NightIndigo.copy(alpha = 0.72f)
            ) {
                Text(
                    text = stringResource(R.string.title_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AmberGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                MiniFeatureChip("🐱", "Отвлекай")
                MiniFeatureChip("🍕", "События")
                MiniFeatureChip("💎", "Прокачка")
            }

            Spacer(Modifier.height(20.dp))

            ArcadeButton(
                text = "${stringResource(R.string.action_play)} • ДЕНЬ ${state.unlockedDay}",
                onClick = onPlayClick,
                icon = Icons.Rounded.PlayArrow,
                containerColor = EmeraldMine,
                shadowColor = EmeraldDark,
                contentColor = DarkInk,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "play_button"
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ArcadeButton(
                    text = stringResource(R.string.action_days),
                    onClick = onDaysClick,
                    icon = Icons.Rounded.CalendarMonth,
                    containerColor = AmberGold,
                    shadowColor = AmberDark,
                    contentColor = DarkInk,
                    height = 52.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "days_button"
                )
                Box(modifier = Modifier.weight(1f)) {
                    ArcadeButton(
                        text = "АПГРЕЙДЫ",
                        onClick = onUpgradesClick,
                        icon = Icons.Rounded.AutoAwesome,
                        containerColor = DiamondBlue,
                        shadowColor = DiamondDark,
                        contentColor = DarkInk,
                        height = 52.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "upgrades_button"
                    )
                    if (state.canAffordAnyUpgrade) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = (-4).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(CoralDanger)
                                .border(2.dp, WarmCream, CircleShape)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MiniFeatureChip(emoji: String, label: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateCard.copy(alpha = 0.9f),
        border = BorderStroke(1.5.dp, SlateCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WarmCream
            )
        }
    }
}

@Composable
fun DaySelectScreen(
    state: GameUiState,
    onSelectDay: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF19223B), NightIndigo))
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
                        modifier = Modifier.testTag("days_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_menu),
                            tint = WarmCream
                        )
                    }
                }
                Text(
                    text = "ВЫБЕРИ ДЕНЬ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmCream
                )
                HudPill(borderColor = DiamondBlue.copy(alpha = 0.7f)) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = DiamondBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${state.totalDiamonds}",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmCream
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(CAMPAIGN_DAYS, key = { it.dayNumber }) { day ->
                    val unlocked = day.dayNumber <= state.unlockedDay
                    val stars = state.bestStarsByDay[day.dayNumber] ?: 0
                    DayCard(
                        day = day,
                        unlocked = unlocked,
                        stars = stars,
                        onClick = { if (unlocked) onSelectDay(day.dayNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCard(
    day: DayConfig,
    unlocked: Boolean,
    stars: Int,
    onClick: () -> Unit
) {
    val diffColor = when (day.dayNumber) {
        1 -> EmeraldMine
        2 -> AmberGold
        3 -> Color(0xFFFF9640)
        else -> CoralDanger
    }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 2.dp,
                color = if (unlocked) diffColor.copy(alpha = 0.65f) else SlateCardBorder.copy(alpha = 0.5f),
                shape = shape
            )
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("day_card_${day.dayNumber}"),
        color = if (unlocked) SlateCard else SlateCard.copy(alpha = 0.45f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (unlocked) diffColor.copy(alpha = 0.2f) else NightIndigo)
                        .border(2.dp, if (unlocked) diffColor else SlateCardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (unlocked) {
                        Text(
                            text = "${day.dayNumber}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = diffColor
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = SoftSlateText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = day.titleRu,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) WarmCream else SoftSlateText
                    )
                    Text(
                        text = day.subtitleRu,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = diffColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = day.difficultyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = diffColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "⏱ ${day.timeLimitSeconds}с",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftSlateText
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) { i ->
                        StarBadge(filled = i < stars, size = 22.dp)
                    }
                }
                if (unlocked) {
                    Text(
                        text = "ИГРАТЬ →",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldMine
                    )
                }
            }
        }
    }
}
