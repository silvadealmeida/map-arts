package manoellribeiro.dev.martp.scenes.createNewMapArt

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.*
import manoellribeiro.dev.martp.core.extensions.getEnumExtra
import manoellribeiro.dev.martp.core.extensions.orNull
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.core.sketches.*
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
        enableEdgeToEdge()
        type = intent.getEnumExtra<SketchArtType>().orNull { SketchArtType.DEFAULT }
        
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            val state by viewModel.state.observeAsState()
            var titleText by remember { mutableStateOf("") }
            var descriptionText by remember { mutableStateOf("") }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F0F1A))
            ) {
                // Background Glow
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 100.dp, y = (-100).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x226200EE), Color.Transparent)
                            )
                        )
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { contentPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                            .padding(horizontal = 24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Header(onBackClick = { finish() })

                        Spacer(modifier = Modifier.height(24.dp))

                        // Art Canvas Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color.Black.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            when (val currentState = state) {
                                is CreateNewMapArtUiState.Loading -> {
                                    CircularProgressIndicator(color = Color(0xFF6200EE))
                                }
                                is CreateNewMapArtUiState.ImageDownloaded -> {
                                    ProcessingCanvas(
                                        imagePath = currentState.staticMapImagePath,
                                        type = type,
                                        onSketchCreated = { sketch = it }
                                    )
                                }
                                is CreateNewMapArtUiState.Error -> {
                                    Text(
                                        text = stringResource(currentState.failure.messageToBeDisplayedToUserId),
                                        color = Color.White,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                                else -> {}
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        if (state is CreateNewMapArtUiState.ImageDownloaded || state is CreateNewMapArtUiState.EnableActionButton || state is CreateNewMapArtUiState.DisableActionButton) {
                            Text(
                                text = "Give it a name",
                                style = TextTitle.copy(color = Color.White, fontSize = 18.sp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = titleText,
                                onValueChange = { 
                                    titleText = it
                                    viewModel.handleActionButtonState(it)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Ex: My Secret Place", color = Color.White.copy(alpha = 0.3f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF6200EE),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = descriptionText,
                                onValueChange = { descriptionText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Add a description...", color = Color.White.copy(alpha = 0.3f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF6200EE),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            val isLoading = state is CreateNewMapArtUiState.ActionButtonLoading
                            val isEnabled = state is CreateNewMapArtUiState.EnableActionButton

                            Button(
                                onClick = { 
                                    saveArt(titleText, descriptionText)
                                },
                                enabled = isEnabled && !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6200EE),
                                    disabledContainerColor = Color.White.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Save to Gallery", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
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
    private fun Header(onBackClick: () -> Unit) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            ) {
                Icon(painterResource(R.drawable.ic_arrow_back), "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.this_is_your_new_art),
                style = TextScreenTitle.copy(color = Color.White, fontSize = 20.sp)
            )
        }
    }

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
