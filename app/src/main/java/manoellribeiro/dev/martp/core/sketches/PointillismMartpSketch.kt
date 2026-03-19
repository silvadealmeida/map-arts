package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage
import kotlin.math.abs

class PointillismMartpSketch(
    private val horizontalTilesCount: Int,
    private val verticalTilesCount: Int,
    private val padding: Int,
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(
    horizontalTilesCount,
    verticalTilesCount,
    padding,
    canvasWidth,
    canvasHeight,
    imagePath,
    drawingFinishedCallback
) {
    private var mapImage: PImage? = null
    private val dotColors = intArrayOf(
        0xFFCC5803.toInt(), // Deep Orange
        0xFFE2711D.toInt(), // Orange
        0xFFFF9505.toInt(), // Golden
        0xFFF7B733.toInt()  // Yellow
    )

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        background(255f, 201f, 113f) // Canvas Base Color
        drawArtFrame()
        loop()
    }

    override fun draw() {
        mapImage?.let { img ->
            img.loadPixels()
            
            // "Rain" of dots based on tilt
            val dotDensity = map(abs(tiltX) + abs(tiltY), 0f, 20f, 10f, 100f).toInt()
            
            for (i in 0..dotDensity) {
                val x = random(img.width.toFloat())
                val y = random(img.height.toFloat())
                
                val pixelColor = img.get(x.toInt(), y.toInt())
                
                if (isStreetPixel(pixelColor)) {
                    // Wind effect on dots using tilt
                    val windX = tiltX * random(2f, 10f)
                    val windY = tiltY * random(2f, 10f)
                    
                    noStroke()
                    fill(dotColors[random(dotColors.size.toFloat()).toInt()], 200f)
                    
                    val size = random(3f, 8f) + (abs(tiltY) * 0.5f)
                    ellipse(x + windX, y + windY, size, size)
                }
            }
        }
    }

    override val type: SketchArtType
        get() = SketchArtType.POINTILLISM
}