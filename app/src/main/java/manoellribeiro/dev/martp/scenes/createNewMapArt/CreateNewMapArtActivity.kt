package manoellribeiro.dev.martp.scenes.createNewMapArt

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dagger.hilt.android.AndroidEntryPoint
import manoellribeiro.dev.martp.BuildConfig
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.*
import manoellribeiro.dev.martp.core.extensions.getEnumExtra
import manoellribeiro.dev.martp.core.extensions.orNull
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.core.sketches.*
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import processing.android.PFragment

@AndroidEntryPoint
class CreateNewMapArtActivity : FragmentActivity(), SensorEventListener {

    private val viewModel: CreateNewMapArtViewModel by viewModels()
    private var sketch: MartpSketch? = null
    private lateinit var type: SketchArtType
    
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge()
        type = intent.getEnumExtra<SketchArtType>().orNull { SketchArtType.DEFAULT }
        
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            val state by viewModel.state.observeAsState()
            var titleText by remember { mutableStateOf("") }
            var descriptionText by remember { mutableStateOf("") }

            Box(modifier = Modifier.fillMaxSize().background(TwColors.DeepSpace)) {
                
                // 1. Full-Screen Canvas / Map (The Core focus)
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val currentState = state) {
                        is CreateNewMapArtUiState.ImageDownloaded -> {
                            ProcessingCanvas(
                                imagePath = currentState.staticMapImagePath,
                                type = type,
                                onSketchCreated = { sketch = it }
                            )
                        }
                        else -> {
                            InteractiveMapLibre(viewModel)
                        }
                    }
                }

                // 2. Overlay: Top Controls (Minimalist)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 60.dp, start = 24.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(
                        onClick = { finish() },
                        modifier = Modifier.size(56.dp).twGlass()
                    ) {
                        Icon(painterResource(R.drawable.ic_arrow_back), "Back", tint = Color.White)
                    }
                }

                // 3. Overlay: Bottom Bento Control Panel
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp)
                ) {
                    BentoControlPanel(
                        titleText = titleText,
                        onTitleChange = { 
                            titleText = it
                            viewModel.handleActionButtonState(it)
                        },
                        descriptionText = descriptionText,
                        onDescriptionChange = { descriptionText = it },
                        state = state,
                        onSaveClick = { saveArt(titleText, descriptionText) }
                    )
                }
            }
        }
        
        lifecycleScope.launch {
             viewModel.startToGenerateMapArt(filesDir, 1080, 1080)
        }
    }

    @Composable
    private fun BentoControlPanel(
        titleText: String,
        onTitleChange: (String) -> Unit,
        descriptionText: String,
        onDescriptionChange: (String) -> Unit,
        state: CreateNewMapArtUiState?,
        onSaveClick: () -> Unit
    ) {
        val isLoading = state is CreateNewMapArtUiState.ActionButtonLoading
        val isEnabled = state is CreateNewMapArtUiState.EnableActionButton

        Column(
            modifier = Modifier.fillMaxWidth().twGlass().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(TwColors.PrimaryNeon, CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "ART ENGINE v2.0",
                    color = TwColors.PrimaryNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }

            OutlinedTextField(
                value = titleText,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Untitled Art", color = Color.White.copy(alpha = 0.3f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = TwColors.PrimaryNeon.copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(16.dp),
                maxLines = 1
            )

            Button(
                onClick = onSaveClick,
                enabled = isEnabled && !isLoading,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TwColors.SecondaryNeon,
                    disabledContainerColor = Color.White.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("MINT TO GALLERY", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(painterResource(R.drawable.ic_adventure_map), null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun InteractiveMapLibre(viewModel: CreateNewMapArtViewModel) {
        AndroidView(
            factory = {
                MapView(it).apply {
                    getMapAsync { map ->
                        map.setStyle(Style.Builder().fromUri("https://api.maptiler.com/maps/dark-v2/style.json?key=${BuildConfig.MAPTILER_API_KEY}"))
                        map.cameraPosition = CameraPosition.Builder().target(LatLng(0.0, 0.0)).zoom(12.0).build()
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            sketch?.updateSensors(event.values[0], event.values[1], event.values[2])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    @Composable
    private fun ProcessingCanvas(
        imagePath: String,
        type: SketchArtType,
        onSketchCreated: (MartpSketch) -> Unit
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                val frameLayout = android.widget.FrameLayout(viewContext)
                frameLayout.post {
                    val newSketch = when (type) {
                        SketchArtType.DEFAULT -> DefaultMartpSketch(0, 0, 0, frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                        SketchArtType.POINTILLISM -> PointillismMartpSketch(0, 0, 0, frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                        SketchArtType.CYBERPUNK -> CyberpunkMartpSketch(frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                        SketchArtType.WATERCOLOR -> WatercolorMartpSketch(frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                        SketchArtType.ABSTRACT_GEOMETRY -> AbstractGeometryMartpSketch(frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                        SketchArtType.HEATMAP -> HeatmapMartpSketch(frameLayout.width.toFloat(), frameLayout.height.toFloat(), imagePath, {})
                    }
                    val processingFragment = PFragment(newSketch)
                    processingFragment.setView(frameLayout, this@CreateNewMapArtActivity)
                    onSketchCreated(newSketch)
                }
                frameLayout
            }
        )
    }

    private fun saveArt(title: String, description: String) {
        lifecycleScope.launch {
            viewModel.saveArtToLocalDatabase(
                title = title,
                description = description,
                directory = filesDir,
                newArtBitMap = sketch?.get()?.native as? android.graphics.Bitmap ?: android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888)
            )
        }
    }
}