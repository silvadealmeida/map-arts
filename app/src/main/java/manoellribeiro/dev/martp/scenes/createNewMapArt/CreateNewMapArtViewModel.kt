package manoellribeiro.dev.martp.scenes.createNewMapArt

import android.graphics.*
import android.location.Location
import android.util.Log
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.TwColors
import manoellribeiro.dev.martp.core.data.local.MartpDatabase
import manoellribeiro.dev.martp.core.data.local.entities.MapArtEntity
import manoellribeiro.dev.martp.core.data.repositories.MartpRepository
import manoellribeiro.dev.martp.core.models.failures.Failure
import manoellribeiro.dev.martp.core.services.LocationService
import manoellribeiro.dev.martp.core.sketches.MartpSketch
import java.io.File
import java.io.FileOutputStream
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CreateNewMapArtViewModel @Inject constructor(
    private val repository: MartpRepository,
    private val locationService: LocationService,
): ViewModel() {

    private val _state: MutableLiveData<CreateNewMapArtUiState> = MutableLiveData()
    val state: LiveData<CreateNewMapArtUiState> = _state

    private fun emitNewState(newState: CreateNewMapArtUiState) {
        _state.value = newState
    }

    private var currentArtLocation: Location? = null

    suspend fun startToGenerateMapArt(
        directory: File,
        canvasToDrawArtWidth: Int,
        canvasToDrawArtHeight: Int
    ) {
        try {
            emitNewState(CreateNewMapArtUiState.Loading)
            val location = locationService.getCurrentLocation().await()
            currentArtLocation = location
            val staticImagePath = repository.fetchStaticMapImageAsync(
                longitude = location.longitude,
                latitude = location.latitude,
                mapWidth = canvasToDrawArtWidth,
                mapHeight = canvasToDrawArtHeight,
                dir = directory
            ).await()
            emitNewState(
                CreateNewMapArtUiState.ImageDownloaded(
                    staticMapImagePath = staticImagePath,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            )
        } catch (failure: Failure) {
            emitNewState(CreateNewMapArtUiState.Error(failure))
        }
    }

    suspend fun saveArtToLocalDatabase(
        title: String,
        description: String?,
        newArtBitMap: Bitmap,
        directory: File
    ) {
        try {
            emitNewState(CreateNewMapArtUiState.ActionButtonLoading)
            val artId = UUID.randomUUID().toString()
            
            // Snapshot Pro: Applying Gallery Footer
            val finalBitmap = applySnapshotProFooter(newArtBitMap, title)
            
            val artsDir = File(directory.path + MartpDatabase.artsDirectoryName)
            if (!artsDir.exists()) artsDir.mkdirs()
            
            val imagePath = directory.path + MartpDatabase.artsDirectoryName + artId + ".png"
            val out = FileOutputStream(imagePath)
            finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
            out.close()

            val newMartp = MapArtEntity(
                id = artId,
                title = title,
                description = description,
                latitude = currentArtLocation?.latitude?.toFloat() ?: 0F,
                longitude = currentArtLocation?.longitude?.toFloat() ?: 0F,
                dateInMillis = Calendar.getInstance().timeInMillis,
                imagePathLocation = imagePath
            )

            repository.saveMapArtEntity(newMartp).await()

            emitNewState(
                CreateNewMapArtUiState.ArtCreatedSuccessfully(
                    pathToStoreArtImage = newMartp.imagePathLocation
                )
            )
        } catch (failure: Failure) {
            emitNewState(CreateNewMapArtUiState.Error(failure))
        } catch (e: Exception) {
            Log.e("CreateNewMapArtViewModel", "Error saving art: ${e.message}")
        }
    }

    private fun applySnapshotProFooter(originalBitmap: Bitmap, title: String): Bitmap {
        val width = originalBitmap.width
        val height = originalBitmap.height
        val footerHeight = (height * 0.18f).toInt() // Slightly larger for elegance
        
        val resultBitmap = Bitmap.createBitmap(width, height + footerHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)
        
        // Deep Space Background for the whole poster
        canvas.drawColor(0xFF0F0F1A.toInt())
        canvas.drawBitmap(originalBitmap, 0f, 0f, null)
        
        val paint = Paint().apply { isAntiAlias = true }
        
        // Horizontal Divider (Neon Line)
        paint.color = TwColors.PrimaryNeon.toArgb()
        paint.strokeWidth = 2f
        canvas.drawLine(width * 0.05f, height.toFloat(), width * 0.95f, height.toFloat(), paint)
        
        // Art Title
        paint.color = Color.WHITE
        paint.textSize = footerHeight * 0.25f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(title.uppercase(), width * 0.05f, height + (footerHeight * 0.4f), paint)
        
        // Coordinates (Monospace for Tech vibe)
        paint.textSize = footerHeight * 0.12f
        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        paint.color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f).toArgb()
        val lat = String.format("%.6f", currentArtLocation?.latitude ?: 0.0)
        val lon = String.format("%.6f", currentArtLocation?.longitude ?: 0.0)
        canvas.drawText("LOC: $lat, $lon", width * 0.05f, height + (footerHeight * 0.65f), paint)
        
        // "MINTED ON MARTP" Branding
        paint.textAlign = Paint.Align.RIGHT
        paint.color = TwColors.SecondaryNeon.toArgb()
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText("MINTED ON MARTP STUDIO", width * 0.95f, height + (footerHeight * 0.85f), paint)
        
        return resultBitmap
    }

    fun handleActionButtonState(titleCurrentText: String) {
        if(titleCurrentText.length > 2) {
            emitNewState(CreateNewMapArtUiState.EnableActionButton)
        } else {
            emitNewState(CreateNewMapArtUiState.DisableActionButton)
        }
    }
}
