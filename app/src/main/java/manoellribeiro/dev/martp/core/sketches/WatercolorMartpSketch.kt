package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class WatercolorMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    private var mapImage: PImage? = null
    private val watercolorPalette = intArrayOf(
        0x6487CEEB.toInt(), // Sky Blue (with alpha)
        0x64FFB6C1.toInt(), // Light Pink
        0x6498FB98.toInt(), // Pale Green
        0x64DDA0DD.toInt()  // Plum
    )

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        background(255) // White paper background
        drawArtFrame()
        loop()
    }

    override fun draw() {
        // We don't clear the background every frame to create an "accumulation" effect like paint
        
        mapImage?.let { img ->
            img.loadPixels()
            
            // Draw a few "drops" every frame
            for (i in 0..50) {
                val pixelIndex = (Math.random() * img.pixels.size).toInt()
                if (isStreetPixel(img.pixels[pixelIndex])) {
                    val baseX = (pixelIndex % img.width).toFloat() + frameThickness + framePadding
                    val baseY = (pixelIndex / img.width).toFloat() + frameThickness + framePadding
                    
                    // Tilt influences where the "water" flows
                    val flowX = tiltX * 2f
                    val flowY = tiltY * 2f
                    
                    noStroke()
                    fill(watercolorPalette[(Math.random() * watercolorPalette.size).toInt()])
                    
                    pushMatrix()
                    translate(baseX + flowX, baseY + flowY)
                    val size = (Math.random() * 12 + 4).toFloat()
                    ellipse(0f, 0f, size, size)
                    popMatrix()
                }
            }
        }
    }

    override val type: SketchArtType
        get() = SketchArtType.WATERCOLOR
}