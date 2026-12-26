package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Chunky candy-tactile cartoon button with a real 3D bottom lip and spring bounce press.
 * Measures properly for both wrap-content callers and fixed-size/weighted callers.
 * Guarantees at least 48.dp touch target for accessibility and toddler thumbs.
 */
@Composable
fun TactileButton(
    onClick: () -> Unit,
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(24.dp),
    lipHeight: Dp = 6.dp,
    borderColor: Color = Color.White.copy(alpha = 0.65f),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val offsetY by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight - 1.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "tactile_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "tactile_scale"
    )

    val effectiveFace = if (enabled) containerColor else Color(0xFFBDBDBD)
    val effectiveLip = if (enabled) lipColor else Color(0xFF909090)

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        // 3D Lip Shadow Layer (matches the natural or constrained size of the face Row)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(effectiveLip)
        )

        // Primary Measured & Clickable Face
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                .offset(y = offsetY)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            effectiveFace,
                            effectiveFace
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    color = if (enabled) borderColor else Color.White.copy(alpha = 0.35f),
                    shape = shape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick
                )
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Tactile 3D cartoon surface card used on the Home Screen and Learning Flashcard.
 * Primary content Box drives sizing naturally while the lip matches its bounds.
 */
@Composable
fun TactileSurfaceCard(
    onClick: () -> Unit,
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    lipHeight: Dp = 7.dp,
    borderColor: Color = Color.White.copy(alpha = 0.8f),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val offsetY by animateDpAsState(
        targetValue = if (isPressed) lipHeight - 2.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 850f),
        label = "card_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 850f),
        label = "card_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(bottom = lipHeight),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipHeight)
                .clip(shape)
                .background(lipColor)
        )
        Box(
            modifier = Modifier
                .offset(y = offsetY)
                .clip(shape)
                .background(containerColor)
                .border(width = 3.dp, color = borderColor, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick
                ),
            content = content
        )
    }
}
