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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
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
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TwColors.DeepSpace)
            ) {
                // Background Glows (Modern UI accents)
                Box(
                    modifier = Modifier
                        .size(400.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 150.dp, y = 150.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(TwColors.SecondaryNeon.copy(alpha = 0.2f), Color.Transparent)
                            )
                        )
                )
                
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .align(Alignment.TopStart)
                        .offset(x = (-100).dp, y = (-50).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(TwColors.PrimaryNeon.copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    floatingActionButton = {
                        if (state is GalleryUiState.NotEmptyList || state is GalleryUiState.EmptyList) {
                            ModernFAB { verifyPermissionToAccessLocation() }
                        }
                    }
                ) { contentPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                    ) {
                        GalleryHeader(onInfoClick = { openMartpProjectInfoActivity() })
                        
                        when (val currentState = state) {
                            GalleryUiState.Loading -> GalleryLoading()
                            GalleryUiState.EmptyList -> GalleryEmptyState { verifyPermissionToAccessLocation() }
                            is GalleryUiState.NotEmptyList -> GalleryGrid(
                                mapArts = currentState.mapArts,
                                onShareClick = { shareArtImage(it) }
                            )
                            is GalleryUiState.Error -> GalleryError(
                                message = stringResource(currentState.failure.messageToBeDisplayedToUserId),
                                onRetry = { viewModel.getUserMapArts() }
                            )
                            null -> {}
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

    @Composable
    private fun ModernFAB(onClick: () -> Unit) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = Color.Transparent,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
            modifier = Modifier
                .padding(16.dp)
                .size(72.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(TwColors.SecondaryNeon, TwColors.PrimaryNeon)
                    ),
                    CircleShape
                )
                .twNeonBorder()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_my_location),
                contentDescription = "Create New Art",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }

    @Composable
    private fun GalleryHeader(onInfoClick: () -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Map Arts",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White, 
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        letterSpacing = (-1).sp
                    )
                )
                Text(
                    text = stringResource(R.string.gallery).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TwColors.PrimaryNeon,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            IconButton(
                onClick = onInfoClick,
                modifier = Modifier.twGlass()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = "Info",
                    tint = Color.White
                )
            }
        }
    }

    @Composable
    private fun GalleryGrid(mapArts: List<MapArtEntity>, onShareClick: (String) -> Unit) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mapArts) { art ->
                ModernArtCard(art, onShareClick)
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    @Composable
    private fun ModernArtCard(art: MapArtEntity, onShareClick: (String) -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .twGlass()
                .clickable { /* Detail View can be added later */ }
        ) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                AsyncImage(
                    model = File(art.imagePathLocation),
                    contentDescription = art.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                IconButton(
                    onClick = { onShareClick(art.imagePathLocation) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = art.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!art.description.isNullOrBlank()) {
                    Text(
                        text = art.description,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    @Composable
    private fun GalleryLoading() {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = TwColors.PrimaryNeon)
        }
    }

    @Composable
    private fun GalleryEmptyState(onCreateClick: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(TwColors.PrimaryNeon.copy(alpha = 0.05f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_adventure_map),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.gallery_empty_state_state_message),
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White.copy(alpha = 0.8f), 
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 24.sp
                )
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(containerColor = TwColors.SecondaryNeon),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .height(56.dp)
                    .twNeonBorder()
            ) {
                Text(
                    stringResource(R.string.create_new_art).uppercase(), 
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }

    @Composable
    private fun GalleryError(message: String, onRetry: () -> Unit) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = message, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = TwColors.PrimaryNeon)) {
                Text(stringResource(R.string.try_again), color = Color.Black)
            }
        }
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