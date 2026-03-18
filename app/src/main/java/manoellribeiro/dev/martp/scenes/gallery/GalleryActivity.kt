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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
                    .background(Color(0xFF0F0F1A))
            ) {
                // Background Glow
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 100.dp, y = 100.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x2200F2FE), Color.Transparent)
                            )
                        )
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    floatingActionButton = {
                        if (state is GalleryUiState.NotEmptyList || state is GalleryUiState.EmptyList) {
                            FloatingActionButton(
                                onClick = { verifyPermissionToAccessLocation() },
                                containerColor = Color(0xFF6200EE),
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(64.dp)
                                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_my_location),
                                    contentDescription = "Create New Art",
                                    modifier = Modifier.size(28.dp)
                                )
                            }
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
                            is GalleryUiState.NotEmptyList -> GalleryList(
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
    private fun GalleryHeader(onInfoClick: () -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Martp",
                    style = TextScreenTitle.copy(
                        color = Color.White, 
                        fontSize = 28.sp, 
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = stringResource(R.string.gallery),
                    style = TextGraySubTitle.copy(color = Color.White.copy(alpha = 0.5f))
                )
            }
            IconButton(
                onClick = onInfoClick,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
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
    private fun GalleryList(mapArts: List<MapArtEntity>, onShareClick: (String) -> Unit) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(mapArts) { art ->
                GalleryArtCard(art, onShareClick)
            }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    @Composable
    private fun GalleryArtCard(art: MapArtEntity, onShareClick: (String) -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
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
                            .padding(16.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = art.title,
                        style = TextTitle.copy(color = Color.White, fontSize = 18.sp)
                    )
                    if (!art.description.isNullOrBlank()) {
                        Text(
                            text = art.description,
                            style = TextGraySubTitle.copy(color = Color.White.copy(alpha = 0.6f)),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun GalleryLoading() {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF6200EE))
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
            Image(
                painter = painterResource(R.drawable.ic_adventure_map),
                contentDescription = null,
                modifier = Modifier.size(180.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.gallery_empty_state_state_message),
                style = TextMiddleScreenInfoText.copy(color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.create_new_art), modifier = Modifier.padding(horizontal = 8.dp))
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
            Button(onClick = onRetry) {
                Text(stringResource(R.string.try_again))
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