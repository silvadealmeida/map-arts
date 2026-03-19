package manoellribeiro.dev.martp.scenes.chooseArtStyle

import androidx.compose.ui.graphics.Color
import manoellribeiro.dev.martp.core.components.compose.theme.TwColors
import manoellribeiro.dev.martp.core.models.failures.SketchArtType

data class MapArtStyleModel(
    val title: String,
    val description: String,
    val drawableImage: Int,
    val type: SketchArtType,
    val accentColor: Color = TwColors.PrimaryNeon
)
