package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage
import kotlin.math.abs

class WatercolorMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    private var mapImage: PImage? = null
    private val watercolorPalette = intArrayOf(
        0x4400C9FF.toInt(), // Sky Blue
        0x4492FE9D.toInt(), // Light Green
        0x44FFB6C1.toInt(), // Soft Pink
        0x44A29BFE.toInt()  // Soft Purple
    )

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        background(250f, 250f, 245f) // Creamy paper texture
        drawArtFrame()
        loop()
    }

    override fun draw() {
        // Subtle paper grain effect
        if (frameCount == 1) {
            for (i in 0..2000) {
                stroke(0f, 10f)
                point(random(width.toFloat()), random(height.toFloat()))
            }
        }

        mapImage?.let { img ->
            img.loadPixels()
            
            // Draw artistic paint strokes every frame
            val brushDensity = map(abs(tiltX) + abs(tiltY), 0f, 20f, 20f, 80f).toInt()
            
            for (i in 0..brushDensity) {
                val pixelIndex = (Math.random() * img.pixels.size).toInt()
                val pixelColor = img.pixels[pixelIndex]
                
                if (isStreetPixel(pixelColor)) {
                    val baseX = (pixelIndex % img.width).toFloat()
                    val baseY = (pixelIndex / img.width).toFloat()
                    
                    // The "Water" flows with tilt
                    val flowX = tiltX * random(2f, 8f)
                    val flowY = tiltY * random(2f, 8f)
                    
                    noStroke()
                    fill(watercolorPalette[random(watercolorPalette.size.toFloat()).toInt()])
                    
                    pushMatrix()
                    translate(baseX, baseY)
                    rotate(random(TWO_PI))
                    
                    // Blobs of paint that deform with movement
                    val size = random(5f, 15f) + (abs(tiltX) * 2f)
                    ellipse(flowX, flowY, size, size * 0.8f)
                    
                    // Subtle splatter
                    if (random(1f) > 0.98f) {
                        ellipse(flowX * 2, flowY * 2, 2f, 2f)
                    }
                    popMatrix()
                }
            }
        }
    }

    override val type: SketchArtType
        get() = SketchArtType.WATERCOLOR
}