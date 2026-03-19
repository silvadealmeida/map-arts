package manoellribeiro.dev.martp.core.components.compose.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

object TwColors {
    val GlassWhite = Color.White.copy(alpha = 0.05f)
    val GlassBorder = Color.White.copy(alpha = 0.12f)
    val PrimaryNeon = Color(0xFF00F2FE)
    val SecondaryNeon = Color(0xFF6200EE)
    val DeepSpace = Color(0xFF0F0F1A)
    val CyberPink = Color(0xFFFF00E0)
}

fun Modifier.twGlass(): Modifier = this
    .clip(RoundedCornerShape(24.dp))
    .background(TwColors.GlassWhite)
    .border(1.dp, TwColors.GlassBorder, RoundedCornerShape(24.dp))

fun Modifier.twNeonBorder(color: Color = TwColors.PrimaryNeon): Modifier = this
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(color, TwColors.SecondaryNeon)
        ),
        shape = RoundedCornerShape(24.dp)
    )

/**
 * Nano Banana Click Effect: Scale down + Haptic feedback
 */
@Composable
fun Modifier.twClickable(onClick: () -> Unit): Modifier {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    
    return this.clickable(
        interactionSource = interactionSource,
        indication = null, // Custom scale effect instead of ripple
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        }
    )
}

fun Modifier.twPadding(all: Int = 16): Modifier = this.padding(all.dp)
