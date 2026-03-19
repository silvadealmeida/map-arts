package manoellribeiro.dev.martp.core.sketches

import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import processing.core.PImage

class CyberpunkMartpSketch(
    private val canvasWidth: Float = 640.0F,
    private val canvasHeight: Float = 640.0F,
    private val imagePath: String,
    private val drawingFinishedCallback: () -> Unit
) : MartpSketch(0, 0, 0, canvasWidth, canvasHeight, imagePath, drawingFinishedCallback) {

    private var mapImage: PImage? = null
    private val neonColors = intArrayOf(
        0xFF00FFFF.toInt(), // Cyan
        0xFFFF00FF.toInt(), // Magenta
        0xFFFFFF00.toInt(), // Yellow
        0xFF39FF14.toInt()  // Neon Green
    )

    override fun setup() {
        super.setup()
        mapImage = loadImage(imagePath)
        mapImage?.loadPixels()
        
        for (i in 0 until (mapImage?.pixels?.size ?: 0)) {
            if (isStreetPixel(mapImage?.pixels?.get(i) ?: 0)) {
                mapImage?.pixels?.set(i, neonColors[(Math.random() * neonColors.size).toInt()])
            } else {
                mapImage?.pixels?.set(i, color(10, 10, 25)) 
            }
        }
        mapImage?.updatePixels()
        loop() // Enable continuous drawing for sensor interaction
    }

    override fun draw() {
        background(10f, 10f, 25f)
        drawArtFrame()
        
        mapImage?.let {
            image(it, frameThickness + framePadding, frameThickness + framePadding)
        }
        
        // Glitch/Glow effect reactive to tilt
        strokeWeight(2f)
        val glitchIntensity = map(abs(tiltX) + abs(tiltY), 0f, 20f, 2f, 20f)
        
        for (i in 0..glitchIntensity.toInt()) {
            stroke(neonColors[(Math.random() * neonColors.size).toInt()], 150f)
            // Lines move according to tiltX and tiltY
            val xOffset = tiltX * 5f
            val yOffset = tiltY * 5f
            val y = (Math.random() * height).toFloat()
            line(xOffset, y, width.toFloat() + xOffset, y + yOffset)
        }
        
        // Static frame after some time or on request? 
        // For now, keep it interactive in preview
    }

    override val type: SketchArtType
        get() = SketchArtType.CYBERPUNK
}