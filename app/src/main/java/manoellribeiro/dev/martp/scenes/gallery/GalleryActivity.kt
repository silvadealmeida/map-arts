package manoellribeiro.dev.martp.scenes.gallery

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import coil.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.*
import manoellribeiro.dev.martp.core.data.local.entities.MapArtEntity
import manoellribeiro.dev.martp.scenes.chooseArtStyle.ChooseArtStyleActivity
import manoellribeiro.dev.martp.scenes.locationAcessDetails.LocationAccessDetailsActivity
import manoellribeiro.dev.martp.scenes.martpProjectInfo.MartpProjectInfoActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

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
            val state by viewModel.state.observeAsState()

            Scaffold(
                containerColor = ArtColors.Surface,
                contentWindowInsets = WindowInsets.safeDrawing,
                floatingActionButton = {
                    if (state is GalleryUiState.NotEmptyList || state is GalleryUiState.EmptyList) {
                        CreateArtFAB { verifyPermissionToAccessLocation() }
                    }
                }
            ) { contentPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                ) {
                    // Top App Bar
                    TopBar(onInfoClick = { openMartpProjectInfoActivity() })

                    when (val currentState = state) {
                        GalleryUiState.Loading -> LoadingState()
                        GalleryUiState.EmptyList -> EmptyState { verifyPermissionToAccessLocation() }
                        is GalleryUiState.NotEmptyList -> GalleryContent(
                            mapArts = currentState.mapArts,
                            onShareClick = { shareArtImage(it) },
                            onCreateClick = { verifyPermissionToAccessLocation() }
                        )
                        is GalleryUiState.Error -> ErrorState(
                            message = stringResource(currentState.failure.messageToBeDisplayedToUserId),
                            onRetry = { viewModel.getUserMapArts() }
                        )
                        null -> {}
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUserMapArts()
    }

    // ─── Top Bar ────────────────────────────────────────────────────────────

    @Composable
    private fun TopBar(onInfoClick: () -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Map-Arts",
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp,
                color = ArtColors.OnSurface,
                letterSpacing = (-0.5).sp
            )
            IconButton(
                onClick = onInfoClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ArtColors.SurfaceContainerLow)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = "Info",
                    tint = ArtColors.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // ─── FAB ────────────────────────────────────────────────────────────────

    @Composable
    private fun CreateArtFAB(onClick: () -> Unit) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = ArtColors.Primary,
            contentColor = ArtColors.OnPrimary,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_my_location),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Create",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    // ─── Gallery Content ────────────────────────────────────────────────────

    @Composable
    private fun GalleryContent(
        mapArts: List<MapArtEntity>,
        onShareClick: (String) -> Unit,
        onCreateClick: () -> Unit
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Hero Section
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Curated Selection",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = ArtColors.Tertiary,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your Artworks",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        color = ArtColors.OnSurface,
                        letterSpacing = (-1).sp
                    )
                }
            }

            // Horizontal carousel of latest artworks
            item {
                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(mapArts.take(5)) { art ->
                        HeroArtCard(art = art, onShareClick = onShareClick)
                    }
                }
            }

            // "All Works" section
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            ArtColors.SurfaceContainerLow,
                            RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                        .padding(top = 24.dp, bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "All Works",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ArtColors.OnSurface
                        )
                        // Decorative dots
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(ArtColors.TertiaryContainer, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(ArtColors.OutlineVariant, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(ArtColors.OutlineVariant, CircleShape)
                            )
                        }
                    }
                }
            }

            // Art list items
            items(mapArts) { art ->
                ArtListItem(art = art, onShareClick = onShareClick)
            }
        }
    }

    // ─── Hero Art Card (carousel) ───────────────────────────────────────────

    @Composable
    private fun HeroArtCard(art: MapArtEntity, onShareClick: (String) -> Unit) {
        Box(
            modifier = Modifier
                .width(260.dp)
                .aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(16.dp))
                .clickable { /* detail view */ }
        ) {
            AsyncImage(
                model = File(art.imagePathLocation),
                contentDescription = art.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Scrim gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(artScrimBrush())
            )
            // Content overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = formatDate(art.dateInMillis),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = art.title,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Share button
            IconButton(
                onClick = { onShareClick(art.imagePathLocation) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(36.dp)
                    .background(Color.Black.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    // ─── Art List Item ──────────────────────────────────────────────────────

    @Composable
    private fun ArtListItem(art: MapArtEntity, onShareClick: (String) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArtColors.SurfaceContainerLow)
                .clickable { /* detail */ }
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = File(art.imagePathLocation),
                    contentDescription = art.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = art.title,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ArtColors.Primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!art.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = art.description,
                        fontFamily = NunitoFamily,
                        fontSize = 13.sp,
                        color = ArtColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatDate(art.dateInMillis),
                    fontFamily = NunitoFamily,
                    fontSize = 11.sp,
                    color = ArtColors.Outline,
                    fontWeight = FontWeight.Medium
                )
            }
            // Share
            IconButton(
                onClick = { onShareClick(art.imagePathLocation) },
                modifier = Modifier
                    .size(36.dp)
                    .background(ArtColors.SurfaceContainerLowest, CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "Share",
                    tint = ArtColors.OnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    // ─── States ─────────────────────────────────────────────────────────────

    @Composable
    private fun LoadingState() {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ArtColors.Primary)
        }
    }

    @Composable
    private fun EmptyState(onCreateClick: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_adventure_map),
                contentDescription = null,
                modifier = Modifier.size(160.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.gallery_empty_state_state_message),
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = ArtColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(containerColor = ArtColors.Primary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_my_location),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.create_new_art),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    @Composable
    private fun ErrorState(message: String, onRetry: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                fontFamily = NunitoFamily,
                color = ArtColors.OnSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = ArtColors.Primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    stringResource(R.string.try_again),
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private fun formatDate(millis: Long): String {
        return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(millis)).uppercase()
    }

    private fun shareArtImage(imagePathLocation: String) {
        val sharingIntent = Intent(Intent.ACTION_SEND)
        sharingIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        sharingIntent.type = "image/*"
        val uri = FileProvider.getUriForFile(
            this,
            applicationContext.packageName + ".provider",
            File(imagePathLocation)
        )
        sharingIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_art_message))
        sharingIntent.putExtra(Intent.EXTRA_STREAM, uri)
        startActivity(Intent.createChooser(sharingIntent, "Share with"))
    }

    private fun setupRequireLocationPermissionLauncher() {
        requireLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { wasGranted ->
            if(wasGranted) {
                openCreateNewMapArtScene()
            } else {
                if(ActivityCompat.shouldShowRequestPermissionRationale(this@GalleryActivity, Manifest.permission.ACCESS_FINE_LOCATION)) {
                    openLocationAccessDetailScene()
                }
            }
        }
    }

    private fun openCreateNewMapArtScene() {
        val intent = Intent(this, ChooseArtStyleActivity::class.java)
        startActivity(intent)
    }

    private fun openLocationAccessDetailScene() {
        val intent = Intent(this, LocationAccessDetailsActivity::class.java)
        startActivity(intent)
    }

    private fun openMartpProjectInfoActivity() {
        val intent = Intent(this, MartpProjectInfoActivity::class.java)
        startActivity(intent)
    }

    private fun verifyPermissionToAccessLocation() {
        val didUserAlreadyGivePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        when{
            didUserAlreadyGivePermission -> {
                openCreateNewMapArtScene()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this@GalleryActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) -> {
                openLocationAccessDetailScene()
            }
            else -> {
                requireLocationPermissionLauncher.launch(
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        }
    }
}