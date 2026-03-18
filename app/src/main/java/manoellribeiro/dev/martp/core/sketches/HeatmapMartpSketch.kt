package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class HeatmapMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    override fun draw() {
        val mapImage = loadImage(imagePath)
        mapImage.loadPixels()
        
        background(0) // Black background
        drawArtFrame()
        
        loadPixels()
        for (i in 0 until mapImage.pixels.size) {
            if (isStreetPixel(mapImage.pixels[i])) {
                val x = (i % mapImage.width).toFloat() + frameThickness + framePadding
                val y = (i / mapImage.width).toFloat() + frameThickness + framePadding
                
                // Drawing a glowing heat point
                for (r in 10 downTo 1) {
                    val alpha = map(r.toFloat(), 0f, 10f, 0f, 50f)
                    val colorHeat = lerpColor(color(0, 0, 255), color(255, 0, 0), map(r.toFloat(), 10f, 1f, 0f, 1f))
                    noStroke()
                    fill(colorHeat, alpha)
                    ellipse(x, y, r.toFloat() * 2, r.toFloat() * 2)
                }
            }
        }

        noLoop()
        drawingFinishedCallback.invoke()
    }

    override val type: SketchArtType
        get() = SketchArtType.HEATMAP
}