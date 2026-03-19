package manoellribeiro.dev.martp.scenes.createNewMapArt

import android.graphics.*
import android.location.Location
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import manoellribeiro.dev.martp.R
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
                mapWidth = canvasToDrawArtWidth - (2 * MartpSketch.frameThickness).toInt() - (2 * MartpSketch.framePadding).toInt(),
                mapHeight = canvasToDrawArtHeight - (2 * MartpSketch.frameThickness).toInt() - (2 * MartpSketch.framePadding).toInt(),
                dir = directory
            ).await()
            emitNewState(CreateNewMapArtUiState.ImageDownloaded(staticImagePath))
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
            
            // Apply "Snapshot Pro" footer before saving
            val finalBitmap = applySnapshotProFooter(newArtBitMap)
            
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

    private fun applySnapshotProFooter(originalBitmap: Bitmap): Bitmap {
        val width = originalBitmap.width
        val height = originalBitmap.height
        val footerHeight = (height * 0.12f).toInt()
        
        val resultBitmap = Bitmap.createBitmap(width, height + footerHeight, originalBitmap.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)
        
        // Draw original art
        canvas.drawBitmap(originalBitmap, 0f, 0f, null)
        
        // Draw Footer Background (Deep Dark Blue/Black)
        val paint = Paint().apply {
            color = 0xFF0A0A19.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, height.toFloat(), width.toFloat(), (height + footerHeight).toFloat(), paint)
        
        // Draw Coordinates Text
        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = footerHeight * 0.3f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val lat = String.format("%.6f", currentArtLocation?.latitude ?: 0.0)
        val lon = String.format("%.6f", currentArtLocation?.longitude ?: 0.0)
        val coordsText = "LAT: $lat | LON: $lon"
        
        canvas.drawText(
            coordsText, 
            width * 0.05f, 
            height + (footerHeight * 0.45f), 
            textPaint
        )
        
        // Draw Branding "Created with Martp"
        val brandPaint = Paint().apply {
            color = 0xFF6200EE.toInt() // Primary Purple
            textSize = footerHeight * 0.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            isAntiAlias = true
        }
        canvas.drawText(
            "CREATED WITH MARTP", 
            width * 0.05f, 
            height + (footerHeight * 0.75f), 
            brandPaint
        )
        
        return resultBitmap
    }

    fun handleActionButtonState(titleCurrentText: String) {
        if(titleCurrentText.length > 2) {
            emitNewState(CreateNewMapArtUiState.EnableActionButton)
        } else {
            emitNewState(CreateNewMapArtUiState.DisableActionButton)
        }
    }

    fun getRandomInputHintsIds(): CreateNewMapArtInputsHint {
        val titleHints = arrayListOf(
            R.string.art_title_hint_city_center, R.string.art_title_hint_grandma_house, R.string.art_title_hint_botanical_garden
        )
        val descriptionHints = arrayListOf(
            R.string.art_description_hint_beautiful_place, R.string.art_description_hint_special_place, R.string.art_description_hint_crazy_streets
        )

        return CreateNewMapArtInputsHint(
            titleInputId = titleHints.random(),
            descriptionInputId = descriptionHints.random()
        )
    }
}