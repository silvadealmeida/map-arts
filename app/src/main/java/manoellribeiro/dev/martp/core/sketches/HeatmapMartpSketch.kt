package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage
import kotlin.math.abs
import kotlin.math.sin

class HeatmapMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    private var mapImage: PImage? = null
    private var pulseFactor = 0f

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        mapImage?.loadPixels()
        background(0) // Black void
        drawArtFrame()
        loop()
    }

    override fun draw() {
        // Subtle clear to allow trails
        fill(0f, 0f, 0f, 20f)
        rect(0f, 0f, width.toFloat(), height.toFloat())
        
        pulseFactor += 0.05f
        
        mapImage?.let { img ->
            // In heatmap, we want to see the energy pulse
            val pulse = (sin(pulseFactor) * 2f) + abs(tiltX) + abs(tiltY)
            
            for (i in 0..100) {
                val x = random(img.width.toFloat())
                val y = random(img.height.toFloat())
                
                val pixelColor = img.get(x.toInt(), y.toInt())
                
                if (isStreetPixel(pixelColor)) {
                    // Glow effect with tilt reaction
                    val glowSize = random(15f, 30f) + pulse
                    
                    noStroke()
                    // Thermal colors: Blue (cold) to Red (hot)
                    val lerpVal = map(abs(tiltX) + abs(tiltY), 0f, 20f, 0f, 1f)
                    val heatCol = lerpColor(color(0f, 100f, 255f, 30f), color(255f, 50f, 0f, 30f), lerpVal)
                    
                    fill(heatCol)
                    ellipse(x, y, glowSize, glowSize)
                    
                    // Core white pulse
                    if (random(1f) > 0.95f) {
                        fill(255f, 100f)
                        ellipse(x, y, 2f, 2f)
                    }
                }
            }
        }
    }

    override val type: SketchArtType
        get() = SketchArtType.HEATMAP
}