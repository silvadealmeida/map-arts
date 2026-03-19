package manoellribeiro.dev.martp.scenes.gallery

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.NunitoFamily
import manoellribeiro.dev.martp.core.data.local.entities.MapArtEntity
import manoellribeiro.dev.martp.core.extensions.putExtra
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtActivity
import manoellribeiro.dev.martp.scenes.locationAcessDetails.LocationAccessDetailsActivity
import manoellribeiro.dev.martp.scenes.martpProjectInfo.MartpProjectInfoActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class GalleryActivity : ComponentActivity() {

    private lateinit var requireLocationPermissionLauncher: ActivityResultLauncher<String>
    private val viewModel: GalleryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setupRequireLocationPermissionLauncher()

        setContent {
            val state by viewModel.state.observeAsState(GalleryUiState.Loading)
            val userArts = (state as? GalleryUiState.NotEmptyList)?.mapArts.orEmpty()

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF060816),
                                    Color(0xFF0B1120),
                                    Color(0xFF05070D)
                                )
                            )
                        )
                        .padding(paddingValues)
                ) {
                    FloatingBackdrop()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        item {
                            HomeTopBar(
                                onInfoClick = {
                                    startActivity(Intent(this@GalleryActivity, MartpProjectInfoActivity::class.java))
                                }
                            )
                        }

                        item {
                            LandingHero(onStartClick = { verifyPermissionToAccessLocation() })
                        }

                        item {
                            SignalStrip()
                        }

                        item {
                            UserGallerySection(
                                state = state,
                                mapArts = userArts,
                                onShareClick = { shareArtImage(it) },
                                onRemixClick = { verifyPermissionToAccessLocation() }
                            )
                        }

                        item {
                            SocialGallerySection(
                                userArts = userArts,
                                onRemixClick = { verifyPermissionToAccessLocation() }
                            )
                        }

                        item {
                            InnovationSection()
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUserMapArts()
    }

    private fun setupRequireLocationPermissionLauncher() {
        requireLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { wasGranted ->
            if (wasGranted) {
                openEditor()
            } else {
                startActivity(Intent(this, LocationAccessDetailsActivity::class.java))
            }
        }
    }

    private fun verifyPermissionToAccessLocation() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                openEditor()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                startActivity(Intent(this, LocationAccessDetailsActivity::class.java))
            }
            else -> requireLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun openEditor() {
        val intent = Intent(this, CreateNewMapArtActivity::class.java)
        intent.putExtra(SketchArtType.CYBERPUNK)
        startActivity(intent)
    }

    private fun shareArtImage(imagePath: String) {
        val artFile = File(imagePath)
        if (!artFile.exists()) return

        val imageUri: Uri = FileProvider.getUriForFile(
            this,
            "manoellribeiro.dev.martp.provider",
            artFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, "Mapa, arte e coordenadas em uma interface nova do Martp.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(shareIntent, "Compartilhar arte"))
    }
}

@Composable
private fun FloatingBackdrop() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val particles = listOf(
            Triple(0.16f, 0.12f, 90f),
            Triple(0.82f, 0.18f, 74f),
            Triple(0.26f, 0.58f, 120f),
            Triple(0.72f, 0.66f, 88f),
            Triple(0.58f, 0.34f, 58f),
            Triple(0.12f, 0.82f, 70f)
        )

        particles.forEachIndexed { index, (x, y, radius) ->
            drawCircle(
                color = if (index % 2 == 0) Color(0xFF72F1D1).copy(alpha = 0.09f) else Color(0xFF2E90FA).copy(alpha = 0.08f),
                radius = radius,
                center = Offset(size.width * x, size.height * y)
            )
        }
    }
}

@Composable
private fun HomeTopBar(onInfoClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "MAP-ARTS",
                color = Color(0xFF72F1D1),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Text(
                text = "Glassmorphic dark studio",
                color = Color.White.copy(alpha = 0.72f),
                fontFamily = NunitoFamily,
                fontSize = 13.sp
            )
        }

        Surface(
            color = Color.White.copy(alpha = 0.08f),
            shape = CircleShape,
            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
        ) {
            IconButton(onClick = onInfoClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = "Info",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun LandingHero(onStartClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(34.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(34.dp))
            .padding(24.dp)
    ) {
        Column {
            Text(
                text = "START CREATING",
                color = Color(0xFF72F1D1),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                letterSpacing = 2.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Mapa escuro, vidro flutuante e uma unica entrada para criar sua obra.",
                color = Color.White,
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                lineHeight = 34.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "A home agora gira em torno do mapa e da experiencia de estudio. Sem dois botoes create art, sem heranca visual do layout antigo.",
                color = Color.White.copy(alpha = 0.72f),
                fontFamily = NunitoFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onStartClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF72F1D1),
                    contentColor = Color(0xFF04111D)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Start Creating",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SignalStrip() {
    val items = listOf(
        "Live Map Core",
        "Glass Panels",
        "Snapshot Pro",
        "Social Remix",
        "Tilt Reactive"
    )

    Row(
        modifier = Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            Surface(
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = item,
                    color = Color.White.copy(alpha = 0.84f),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun UserGallerySection(
    state: GalleryUiState,
    mapArts: List<MapArtEntity>,
    onShareClick: (String) -> Unit,
    onRemixClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
            .padding(18.dp)
    ) {
        SectionHeader("Your gallery", "Obras publicadas e prontas para remix.")
        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            GalleryUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF72F1D1))
                }
            }
            is GalleryUiState.Error -> {
                Text(
                    text = "Nao foi possivel carregar sua galeria agora.",
                    color = Color.White.copy(alpha = 0.72f),
                    fontFamily = NunitoFamily
                )
            }
            GalleryUiState.EmptyList -> {
                EmptyGalleryCard()
            }
            is GalleryUiState.NotEmptyList -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(mapArts) { art ->
                        UserArtCard(
                            art = art,
                            onShareClick = { onShareClick(art.imagePathLocation) },
                            onRemixClick = onRemixClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserArtCard(
    art: MapArtEntity,
    onShareClick: () -> Unit,
    onRemixClick: () -> Unit
) {
    val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(art.dateInMillis))

    Column(
        modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        AsyncImage(
            model = File(art.imagePathLocation),
            contentDescription = art.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(18.dp))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = art.title,
            color = Color.White,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = art.description ?: date,
            color = Color.White.copy(alpha = 0.68f),
            fontFamily = NunitoFamily,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmallGlassButton("Share", onShareClick)
            SmallGlassButton("Remix", onRemixClick)
        }
    }
}

@Composable
private fun EmptyGalleryCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Text(
            text = "Sua galeria ainda esta vazia.",
            color = Color.White,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "O feed social abaixo ja deixa clara a nova identidade enquanto sua primeira arte nao chega.",
            color = Color.White.copy(alpha = 0.7f),
            fontFamily = NunitoFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun SocialGallerySection(
    userArts: List<MapArtEntity>,
    onRemixClick: () -> Unit
) {
    val localContext = LocalContext.current
    val inspiration = rememberSocialDrops()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
            .padding(18.dp)
    ) {
        SectionHeader("Social Gallery", "Feed em clima Pinterest para remixar estilos.")
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(inspiration) { item ->
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(item.background)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.description,
                        color = Color.White.copy(alpha = 0.74f),
                        fontFamily = NunitoFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = item.meta,
                        color = Color(0xFF72F1D1),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    SmallGlassButton("Remixar", onRemixClick)
                }
            }

            if (userArts.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .width(220.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0x222E90FA))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Seu acervo entrou no feed",
                            color = Color.White,
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "As obras locais agora convivem com referencias curatoriais e blocos de remix.",
                            color = Color.White.copy(alpha = 0.74f),
                            fontFamily = NunitoFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        SmallGlassButton(
                            "Abrir studio",
                            onClick = {
                                localContext.startActivity(Intent(localContext, CreateNewMapArtActivity::class.java).putExtra(SketchArtType.CYBERPUNK))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InnovationSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Features 2.0", "Funcionalidades novas ja visiveis na experiencia.")
        FeatureLine("Generative overlays", "Camadas reativas simulam comportamento de shader sobre o mapa vivo.")
        FeatureLine("Snapshot Pro", "Exportacao ja sai com assinatura e coordenadas elegantes no rodape.")
        FeatureLine("Social remix", "O feed ganhou blocos de remix e referencias para expandir estilos.")
        FeatureLine("Mobile tilt", "O editor usa acelerometro para deslocar a mascara artistica.")
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.68f),
            fontFamily = NunitoFamily,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun SmallGlassButton(title: String, onClick: () -> Unit) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun FeatureLine(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.18f))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF72F1D1),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = body,
            color = Color.White.copy(alpha = 0.72f),
            fontFamily = NunitoFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

private data class SocialDrop(
    val title: String,
    val description: String,
    val meta: String,
    val background: Brush
)

@Composable
private fun rememberSocialDrops(): List<SocialDrop> = listOf(
    SocialDrop(
        title = "Cyber Atlas",
        description = "Ruas em neon com corte editorial e foco em intersecoes.",
        meta = "402 likes  •  remix aberto",
        background = Brush.linearGradient(listOf(Color(0x332E90FA), Color(0x331B1E3A)))
    ),
    SocialDrop(
        title = "Water Drift",
        description = "Aquarela topografica com bordas suaves e peso organico.",
        meta = "188 likes  •  mobile ready",
        background = Brush.linearGradient(listOf(Color(0x339BDBFF), Color(0x33192332)))
    ),
    SocialDrop(
        title = "Heat Pulse",
        description = "Densidade urbana em pulsacao para posters e impressao.",
        meta = "618 likes  •  snapshot pro",
        background = Brush.linearGradient(listOf(Color(0x33FF6B8A), Color(0x33231118)))
    )
)
