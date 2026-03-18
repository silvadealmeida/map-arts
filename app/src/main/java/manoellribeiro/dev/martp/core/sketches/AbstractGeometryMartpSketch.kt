package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class AbstractGeometryMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    override fun draw() {
        val mapImage = loadImage(imagePath)
        mapImage.loadPixels()
        
        val colorPalette = intArrayOf(
            color(25, 25, 25),   // Black
            color(220, 20, 60),  // Crimson
            color(0, 191, 255),  // Deep Sky Blue
            color(255, 215, 0)   // Gold
        )

        background(245) // Off-white background
        drawArtFrame()
        
        strokeWeight(1f)
        for (i in 0 until mapImage.pixels.size step 15) { // Sampling pixels
            if (isStreetPixel(mapImage.pixels[i])) {
                val x = (i % mapImage.width).toFloat() + frameThickness + framePadding
                val y = (i / mapImage.width).toFloat() + frameThickness + framePadding
                
                fill(colorPalette[(Math.random() * colorPalette.size).toInt()], 180f)
                
                pushMatrix()
                translate(x, y)
                rotate((Math.random() * PI).toFloat())
                
                val shapeType = (Math.random() * 3).toInt()
                when(shapeType) {
                    0 -> rect(0f, 0f, 15f, 5f)
                    1 -> triangle(0f, 0f, 10f, 0f, 5f, 10f)
                    2 -> ellipse(0f, 0f, 8f, 8f)
                }
                popMatrix()
            }
        }

        noLoop()
        drawingFinishedCallback.invoke()
    }

    override val type: SketchArtType
        get() = SketchArtType.ABSTRACT_GEOMETRY
}