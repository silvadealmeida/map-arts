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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import manoellribeiro.dev.martp.R

// ─── "Artistic Elegance" Design System ──────────────────────────────────────
// Inspired by the Digital Gallerist concept: editorial, premium, art-first.

object ArtColors {
    // Primary: Deep Indigo
    val Primary = Color(0xFF0B1A7D)
    val PrimaryContainer = Color(0xFF283593)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFF9AA5FF)
    val PrimaryFixedDim = Color(0xFFBCC2FF)

    // Secondary
    val Secondary = Color(0xFF575C82)
    val SecondaryContainer = Color(0xFFCED1FE)
    val OnSecondary = Color(0xFFFFFFFF)

    // Tertiary: Vibrant Gold (creative spark)
    val Tertiary = Color(0xFF735C00)
    val TertiaryContainer = Color(0xFFCCA730)
    val TertiaryFixedDim = Color(0xFFE9C349)
    val OnTertiary = Color(0xFFFFFFFF)
    val OnTertiaryContainer = Color(0xFF4E3D00)

    // Surfaces (tonal layering)
    val Surface = Color(0xFFFBF8FF)
    val SurfaceContainerLowest = Color(0xFFFFFFFF)
    val SurfaceContainerLow = Color(0xFFF5F2FB)
    val SurfaceContainer = Color(0xFFEFEDF5)
    val SurfaceContainerHigh = Color(0xFFE9E7F0)
    val SurfaceContainerHighest = Color(0xFFE4E1EA)
    val SurfaceDim = Color(0xFFDBD9E1)

    // On-Surface
    val OnSurface = Color(0xFF1B1B21)
    val OnSurfaceVariant = Color(0xFF454652)
    val OnBackground = Color(0xFF1B1B21)

    // Outline
    val Outline = Color(0xFF767683)
    val OutlineVariant = Color(0xFFC6C5D4)

    // Error
    val Error = Color(0xFFBA1A1A)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnError = Color(0xFFFFFFFF)

    // Inverse
    val InverseSurface = Color(0xFF303036)
    val InverseOnSurface = Color(0xFFF2EFF8)
    val InversePrimary = Color(0xFFBCC2FF)

    // Surface Tint
    val SurfaceTint = Color(0xFF4955B3)
}

// Legacy alias so existing code still compiles
object TwColors {
    val GlassWhite = Color.White.copy(alpha = 0.05f)
    val GlassBorder = Color.White.copy(alpha = 0.12f)
    val PrimaryNeon = ArtColors.Primary
    val SecondaryNeon = ArtColors.PrimaryContainer
    val DeepSpace = ArtColors.Surface
    val CyberPink = ArtColors.TertiaryContainer
}

// ─── Typography ─────────────────────────────────────────────────────────────

val NunitoFamily = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_light, FontWeight.Light),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semi_bold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extra_bold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black),
    Font(R.font.nunito_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.nunito_bold_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.nunito_black_italic, FontWeight.Black, FontStyle.Italic),
)

// ─── Modifier Extensions ────────────────────────────────────────────────────

fun Modifier.twGlass(): Modifier = this
    .clip(RoundedCornerShape(16.dp))
    .background(ArtColors.SurfaceContainerLow.copy(alpha = 0.8f))

fun Modifier.twNeonBorder(color: Color = ArtColors.Primary): Modifier = this

fun Modifier.twPadding(all: Int = 16): Modifier = this.padding(all.dp)

// Premium card surface: soft tonal lift
fun Modifier.artCard(): Modifier = this
    .clip(RoundedCornerShape(16.dp))
    .background(ArtColors.SurfaceContainerLowest)

// Scrim gradient for text over images
fun artScrimBrush(): Brush = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        ArtColors.Primary.copy(alpha = 0.8f)
    )
)
