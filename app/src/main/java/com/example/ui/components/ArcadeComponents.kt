package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkInk
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.WarmCream

@Composable
fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    shadowColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(stiffness = 600f),
        label = "btn_offset"
    )
    val shape = RoundedCornerShape(18.dp)
    val actualContainer = if (enabled) containerColor else SlateCard
    val actualShadow = if (enabled) shadowColor else DarkInk
    val actualContent = if (enabled) contentColor else WarmCream.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .heightIn(min = height)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        // Bottom 3D bevel shadow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = 5.dp)
                .clip(shape)
                .background(actualShadow)
                .border(1.5.dp, DarkInk.copy(alpha = 0.65f), shape)
        )
        // Main top face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            actualContainer.copy(alpha = 1f),
                            actualContainer.copy(alpha = 0.88f)
                        )
                    )
                )
                .border(2.dp, Color.White.copy(alpha = if (enabled) 0.28f else 0.08f), shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = actualContent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = actualContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HudPill(
    modifier: Modifier = Modifier,
    borderColor: Color = SlateCardBorder,
    backgroundColor: Color = SlateCard.copy(alpha = 0.88f),
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            content = content
        )
    }
}

@Composable
fun GameProgressBar(
    label: String,
    valuePercent: Float,
    fillStartColor: Color,
    fillEndColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trackColor: Color = DarkInk.copy(alpha = 0.78f),
    trailingText: String = "${valuePercent.toInt()}%"
) {
    val animatedFill by animateFloatAsState(
        targetValue = (valuePercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.82f),
        label = "bar_fill"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fillEndColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmCream
                )
            }
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelLarge,
                color = fillEndColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(trackColor)
                .border(1.5.dp, SlateCardBorder, RoundedCornerShape(8.dp))
        ) {
            if (animatedFill > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(listOf(fillStartColor, fillEndColor))
                        )
                )
                // Glossy top highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .height(5.dp)
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                        .background(Color.White.copy(alpha = 0.28f))
                )
            }
        }
    }
}

@Composable
fun ComicSpeechBubble(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = WarmCream,
        border = BorderStroke(2.5.dp, accentColor),
        shadowElevation = 6.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = DarkInk,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StarBadge(
    filled: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (filled) Color(0xFFFFC84A) else SlateCard)
            .border(1.5.dp, if (filled) Color(0xFFFFE59A) else SlateCardBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (filled) "★" else "☆",
            style = MaterialTheme.typography.labelSmall,
            color = if (filled) DarkInk else WarmCream.copy(alpha = 0.35f)
        )
    }
}
