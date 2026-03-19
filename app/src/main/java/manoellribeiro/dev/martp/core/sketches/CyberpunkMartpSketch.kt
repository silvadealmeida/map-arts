package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage
import kotlin.math.abs
import kotlin.math.sin

class CyberpunkMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    private var mapImage: PImage? = null
    private val neonColors = intArrayOf(
        0xFF00F2FE.toInt(), // Cyan (TwColors.PrimaryNeon)
        0xFF6200EE.toInt(), // Purple (TwColors.SecondaryNeon)
        0xFFFF00E0.toInt(), // Cyber Pink
        0xFF39FF14.toInt()  // Neon Green
    )

    private var offsetTime = 0f

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        mapImage?.loadPixels()
        
        // Initial pixel manipulation to highlight "streets"
        for (i in 0 until (mapImage?.pixels?.size ?: 0)) {
            val pix = mapImage?.pixels?.get(i) ?: 0
            if (isStreetPixel(pix)) {
                // Keep original data but we will glow it in draw()
            } else {
                mapImage?.pixels?.set(i, color(15f, 15f, 30f)) // Deep space background
            }
        }
        mapImage?.updatePixels()
        loop()
    }

    override fun draw() {
        background(15f, 15f, 30f)
        
        // 1. Draw the "Base" Map with a subtle blue tint
        tint(100f, 150f, 255f, 180f)
        mapImage?.let {
            image(it, 0f, 0f, width.toFloat(), height.toFloat())
        }
        noTint()

        // 2. Liquid Shader Effect: Generative "Data Streams"
        // Reactive to tiltX and tiltY (Accelerometer)
        offsetTime += 0.05f
        
        strokeWeight(1.5f)
        val streamCount = map(abs(tiltX) + abs(tiltY), 0f, 20f, 5f, 25f).toInt()
        
        for (i in 0 until streamCount) {
            val col = neonColors[i % neonColors.size]
            stroke(col, 180f)
            
            // Generate a flowing path based on noise and sensors
            val xStart = (noise(i.toFloat(), offsetTime * 0.2f) * width)
            val yStart = 0f
            
            // The "tilt" influences the curve of the data stream
            val drift = tiltX * 10f
            val flowSpeed = map(abs(tiltY), 0f, 10f, 5f, 20f)
            
            beginShape()
            noFill()
            for (y in 0..height.toInt() step 20) {
                val wave = sin(offsetTime + (y * 0.01f)) * (10f + abs(tiltX) * 5f)
                val x = xStart + wave + (y * (tiltX * 0.05f))
                vertex(x, y.toFloat())
            }
            endShape()
        }

        // 3. Holographic Glitch (Occasional)
        if (random(1f) > 0.95f) {
            val h = random(10f, 50f)
            val y = random(height.toFloat())
            copy(0, y.toInt(), width, h.toInt(), (tiltX * 2).toInt(), y.toInt(), width, h.toInt())
            stroke(255f, 100f)
            line(0f, y, width.toFloat(), y)
        }

        // Draw Frame last
        drawArtFrame()
    }

    override val type: SketchArtType
        get() = SketchArtType.CYBERPUNK
}