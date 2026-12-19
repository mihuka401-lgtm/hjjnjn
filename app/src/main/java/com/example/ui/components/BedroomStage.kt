package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BrotherMood
import com.example.game.FloatingPopup
import com.example.game.GadgetType
import com.example.game.RandomEventType
import com.example.game.StagePickup
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.DarkInk
import com.example.ui.theme.DiamondBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldMine
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.WarmCream
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BedroomStage(
    mood: BrotherMood,
    speech: String,
    activeGadget: GadgetType?,
    activeEvent: RandomEventType?,
    captureProgress: Float,
    suspicion: Float,
    isGrabbing: Boolean,
    isHiding: Boolean,
    watchProgress: Float,
    shakeTick: Int,
    dangerFlashTick: Int,
    successFlashTick: Int,
    pickups: List<StagePickup>,
    onPickupClick: (Long) -> Unit,
    popups: List<FloatingPopup>,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }
    val greenFlashAlpha = remember { Animatable(0f) }

    LaunchedEffect(shakeTick) {
        if (shakeTick > 0) {
            for (v in listOf(18f, -16f, 12f, -8f, 4f, 0f)) {
                shake.animateTo(v, tween(38, easing = LinearEasing))
            }
        }
    }

    LaunchedEffect(dangerFlashTick) {
        if (dangerFlashTick > 0) {
            flashAlpha.snapTo(0.55f)
            flashAlpha.animateTo(0f, tween(380))
        }
    }

    LaunchedEffect(successFlashTick) {
        if (successFlashTick > 0) {
            greenFlashAlpha.snapTo(0.32f)
            greenFlashAlpha.animateTo(0f, tween(320))
        }
    }

    val inf = rememberInfiniteTransition(label = "stage_idle")
    val bob by inf.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(880, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val beamPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Restart),
        label = "beam_phase"
    )

    val sneakFraction by animateFloatAsState(
        targetValue = when {
            isHiding -> 0f
            isGrabbing -> 0.56f + (captureProgress / 100f) * 0.34f
            else -> (captureProgress / 100f) * 0.32f
        },
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.78f),
        label = "sneak_fraction"
    )

    val moodAccent = when (mood) {
        BrotherMood.FOCUSED -> SkyCyan
        BrotherMood.SUSPICIOUS -> AmberGold
        BrotherMood.WATCHING -> CoralDanger
        BrotherMood.DISTRACTED -> EmeraldMine
        BrotherMood.GONE -> EmeraldMine
    }

    val borderShape = RoundedCornerShape(24.dp)

    BoxWithConstraints(
        modifier = modifier
            .offset { IntOffset(shake.value.roundToInt(), 0) }
            .clip(borderShape)
            .border(2.5.dp, moodAccent.copy(alpha = 0.85f), borderShape)
            .background(NightIndigo)
    ) {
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
                        listOf(
                            NightIndigo.copy(alpha = 0.58f),
                            Color.Transparent,
                            Color.Transparent,
                            NightIndigo.copy(alpha = 0.50f)
                        )
                    )
                )
        )

        // Dynamic live characters, vision cone, capture beam, gadget bursts & monitor overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Mini glowing monitor overlay showing Minecraft loading progress!
            val monLeft = w * 0.47f
            val monTop = h * 0.44f
            val monW = w * 0.24f
            val monH = h * 0.145f
            drawMonitorScreenOverlay(monLeft, monTop, monW, monH, captureProgress, mood)

            // Sweeping vision cone when brother is suspicious or watching!
            if (mood == BrotherMood.SUSPICIOUS || mood == BrotherMood.WATCHING) {
                drawBrotherVisionCone(
                    originX = w * 0.31f,
                    originY = h * 0.54f,
                    width = w,
                    height = h,
                    isWatching = mood == BrotherMood.WATCHING,
                    watchProgress = watchProgress
                )
            }

            // Capture tether laser beam while grabbing PC
            if (isGrabbing && !isHiding) {
                val playerX = w * (0.84f + (0.56f - 0.84f) * sneakFraction) - 24f
                val playerY = h * 0.77f
                val pcX = monLeft + monW * 0.5f
                val pcY = monTop + monH * 0.6f
                drawLine(
                    color = EmeraldGlow.copy(alpha = 0.82f),
                    start = Offset(playerX, playerY),
                    end = Offset(pcX, pcY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), -beamPhase)
                )
                drawCircle(
                    color = EmeraldMine.copy(alpha = 0.35f),
                    radius = 18f * pulse,
                    center = Offset(pcX, pcY)
                )
            }

            // Brother character (seated at desk when not GONE)
            if (mood != BrotherMood.GONE) {
                drawBrotherCharacter(
                    centerX = w * 0.29f,
                    baseY = h * 0.72f,
                    scale = minOf(w, h) * 0.0028f,
                    mood = mood,
                    bob = bob,
                    suspicion = suspicion
                )
            }

            // Younger brother (YOU!) sneaking from behind the potted plant on right
            drawPlayerCharacter(
                startX = w * 0.84f,
                targetX = w * 0.56f,
                baseY = h * 0.86f,
                sneak = sneakFraction,
                hiding = isHiding,
                grabbing = isGrabbing,
                bob = bob,
                scale = minOf(w, h) * 0.0025f
            )

            // Active gadget animated wave bursts
            if (activeGadget != null) {
                val gx = when (activeGadget) {
                    GadgetType.CAT -> w * 0.74f
                    GadgetType.SODA -> w * 0.18f
                    GadgetType.ROUTER -> w * 0.40f
                    GadgetType.MOM -> w * 0.14f
                }
                val gy = when (activeGadget) {
                    GadgetType.CAT -> h * 0.22f
                    GadgetType.SODA -> h * 0.36f
                    GadgetType.ROUTER -> h * 0.36f
                    GadgetType.MOM -> h * 0.20f
                }
                val burstColor = when (activeGadget) {
                    GadgetType.CAT -> AmberGold
                    GadgetType.SODA -> SkyCyan
                    GadgetType.ROUTER -> Color(0xFFA77BFF)
                    GadgetType.MOM -> CoralDanger
                }
                for (ring in 1..2) {
                    drawCircle(
                        color = burstColor.copy(alpha = (0.48f / ring)),
                        radius = (26f + ring * 22f) * pulse,
                        center = Offset(gx, gy),
                        style = Stroke(width = 4.5f)
                    )
                }
                // Rising fizz bubbles for soda
                if (activeGadget == GadgetType.SODA) {
                    for (i in 0..4) {
                        val ox = (i - 2) * 16f
                        val oy = -((beamPhase + i * 11f) % 42f)
                        drawCircle(color = WarmCream.copy(alpha = 0.75f), radius = 6f, center = Offset(gx + ox, gy + oy))
                    }
                }
            }
        }

        // Top Brother status pill, Speech Bubble & Random Event Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkInk.copy(alpha = 0.86f),
                    modifier = Modifier.border(2.dp, moodAccent, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(moodAccent)
                        )
                        Text(
                            text = mood.statusRu,
                            style = MaterialTheme.typography.labelLarge,
                            color = moodAccent
                        )
                    }
                }

                if (mood == BrotherMood.SUSPICIOUS || mood == BrotherMood.WATCHING) {
                    Surface(
                        shape = CircleShape,
                        color = if (mood == BrotherMood.WATCHING) CoralDanger else AmberGold,
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = if (mood == BrotherMood.WATCHING) "!" else "?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DarkInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                } else if (activeGadget != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldMine,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${activeGadget.emoji} ${activeGadget.titleRu}!",
                            style = MaterialTheme.typography.labelLarge,
                            color = DarkInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Telegraph countdown bar when brother is about to look back
            if (mood == BrotherMood.SUSPICIOUS || mood == BrotherMood.WATCHING) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkInk.copy(alpha = 0.78f))
                        .border(1.5.dp, moodAccent, RoundedCornerShape(6.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(watchProgress.coerceIn(0f, 1f))
                            .padding(vertical = 3.5.dp)
                            .background(moodAccent)
                    )
                }
            }

            // Dynamic Random Event Pill
            AnimatedVisibility(
                visible = activeEvent != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = fadeOut()
            ) {
                if (activeEvent != null) {
                    val evColor = if (activeEvent.isPositive) EmeraldMine else CoralDanger
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DarkInk.copy(alpha = 0.9f),
                        border = BorderStroke(2.dp, evColor),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "${activeEvent.emoji} ${activeEvent.titleRu} — ${activeEvent.subtitleRu}",
                            style = MaterialTheme.typography.labelMedium,
                            color = evColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            ComicSpeechBubble(
                text = speech,
                accentColor = moodAccent,
                modifier = Modifier.align(Alignment.Start)
            )
        }

        // Interactive Tappable Bonus Pickup Orbs in the Bedroom!
        pickups.forEach { pickup ->
            val bobDp = (bob * 6f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = maxWidth * pickup.xFraction - 24.dp,
                        y = maxHeight * pickup.yFraction + bobDp
                    )
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(AmberGold.copy(alpha = 0.95f), DiamondBlue.copy(alpha = 0.7f))
                        )
                    )
                    .border(2.5.dp, WarmCream, CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPickupClick(pickup.id)
                    }
                    .padding(10.dp)
                    .testTag("stage_pickup_${pickup.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pickup.kind.emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        // Player state pill at bottom right when hiding or sneaking
        AnimatedVisibility(
            visible = isHiding || isGrabbing,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isHiding) SkyCyan else EmeraldMine,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = if (isHiding) "🌿 Спрятался!" else "🤫 Крадусь…",
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkInk,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Floating popups (+%, МЯУ!, АЙ!)
        popups.forEach { popup ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(
                        x = maxWidth * popup.xFraction.coerceIn(0.08f, 0.65f),
                        y = maxHeight * popup.yFraction.coerceIn(0.18f, 0.72f)
                    )
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (popup.isPositive) EmeraldMine else CoralDanger,
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = popup.text,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (popup.isPositive) DarkInk else WarmCream,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Emerald success pulse when using gadget or grabbing pickup
        if (greenFlashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EmeraldMine.copy(alpha = greenFlashAlpha.value))
            )
        }

        // Danger red vignette flash on caught / watching
        val watchingTint = if (mood == BrotherMood.WATCHING) 0.22f else 0f
        val totalAlpha = maxOf(flashAlpha.value, watchingTint)
        if (totalAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CoralDanger.copy(alpha = totalAlpha))
            )
        }
    }
}

private fun DrawScope.drawBrotherVisionCone(
    originX: Float,
    originY: Float,
    width: Float,
    height: Float,
    isWatching: Boolean,
    watchProgress: Float
) {
    val color = if (isWatching) CoralDanger else AmberGold
    val reach = width * (0.32f + watchProgress * 0.34f)
    val spreadY = height * (0.14f + watchProgress * 0.14f)
    val path = Path().apply {
        moveTo(originX, originY)
        lineTo(originX + reach, originY - spreadY * 0.4f)
        lineTo(originX + reach, originY + spreadY)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.horizontalGradient(
            colors = listOf(color.copy(alpha = if (isWatching) 0.42f else 0.28f), color.copy(alpha = 0.04f)),
            startX = originX,
            endX = originX + reach
        )
    )
}

private fun DrawScope.drawMonitorScreenOverlay(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    captureProgress: Float,
    mood: BrotherMood
) {
    val ratio = (captureProgress / 100f).coerceIn(0f, 1f)
    val bg = when {
        ratio > 0.65f -> Color(0xFF2DC653)
        mood == BrotherMood.GONE -> Color(0xFF2B6CB0)
        else -> Color(0xFF1F2B47)
    }
    drawRoundRect(
        color = bg.copy(alpha = 0.85f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f, 6f)
    )
    if (ratio > 0.10f) {
        val cols = 4
        val blockW = (width - 10f) / cols
        val filledCols = (ratio * cols).toInt().coerceAtLeast(1)
        for (c in 0 until filledCols) {
            val bx = left + 5f + c * blockW
            val by = top + height * 0.52f
            drawRect(
                color = Color(0xFF38D46A),
                topLeft = Offset(bx + 1f, by),
                size = Size(blockW - 2f, height * 0.36f)
            )
            drawRect(
                color = Color(0xFF8B5A2B),
                topLeft = Offset(bx + 1f, by + height * 0.14f),
                size = Size(blockW - 2f, height * 0.22f)
            )
        }
        drawRect(
            color = Color(0xFFFFD166),
            topLeft = Offset(left + width * 0.72f, top + height * 0.16f),
            size = Size(height * 0.2f, height * 0.2f)
        )
    }
}

private fun DrawScope.drawBrotherCharacter(
    centerX: Float,
    baseY: Float,
    scale: Float,
    mood: BrotherMood,
    bob: Float,
    suspicion: Float
) {
    val s = scale.coerceAtLeast(0.7f)
    val bobPx = bob * 4f * s
    val isLooking = mood == BrotherMood.WATCHING
    val isSusp = mood == BrotherMood.SUSPICIOUS
    val isDistracted = mood == BrotherMood.DISTRACTED

    val torsoColor = if (suspicion > 70f) Color(0xFF4A2535) else Color(0xFF283556)
    drawRoundRect(
        color = DarkInk,
        topLeft = Offset(centerX - 38f * s, baseY - 104f * s + bobPx),
        size = Size(76f * s, 94f * s),
        cornerRadius = CornerRadius(24f * s, 24f * s)
    )
    drawRoundRect(
        color = torsoColor,
        topLeft = Offset(centerX - 34f * s, baseY - 100f * s + bobPx),
        size = Size(68f * s, 86f * s),
        cornerRadius = CornerRadius(20f * s, 20f * s)
    )

    val headShiftX = when {
        isLooking -> 12f * s
        isSusp -> 7f * s
        isDistracted -> 16f * s
        else -> 0f
    }
    val headCenter = Offset(centerX + headShiftX, baseY - 134f * s + bobPx)
    drawCircle(color = DarkInk, radius = 37f * s, center = headCenter)
    val faceColor = if (isLooking || isSusp) Color(0xFFFFCBA4) else Color(0xFF3E2922)
    drawCircle(color = faceColor, radius = 33f * s, center = headCenter)

    drawCircle(color = Color(0xFF3A241D), radius = 24f * s, center = Offset(headCenter.x - 10f * s, headCenter.y - 22f * s))
    drawCircle(color = Color(0xFF3A241D), radius = 19f * s, center = Offset(headCenter.x + 12f * s, headCenter.y - 24f * s))

    drawArc(
        color = Color(0xFFFF6B35),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(headCenter.x - 36f * s, headCenter.y - 38f * s),
        size = Size(72f * s, 68f * s),
        style = Stroke(width = 9f * s, cap = StrokeCap.Round)
    )
    drawRoundRect(
        color = Color(0xFF1F2A44),
        topLeft = Offset(headCenter.x - 42f * s, headCenter.y - 12f * s),
        size = Size(16f * s, 30f * s),
        cornerRadius = CornerRadius(8f * s, 8f * s)
    )
    drawRoundRect(
        color = Color(0xFF42C8F5),
        topLeft = Offset(headCenter.x - 39f * s, headCenter.y - 6f * s),
        size = Size(10f * s, 18f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )

    if (isLooking || isSusp) {
        val eyeColor = if (isLooking) CoralDanger else DarkInk
        drawCircle(color = WarmCream, radius = 7f * s, center = Offset(headCenter.x - 4f * s, headCenter.y - 4f * s))
        drawCircle(color = WarmCream, radius = 7f * s, center = Offset(headCenter.x + 14f * s, headCenter.y - 4f * s))
        drawCircle(color = eyeColor, radius = 3.5f * s, center = Offset(headCenter.x - 2f * s, headCenter.y - 3f * s))
        drawCircle(color = eyeColor, radius = 3.5f * s, center = Offset(headCenter.x + 16f * s, headCenter.y - 3f * s))
        drawLine(color = DarkInk, start = Offset(headCenter.x - 11f * s, headCenter.y - 14f * s), end = Offset(headCenter.x + 2f * s, headCenter.y - 10f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
        drawLine(color = DarkInk, start = Offset(headCenter.x + 21f * s, headCenter.y - 14f * s), end = Offset(headCenter.x + 8f * s, headCenter.y - 10f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
        drawLine(color = DarkInk, start = Offset(headCenter.x - 2f * s, headCenter.y + 13f * s), end = Offset(headCenter.x + 12f * s, headCenter.y + (if (isLooking) 9f else 14f) * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
    } else if (isDistracted) {
        val angle = bob * 0.4f
        drawCircle(color = AmberGold, radius = 6f * s, center = Offset(headCenter.x - 26f * s + sin(angle) * 6f, headCenter.y - 44f * s))
        drawCircle(color = SkyCyan, radius = 5f * s, center = Offset(headCenter.x + 28f * s - sin(angle) * 6f, headCenter.y - 40f * s))
    }

    if (suspicion > 65f) {
        drawCircle(
            color = CoralDanger.copy(alpha = 0.65f),
            radius = (8f + bob.coerceAtLeast(0f) * 6f) * s,
            center = Offset(headCenter.x + 34f * s, headCenter.y - 32f * s)
        )
    }
}

private fun DrawScope.drawPlayerCharacter(
    startX: Float,
    targetX: Float,
    baseY: Float,
    sneak: Float,
    hiding: Boolean,
    grabbing: Boolean,
    bob: Float,
    scale: Float
) {
    val s = scale.coerceAtLeast(0.7f)
    val x = startX + (targetX - startX) * sneak.coerceIn(0f, 1f)
    val hideDrop = if (hiding) 38f * s else 0f
    val y = baseY + hideDrop + (if (grabbing) bob * 6f * s else bob * 2.5f * s)

    // Dust puffs behind sneaking feet
    if (grabbing && !hiding) {
        drawCircle(color = WarmCream.copy(alpha = 0.38f), radius = (9f + bob.coerceAtLeast(0f) * 5f) * s, center = Offset(x + 38f * s, y - 4f * s))
        drawCircle(color = WarmCream.copy(alpha = 0.24f), radius = 7f * s, center = Offset(x + 56f * s, y - 10f * s))
    }

    drawRoundRect(color = DarkInk, topLeft = Offset(x - 30f * s, y - 78f * s), size = Size(60f * s, 72f * s), cornerRadius = CornerRadius(20f * s, 20f * s))
    drawRoundRect(color = EmeraldMine, topLeft = Offset(x - 26f * s, y - 74f * s), size = Size(52f * s, 64f * s), cornerRadius = CornerRadius(17f * s, 17f * s))

    val headCenter = Offset(x, y - 102f * s)
    drawCircle(color = DarkInk, radius = 32f * s, center = headCenter)
    drawCircle(color = Color(0xFFFFD5B4), radius = 28f * s, center = headCenter)
    drawCircle(color = Color(0xFFE9A944), radius = 20f * s, center = Offset(headCenter.x + 4f * s, headCenter.y - 18f * s))
    drawCircle(color = Color(0xFFE9A944), radius = 15f * s, center = Offset(headCenter.x - 14f * s, headCenter.y - 16f * s))
    drawCircle(color = DarkInk, radius = 4f * s, center = Offset(headCenter.x - 12f * s, headCenter.y - 2f * s))
    drawCircle(color = DarkInk, radius = 4f * s, center = Offset(headCenter.x + 2f * s, headCenter.y - 2f * s))
    drawArc(
        color = DarkInk,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(headCenter.x - 14f * s, headCenter.y + 4f * s),
        size = Size(18f * s, 12f * s),
        style = Stroke(width = 3f * s, cap = StrokeCap.Round)
    )

    if (grabbing) {
        drawLine(color = DarkInk, start = Offset(x - 18f * s, y - 54f * s), end = Offset(x - 54f * s, y - 64f * s), strokeWidth = 14f * s, cap = StrokeCap.Round)
        drawLine(color = Color(0xFFFFD5B4), start = Offset(x - 20f * s, y - 54f * s), end = Offset(x - 52f * s, y - 64f * s), strokeWidth = 9f * s, cap = StrokeCap.Round)
    }

    if (hiding) {
        drawCircle(color = Color(0xFF1E6E3E), radius = 34f * s, center = Offset(x + 6f * s, y - 46f * s))
        drawCircle(color = Color(0xFF2EA056), radius = 28f * s, center = Offset(x - 18f * s, y - 34f * s))
    }
}
