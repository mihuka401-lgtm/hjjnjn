package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BrotherMood
import com.example.game.GadgetState
import com.example.game.GadgetType
import com.example.game.GameUiState
import com.example.ui.components.ArcadeButton
import com.example.ui.components.BedroomStage
import com.example.ui.components.GameProgressBar
import com.example.ui.components.HudPill
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CoralDark
import com.example.ui.theme.DarkInk
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldMine
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SkyDark
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SoftSlateText
import com.example.ui.theme.VioletGadget
import com.example.ui.theme.WarmCream
import kotlin.math.ceil

@Composable
fun GameplayScreen(
    state: GameUiState,
    onGrabStateChange: (Boolean) -> Unit,
    onQuickTapGrab: () -> Unit,
    onHideStateChange: (Boolean) -> Unit,
    onUseGadget: (GadgetType) -> Unit,
    onPickupClick: (Long) -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onDismissTutorial: () -> Unit,
    onRetry: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    BackHandler(onBack = onTogglePause)

    val inf = rememberInfiniteTransition(label = "urgent_pulse")
    val urgentScale by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "urgent_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF161E34), NightIndigo))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SlateCard,
                        border = BorderStroke(1.5.dp, SlateCardBorder)
                    ) {
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.cd_pause_game),
                                tint = WarmCream,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    HudPill(borderColor = AmberGold.copy(alpha = 0.65f)) {
                        Text(
                            text = "Д${state.currentDay.dayNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberGold
                        )
                    }
                }

                HudPill(borderColor = CoralDanger.copy(alpha = 0.6f)) {
                    repeat(state.maxLives) { idx ->
                        Icon(
                            imageVector = if (idx < state.lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_heart_life),
                            tint = if (idx < state.lives) CoralDanger else SoftSlateText.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val secondsLeft = ceil(state.timeLeftSec).toInt()
                    val urgent = secondsLeft <= 12
                    HudPill(borderColor = if (urgent) CoralDanger else SkyCyan.copy(alpha = 0.6f)) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (urgent) CoralDanger else SkyCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${secondsLeft}с",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (urgent) CoralDanger else WarmCream
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = SlateCard,
                        border = BorderStroke(1.5.dp, SlateCardBorder)
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("game_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = stringResource(R.string.cd_sound_toggle),
                                tint = if (state.soundEnabled) EmeraldMine else SoftSlateText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Dual progress meters: Захват ПК & Злость брата
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateSurface.copy(alpha = 0.92f))
                    .border(1.5.dp, SlateCardBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GameProgressBar(
                    label = stringResource(R.string.label_capture),
                    valuePercent = state.captureProgress,
                    fillStartColor = EmeraldMine,
                    fillEndColor = EmeraldGlow,
                    icon = Icons.Rounded.Computer,
                    modifier = Modifier.weight(1.15f)
                )
                GameProgressBar(
                    label = stringResource(R.string.label_suspicion),
                    valuePercent = state.suspicion,
                    fillStartColor = AmberGold,
                    fillEndColor = CoralDanger,
                    icon = Icons.Rounded.Whatshot,
                    modifier = Modifier.weight(0.85f)
                )
            }

            AnimatedVisibility(visible = state.showTutorial) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, AmberGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Жми «Захватить ПК», лови бонусы на экране и прячься на «!»",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmCream,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberGold,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onDismissTutorial)
                                .testTag("tutorial_dismiss_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_skip_tutorial),
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            BedroomStage(
                mood = state.brotherMood,
                speech = state.brotherSpeech,
                activeGadget = state.activeGadgetEffect,
                activeEvent = state.activeEvent,
                captureProgress = state.captureProgress,
                suspicion = state.suspicion,
                isGrabbing = state.isGrabbing,
                isHiding = state.isHiding,
                watchProgress = state.watchProgress,
                shakeTick = state.shakeTick,
                dangerFlashTick = state.dangerFlashTick,
                successFlashTick = state.successFlashTick,
                pickups = state.pickups,
                onPickupClick = onPickupClick,
                popups = state.popups,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // Distraction Gadgets Deck
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.gadgets.forEach { gadget ->
                    GadgetCard(
                        gadget = gadget,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUseGadget(gadget.type)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val hideUrgent = state.brotherMood == BrotherMood.SUSPICIOUS || state.brotherMood == BrotherMood.WATCHING
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HoldActionPad(
                    text = if (state.brotherMood == BrotherMood.GONE) "ГО! ЗАБИРАЙ ПК" else stringResource(R.string.action_grab_hold),
                    subtext = when {
                        state.brotherMood == BrotherMood.WATCHING -> "СТОП! СМОТРИТ!"
                        state.sneakCombo >= 4 -> "Комбо стэлс ×${state.sneakCombo}!"
                        state.brotherMood == BrotherMood.GONE -> "Быстрее! +1.8x"
                        state.brotherMood == BrotherMood.DISTRACTED -> "Отвлёкся! +1.5x"
                        else -> "Удерживай или жми"
                    },
                    topColor = if (state.brotherMood == BrotherMood.WATCHING) CoralDanger else EmeraldMine,
                    bottomColor = if (state.brotherMood == BrotherMood.WATCHING) CoralDark else EmeraldDark,
                    textColor = if (state.brotherMood == BrotherMood.WATCHING) WarmCream else DarkInk,
                    isPressed = state.isGrabbing,
                    onPressChanged = { pressed ->
                        if (pressed) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onGrabStateChange(pressed)
                    },
                    onQuickTap = onQuickTapGrab,
                    modifier = Modifier
                        .weight(1.55f)
                        .testTag("grab_pc_button")
                )

                HoldActionPad(
                    text = stringResource(R.string.action_hide),
                    subtext = if (hideUrgent) "СЕЙЧАС!" else "За цветок",
                    topColor = if (hideUrgent) AmberGold else SkyCyan,
                    bottomColor = if (hideUrgent) AmberDark else SkyDark,
                    textColor = DarkInk,
                    isPressed = state.isHiding,
                    icon = Icons.Rounded.Shield,
                    onPressChanged = { pressed ->
                        if (pressed) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onHideStateChange(pressed)
                    },
                    onQuickTap = { onHideStateChange(true) },
                    modifier = Modifier
                        .weight(1f)
                        .scale(if (hideUrgent && !state.isHiding) urgentScale else 1f)
                        .testTag("hide_button")
                )
            }
        }

        AnimatedVisibility(
            visible = state.isPaused,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NightIndigo.copy(alpha = 0.78f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SlateSurface,
                    border = BorderStroke(2.5.dp, SlateCardBorder),
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ПАУЗА",
                            style = MaterialTheme.typography.displayMedium,
                            color = WarmCream
                        )
                        Text(
                            text = state.currentDay.titleRu,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AmberGold
                        )
                        Spacer(Modifier.height(4.dp))
                        ArcadeButton(
                            text = "ПРОДОЛЖИТЬ",
                            onClick = onTogglePause,
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = EmeraldMine,
                            shadowColor = EmeraldDark,
                            contentColor = DarkInk,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "resume_button"
                        )
                        ArcadeButton(
                            text = stringResource(R.string.action_retry),
                            onClick = onRetry,
                            containerColor = AmberGold,
                            shadowColor = AmberDark,
                            contentColor = DarkInk,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_retry_button"
                        )
                        ArcadeButton(
                            text = stringResource(R.string.action_menu),
                            onClick = onBackToMenu,
                            containerColor = SlateCard,
                            shadowColor = DarkInk,
                            contentColor = WarmCream,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_menu_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GadgetCard(
    gadget: GadgetState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when (gadget.type) {
        GadgetType.CAT -> AmberGold
        GadgetType.SODA -> SkyCyan
        GadgetType.ROUTER -> VioletGadget
        GadgetType.MOM -> CoralDanger
    }
    val onCooldown = gadget.cooldownLeft > 0f
    val available = gadget.chargesLeft > 0 && !onCooldown
    val cdFraction = if (gadget.maxCooldown > 0f) (gadget.cooldownLeft / gadget.maxCooldown).coerceIn(0f, 1f) else 0f
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .heightIn(min = 66.dp)
            .clip(shape)
            .background(if (available) SlateCard else SlateCard.copy(alpha = 0.45f))
            .border(
                width = 2.dp,
                color = if (available) accent else SlateCardBorder.copy(alpha = 0.5f),
                shape = shape
            )
            .clickable(enabled = available, onClick = onClick)
            .testTag("gadget_${gadget.type.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        if (onCooldown) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(cdFraction)
                    .height(6.dp)
                    .align(Alignment.BottomStart)
                    .background(AmberGold.copy(alpha = 0.85f))
            )
        }
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = gadget.type.emoji,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = if (onCooldown) "${ceil(gadget.cooldownLeft).toInt()}с" else gadget.type.titleRu,
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    onCooldown -> AmberGold
                    available -> WarmCream
                    else -> SoftSlateText.copy(alpha = 0.5f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (gadget.chargesLeft > 0) accent else DarkInk),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${gadget.chargesLeft}",
                style = MaterialTheme.typography.labelSmall,
                color = if (gadget.chargesLeft > 0) DarkInk else SoftSlateText
            )
        }
    }
}

@Composable
private fun HoldActionPad(
    text: String,
    subtext: String,
    topColor: Color,
    bottomColor: Color,
    textColor: Color,
    isPressed: Boolean,
    onPressChanged: (Boolean) -> Unit,
    onQuickTap: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val drop by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "pad_drop"
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .height(74.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        val startMs = System.currentTimeMillis()
                        onPressChanged(true)
                        tryAwaitRelease()
                        onPressChanged(false)
                        if (System.currentTimeMillis() - startMs < 200L) {
                            onQuickTap()
                        }
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 5.dp)
                .clip(shape)
                .background(bottomColor)
                .border(2.dp, DarkInk.copy(alpha = 0.7f), shape)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = drop)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, topColor.copy(alpha = 0.9f))))
                .border(2.5.dp, Color.White.copy(alpha = 0.35f), shape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
