package manoellribeiro.dev.martp.scenes.gallery

import android.graphics.BitmapFactory
import manoellribeiro.dev.martp.core.data.local.entities.MapArtEntity
import kotlin.math.max

data class GalleryArtProfile(
    val mapArt: MapArtEntity,
    val averageBrightness: Float,
    val averageSaturation: Float,
    val keywordSource: String,
)

object GalleryArtClassifier {

    private const val RecentWindowInMillis = 1000L * 60L * 60L * 24L * 30L

    fun buildProfiles(mapArts: List<MapArtEntity>): List<GalleryArtProfile> {
        return mapArts.map { mapArt ->
            val bitmapOptions = BitmapFactory.Options().apply {
                inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
                inSampleSize = 8
            }
            val bitmap = BitmapFactory.decodeFile(mapArt.imagePathLocation, bitmapOptions)
            val imageStats = bitmap?.let { sampledBitmap ->
                val width = sampledBitmap.width
                val height = sampledBitmap.height
                var brightnessSum = 0f
                var saturationSum = 0f
                var pixelCount = 0
                val hsv = FloatArray(3)

                for (x in 0 until width step 2) {
                    for (y in 0 until height step 2) {
                        val pixel = sampledBitmap.getPixel(x, y)
                        val red = android.graphics.Color.red(pixel)
                        val green = android.graphics.Color.green(pixel)
                        val blue = android.graphics.Color.blue(pixel)
                        android.graphics.Color.RGBToHSV(red, green, blue, hsv)
                        brightnessSum += hsv[2]
                        saturationSum += hsv[1]
                        pixelCount += 1
                    }
                }

                sampledBitmap.recycle()
                val normalizedCount = max(pixelCount, 1)
                brightnessSum / normalizedCount to saturationSum / normalizedCount
            } ?: (0.5f to 0.5f)

            GalleryArtProfile(
                mapArt = mapArt,
                averageBrightness = imageStats.first,
                averageSaturation = imageStats.second,
                keywordSource = listOf(mapArt.title, mapArt.description.orEmpty())
                    .joinToString(" ")
                    .lowercase()
            )
        }
    }

    fun applyFilter(
        profiles: List<GalleryArtProfile>,
        filter: GalleryFilter,
        nowInMillis: Long = System.currentTimeMillis()
    ): List<MapArtEntity> {
        return profiles.filter { profile ->
            when (filter) {
                GalleryFilter.ALL -> true
                GalleryFilter.RECENT -> nowInMillis - profile.mapArt.dateInMillis <= RecentWindowInMillis
                GalleryFilter.VIBRANT -> profile.averageSaturation >= 0.55f && profile.averageBrightness >= 0.35f
                GalleryFilter.MONOCHROME -> profile.averageSaturation <= 0.18f
                GalleryFilter.DARK -> profile.averageBrightness <= 0.38f
                GalleryFilter.LIGHT -> profile.averageBrightness >= 0.72f
                GalleryFilter.ABSTRACT -> containsAnyKeyword(
                    profile.keywordSource,
                    "abstract", "abstrato", "pointillism", "pontilhismo", "dots", "geometry", "geometric", "geometria"
                ) || profile.averageSaturation >= 0.5f && profile.averageBrightness in 0.25f..0.7f
                GalleryFilter.URBAN -> containsAnyKeyword(
                    profile.keywordSource,
                    "city", "cidade", "street", "rua", "urban", "downtown", "centro", "avenue", "avenida", "building", "predio"
                )
                GalleryFilter.NATURE -> containsAnyKeyword(
                    profile.keywordSource,
                    "forest", "floresta", "park", "parque", "garden", "jardim", "river", "rio", "beach", "praia", "mountain", "montanha"
                )
            }
        }.map { it.mapArt }
    }

    private fun containsAnyKeyword(source: String, vararg keywords: String): Boolean {
        return keywords.any { keyword -> source.contains(keyword) }
    }
}
