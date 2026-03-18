package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class CyberpunkMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    override fun draw() {
        val mapImage = loadImage(imagePath)
        mapImage.loadPixels()
        
        val neonColors = intArrayOf(
            color(0, 255, 255),   // Cyan
            color(255, 0, 255),   // Magenta
            color(255, 255, 0),   // Yellow
            color(57, 255, 20)    // Neon Green
        )

        for (i in 0 until mapImage.pixels.size) {
            if (isStreetPixel(mapImage.pixels[i])) {
                mapImage.pixels[i] = neonColors[(Math.random() * neonColors.size).toInt()]
            } else {
                mapImage.pixels[i] = color(10, 10, 25) // Deep Dark Blue
            }
        }
        mapImage.updatePixels()
        
        drawArtFrame()
        image(mapImage, frameThickness + framePadding, frameThickness + framePadding)
        
        // Add some glowing lines/glitch effect
        strokeWeight(2f)
        for (i in 0..10) {
            stroke(neonColors[(Math.random() * neonColors.size).toInt()], 100f)
            val y = (Math.random() * height).toFloat()
            line(0f, y, width.toFloat(), y)
        }

        noLoop()
        drawingFinishedCallback.invoke()
    }

    override val type: SketchArtType
        get() = SketchArtType.CYBERPUNK
}