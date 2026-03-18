package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class WatercolorMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    override fun draw() {
        val mapImage = loadImage(imagePath)
        mapImage.loadPixels()
        
        val watercolorPalette = intArrayOf(
            color(135, 206, 235, 100), // Sky Blue
            color(255, 182, 193, 100), // Light Pink
            color(152, 251, 152, 100), // Pale Green
            color(221, 160, 221, 100)  // Plum
        )

        background(255) // White paper background
        drawArtFrame()
        
        // Simulating watercolor bleeding
        noStroke()
        for (i in 0 until mapImage.pixels.size) {
            if (isStreetPixel(mapImage.pixels[i])) {
                val x = (i % mapImage.width).toFloat() + frameThickness + framePadding
                val y = (i / mapImage.width).toFloat() + frameThickness + framePadding
                
                fill(watercolorPalette[(Math.random() * watercolorPalette.size).toInt()])
                ellipse(x, y, (Math.random() * 8 + 4).toFloat(), (Math.random() * 8 + 4).toFloat())
            }
        }

        noLoop()
        drawingFinishedCallback.invoke()
    }

    override val type: SketchArtType
        get() = SketchArtType.WATERCOLOR
}