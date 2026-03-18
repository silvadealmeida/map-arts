package manoellribeiro.dev.martp.scenes.chooseArtStyle

import manoellribeiro.dev.martp.core.models.failures.SketchArtType

data class MapArtStyleModel(
    val title: String,
    val description: String,
    val drawableImage: Int,
    val type: SketchArtType
)
