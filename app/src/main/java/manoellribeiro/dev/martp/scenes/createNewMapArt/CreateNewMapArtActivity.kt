package manoellribeiro.dev.martp.scenes.createNewMapArt

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import manoellribeiro.dev.martp.BuildConfig
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.NunitoFamily
import manoellribeiro.dev.martp.core.extensions.getEnumExtra
import manoellribeiro.dev.martp.core.extensions.orNull
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.core.sketches.AbstractGeometryMartpSketch
import manoellribeiro.dev.martp.core.sketches.CyberpunkMartpSketch
import manoellribeiro.dev.martp.core.sketches.DefaultMartpSketch
import manoellribeiro.dev.martp.core.sketches.HeatmapMartpSketch
import manoellribeiro.dev.martp.core.sketches.MartpSketch
import manoellribeiro.dev.martp.core.sketches.PointillismMartpSketch
import manoellribeiro.dev.martp.core.sketches.WatercolorMartpSketch
import manoellribeiro.dev.martp.scenes.gallery.GalleryActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import processing.android.PFragment

@AndroidEntryPoint
class CreateNewMapArtActivity : FragmentActivity(), SensorEventListener {

    private val viewModel: CreateNewMapArtViewModel by viewModels()
    private var sketch: MartpSketch? = null
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private var sensorShiftX by mutableFloatStateOf(0f)
    private var sensorShiftY by mutableFloatStateOf(0f)
    private var sensorShiftZ by mutableFloatStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        enableEdgeToEdge()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val initialType = intent.getEnumExtra<SketchArtType>().orNull { SketchArtType.CYBERPUNK }

        setContent {
            val uiState by viewModel.state.observeAsState(CreateNewMapArtUiState.Loading)
            val context = LocalContext.current
            var titleText by rememberSaveable { mutableStateOf("Nocturne Coordinates") }
            var descriptionText by rememberSaveable { mutableStateOf("Mapa vivo com camadas editoriais e snapshot pronto para poster.") }
            var selectedType by rememberSaveable { mutableStateOf(initialType) }
            var previewMode by rememberSaveable { mutableStateOf(EditorPreviewMode.LiveMap) }
            var selectedMapKind by rememberSaveable { mutableStateOf(MapSurfaceKind.Dark) }
            var brightness by rememberSaveable { mutableFloatStateOf(0.68f) }
            var contrast by rememberSaveable { mutableFloatStateOf(0.74f) }
            var saturation by rememberSaveable { mutableFloatStateOf(0.63f) }

            val downloadedState = uiState as? CreateNewMapArtUiState.ImageDownloaded
            val isSaving = uiState is CreateNewMapArtUiState.ActionButtonLoading
            val isSaveEnabled = titleText.trim().length > 2 && !isSaving && downloadedState != null
            val mapCenter = downloadedState?.let { LatLng(it.latitude, it.longitude) }

            LaunchedEffect(uiState) {
                when (uiState) {
                    is CreateNewMapArtUiState.ArtCreatedSuccessfully -> {
                        Toast.makeText(context, "Arte salva na galeria.", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@CreateNewMapArtActivity, GalleryActivity::class.java))
                        finish()
                    }
                    is CreateNewMapArtUiState.Error -> {
                        Toast.makeText(context, "Nao foi possivel gerar ou salvar a arte.", Toast.LENGTH_SHORT).show()
                    }
                    else -> Unit
                }
            }

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF060816),
                                    Color(0xFF0B1226),
                                    Color(0xFF0F172E)
                                )
                            )
                        )
                        .padding(paddingValues)
                ) {
                    LiveMapLayer(
                        center = mapCenter,
                        mapStyleUri = buildMapStyleUri(selectedMapKind),
                        sensorX = sensorShiftX,
                        sensorY = sensorShiftY,
                        sensorZ = sensorShiftZ,
                        brightness = brightness,
                        contrast = contrast,
                        saturation = saturation
                    )

                    if (downloadedState != null) {
                        key(downloadedState.staticMapImagePath, selectedType) {
                            ProcessingCanvas(
                                imagePath = downloadedState.staticMapImagePath,
                                type = selectedType,
                                visible = previewMode == EditorPreviewMode.ArtPreview,
                                onSketchCreated = { sketch = it }
                            )
                        }
                    }

                    ReactiveOverlay(sensorShiftX, sensorShiftY, sensorShiftZ, previewMode)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        item {
                            TopEditorBar(
                                previewMode = previewMode,
                                onPreviewModeChange = { previewMode = it },
                                onBackClick = { finish() }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            EditorHero(downloadedState != null, selectedMapKind, selectedType)
                        }

                        item {
                            Spacer(modifier = Modifier.height(28.dp))
                            EditorControlPanels(
                                selectedType = selectedType,
                                onTypeChange = { selectedType = it },
                                selectedMapKind = selectedMapKind,
                                onMapKindChange = { selectedMapKind = it },
                                brightness = brightness,
                                onBrightnessChange = { brightness = it },
                                contrast = contrast,
                                onContrastChange = { contrast = it },
                                saturation = saturation,
                                onSaturationChange = { saturation = it },
                                titleText = titleText,
                                onTitleChange = {
                                    titleText = it
                                    viewModel.handleActionButtonState(it)
                                },
                                descriptionText = descriptionText,
                                onDescriptionChange = { descriptionText = it },
                                isLoading = uiState is CreateNewMapArtUiState.Loading,
                                isSaving = isSaving,
                                isSaveEnabled = isSaveEnabled,
                                onSaveClick = { saveArt(titleText, descriptionText) }
                            )
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.startToGenerateMapArt(filesDir, 1440, 1440)
        }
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
            sensorShiftX = event.values[0]
            sensorShiftY = event.values[1]
            sensorShiftZ = event.values[2]
            sketch?.updateSensors(event.values[0], event.values[1], event.values[2])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    @Composable
    private fun LiveMapLayer(
        center: LatLng?,
        mapStyleUri: String,
        sensorX: Float,
        sensorY: Float,
        sensorZ: Float,
        brightness: Float,
        contrast: Float,
        saturation: Float
    ) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val mapView = remember {
            MapView(context).apply {
                onCreate(null)
            }
        }

        DisposableEffect(lifecycleOwner, mapView) {
            val observer = object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) = mapView.onStart()
                override fun onResume(owner: LifecycleOwner) = mapView.onResume()
                override fun onPause(owner: LifecycleOwner) = mapView.onPause()
                override fun onStop(owner: LifecycleOwner) = mapView.onStop()
                override fun onDestroy(owner: LifecycleOwner) = mapView.onDestroy()
            }

            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        AndroidView(
            factory = {
                mapView.apply {
                    getMapAsync { map ->
                        map.uiSettings.setCompassEnabled(false)
                        map.uiSettings.setLogoEnabled(false)
                        map.uiSettings.setAttributionEnabled(false)
                        map.setStyle(Style.Builder().fromUri(mapStyleUri))
                    }
                }
            },
            update = { view ->
                view.getMapAsync { map ->
                    val position = center ?: LatLng(-12.9777, -38.5016)
                    map.setStyle(Style.Builder().fromUri(mapStyleUri))
                    map.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.Builder()
                                .target(position)
                                .zoom(14.2)
                                .bearing((sensorX * -1.7).toDouble())
                                .tilt((35f + sensorZ).coerceIn(20f, 55f).toDouble())
                                .build()
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = sensorX * 5f
                    translationY = sensorY * 5f
                    alpha = 0.88f + brightness * 0.08f
                    scaleX = 1f + (contrast - 0.5f) * 0.04f
                    scaleY = 1f + (contrast - 0.5f) * 0.04f
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x6600FFD1).copy(alpha = 0.08f + saturation * 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(720f + sensorX * 30f, 640f + sensorY * 30f),
                        radius = 900f
                    )
                )
        )
    }

    @Composable
    private fun ReactiveOverlay(
        sensorX: Float,
        sensorY: Float,
        sensorZ: Float,
        previewMode: EditorPreviewMode
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99060A18),
                            Color.Transparent,
                            Color(0xCC04060F)
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width * 0.48f + sensorX * 18f
            val centerY = size.height * 0.42f + sensorY * 18f
            drawCircle(
                color = Color(0xFF72F1D1).copy(alpha = if (previewMode == EditorPreviewMode.LiveMap) 0.22f else 0.1f),
                radius = 220f + kotlin.math.abs(sensorZ) * 14f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = Color(0xFF2E90FA).copy(alpha = 0.12f),
                radius = 360f + kotlin.math.abs(sensorX) * 18f,
                center = Offset(size.width * 0.74f, size.height * 0.28f)
            )
        }
    }

    @Composable
    private fun TopEditorBar(
        previewMode: EditorPreviewMode,
        onPreviewModeChange: (EditorPreviewMode) -> Unit,
        onBackClick: () -> Unit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = R.drawable.ic_arrow_back,
                label = "Voltar",
                onClick = onBackClick
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorPreviewMode.entries.forEach { mode ->
                    val selected = mode == previewMode
                    Surface(
                        color = if (selected) Color(0xFF72F1D1).copy(alpha = 0.18f) else Color.Transparent,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onPreviewModeChange(mode) }
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            GlassIconButton(
                icon = R.drawable.ic_my_location,
                label = "Posicao",
                onClick = { onPreviewModeChange(EditorPreviewMode.LiveMap) }
            )
        }
    }

    @Composable
    private fun EditorHero(
        isArtReady: Boolean,
        selectedMapKind: MapSurfaceKind,
        selectedType: SketchArtType
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "STUDIO FACELIFT 003",
                color = Color(0xFF72F1D1),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Mapa ao vivo no centro, arte como segunda camada e controles flutuantes sem reaproveitar o layout antigo.",
                color = Color.White,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusPill(if (isArtReady) "Snapshot pronto" else "Gerando base")
                StatusPill(selectedMapKind.title)
                StatusPill(selectedType.name.replace("_", " "))
            }
        }
    }

    @Composable
    private fun EditorControlPanels(
        selectedType: SketchArtType,
        onTypeChange: (SketchArtType) -> Unit,
        selectedMapKind: MapSurfaceKind,
        onMapKindChange: (MapSurfaceKind) -> Unit,
        brightness: Float,
        onBrightnessChange: (Float) -> Unit,
        contrast: Float,
        onContrastChange: (Float) -> Unit,
        saturation: Float,
        onSaturationChange: (Float) -> Unit,
        titleText: String,
        onTitleChange: (String) -> Unit,
        descriptionText: String,
        onDescriptionChange: (String) -> Unit,
        isLoading: Boolean,
        isSaving: Boolean,
        isSaveEnabled: Boolean,
        onSaveClick: () -> Unit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ControlGlassCard(title = "Painel esquerdo", subtitle = "Estilos de arte") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(EditorStyleCard.items) { item ->
                        val selected = item.type == selectedType
                        Column(
                            modifier = Modifier
                                .width(164.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selected) item.color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f))
                                .border(1.dp, if (selected) item.color else Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                                .clickable { onTypeChange(item.type) }
                                .padding(16.dp)
                        ) {
                            Text(
                                text = item.label,
                                color = Color.White,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.description,
                                color = Color.White.copy(alpha = 0.7f),
                                fontFamily = NunitoFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            ControlGlassCard(title = "Painel direito", subtitle = "Camadas e filtros") {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MapSurfaceKind.entries.forEach { item ->
                        val selected = item == selectedMapKind
                        Surface(
                            color = if (selected) Color(0xFF2E90FA).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.clickable { onMapKindChange(item) }
                        ) {
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                FilterSlider("Brilho", brightness, onBrightnessChange)
                FilterSlider("Contraste", contrast, onContrastChange)
                FilterSlider("Saturacao", saturation, onSaturationChange)
            }

            ControlGlassCard(title = "Canvas central", subtitle = "Snapshot Pro + Social Gallery") {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Titulo da obra") },
                    colors = textFieldColors()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = descriptionText,
                    onValueChange = onDescriptionChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Manifesto visual") },
                    colors = textFieldColors(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureTile("Generative shaders", "Overlay reativo ao movimento e profundidade do mapa.")
                    FeatureTile("Snapshot Pro", "Exportacao com coordenadas e acabamento de poster.")
                    FeatureTile("Social remix", "Feed de referencias para curtir, remixar e publicar.")
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF72F1D1),
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
                Button(
                    onClick = onSaveClick,
                    enabled = isSaveEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF72F1D1),
                        contentColor = Color(0xFF04111D),
                        disabledContainerColor = Color.White.copy(alpha = 0.12f),
                        disabledContentColor = Color.White.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color(0xFF04111D),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = "Salvar na Social Gallery",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun FilterSlider(
        label: String,
        value: Float,
        onValueChange: (Float) -> Unit
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(value * 100).toInt()}%",
                    color = Color.White.copy(alpha = 0.68f),
                    fontFamily = NunitoFamily
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Color(0xFF72F1D1),
                    activeTrackColor = Color(0xFF72F1D1),
                    inactiveTrackColor = Color.White.copy(alpha = 0.12f)
                )
            )
        }
    }

    @Composable
    private fun FeatureTile(title: String, body: String) {
        Column(
            modifier = Modifier
                .width(190.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .padding(12.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                color = Color.White.copy(alpha = 0.68f),
                fontFamily = NunitoFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }

    @Composable
    private fun ControlGlassCard(
        title: String,
        subtitle: String,
        content: @Composable ColumnScope.() -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(28.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    color = Color.White,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.7f),
                    fontFamily = NunitoFamily,
                    fontSize = 13.sp
                )
                content()
            }
        )
    }

    @Composable
    private fun GlassIconButton(
        icon: Int,
        label: String,
        onClick: () -> Unit
    ) {
        Surface(
            color = Color.White.copy(alpha = 0.08f),
            shape = CircleShape,
            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
        ) {
            IconButton(onClick = onClick) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    @Composable
    private fun StatusPill(text: String) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.86f),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }

    @Composable
    private fun ProcessingCanvas(
        imagePath: String,
        type: SketchArtType,
        visible: Boolean,
        onSketchCreated: (MartpSketch) -> Unit
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (visible) 1f else 0.01f),
            factory = { viewContext ->
                FrameLayout(viewContext).apply {
                    post {
                        val newSketch = when (type) {
                            SketchArtType.DEFAULT -> DefaultMartpSketch(0, 0, 0, width.toFloat(), height.toFloat(), imagePath, {})
                            SketchArtType.POINTILLISM -> PointillismMartpSketch(0, 0, 0, width.toFloat(), height.toFloat(), imagePath, {})
                            SketchArtType.CYBERPUNK -> CyberpunkMartpSketch(width.toFloat(), height.toFloat(), imagePath, {})
                            SketchArtType.WATERCOLOR -> WatercolorMartpSketch(width.toFloat(), height.toFloat(), imagePath, {})
                            SketchArtType.ABSTRACT_GEOMETRY -> AbstractGeometryMartpSketch(width.toFloat(), height.toFloat(), imagePath, {})
                            SketchArtType.HEATMAP -> HeatmapMartpSketch(width.toFloat(), height.toFloat(), imagePath, {})
                        }
                        PFragment(newSketch).setView(this, this@CreateNewMapArtActivity)
                        onSketchCreated(newSketch)
                    }
                }
            }
        )
    }

    private fun saveArt(title: String, description: String) {
        lifecycleScope.launch {
            viewModel.saveArtToLocalDatabase(
                title = title.trim(),
                description = description.trim(),
                directory = filesDir,
                newArtBitMap = sketch?.get()?.native as? android.graphics.Bitmap
                    ?: android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888)
            )
        }
    }

    private fun buildMapStyleUri(kind: MapSurfaceKind): String {
        val key = BuildConfig.MAPTILER_API_KEY
        if (key.isBlank()) return "https://demotiles.maplibre.org/style.json"

        val styleId = when (kind) {
            MapSurfaceKind.Dark -> "darkmatter"
            MapSurfaceKind.Streets -> "streets-v2"
            MapSurfaceKind.Satellite -> "satellite"
            MapSurfaceKind.Relief -> "topo-v2"
        }

        return "https://api.maptiler.com/maps/$styleId/style.json?key=$key"
    }

    @Composable
    private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF72F1D1),
        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color(0xFF72F1D1),
        unfocusedLabelColor = Color.White.copy(alpha = 0.62f),
        cursorColor = Color(0xFF72F1D1)
    )
}

private enum class EditorPreviewMode(val label: String) {
    LiveMap("Live Map"),
    ArtPreview("Art Preview")
}

private enum class MapSurfaceKind(val title: String) {
    Dark("Dark"),
    Streets("Ruas"),
    Satellite("Satelite"),
    Relief("Relevo")
}

private data class EditorStyleCard(
    val type: SketchArtType,
    val label: String,
    val description: String,
    val color: Color
) {
    companion object {
        val items = listOf(
            EditorStyleCard(SketchArtType.CYBERPUNK, "Cyberpunk", "Neon, contraste alto e eixo noturno.", Color(0xFF72F1D1)),
            EditorStyleCard(SketchArtType.WATERCOLOR, "Watercolor", "Manchas suaves e transicoes organicas.", Color(0xFF9BDBFF)),
            EditorStyleCard(SketchArtType.ABSTRACT_GEOMETRY, "Abstract Geometry", "Cortes angulares e composicao brutalista.", Color(0xFFFFB86B)),
            EditorStyleCard(SketchArtType.HEATMAP, "Heatmap", "Pulsacao de densidade e intensidade urbana.", Color(0xFFFF6B8A)),
            EditorStyleCard(SketchArtType.POINTILLISM, "Pointillism", "Granulacao grafica inspirada em pigmento.", Color(0xFFE8E0FF)),
            EditorStyleCard(SketchArtType.DEFAULT, "Studio Default", "Leitura limpa para a malha do mapa.", Color(0xFFB8C4FF))
        )
    }
}
