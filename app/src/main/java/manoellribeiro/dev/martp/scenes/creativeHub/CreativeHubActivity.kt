package manoellribeiro.dev.martp.scenes.creativeHub

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.scenes.chooseArtStyle.ChooseArtStyleActivity
import manoellribeiro.dev.martp.scenes.gallery.GalleryActivity
import manoellribeiro.dev.martp.scenes.locationAcessDetails.LocationAccessDetailsActivity
import manoellribeiro.dev.martp.scenes.martpProjectInfo.MartpProjectInfoActivity

private val HubBackgroundStart = Color(0xFF050A12)
private val HubBackgroundEnd = Color(0xFF102033)
private val HubSurface = Color(0x221A3148)
private val HubSurfaceBorder = Color(0x33FFFFFF)
private val HubSoftText = Color(0xFFB8C6D8)
private val HubAccent = Color(0xFFA8FFE3)
private val HubAccentWarm = Color(0xFFFFD36E)

class CreativeHubActivity : ComponentActivity() {

    private lateinit var requireLocationPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupRequireLocationPermissionLauncher()
        enableEdgeToEdge()
        setContent {
            Scaffold(
                containerColor = HubBackgroundStart,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { contentPadding ->
                CreativeHubScreen(
                    contentPadding = contentPadding,
                    onStartCreating = ::verifyPermissionToAccessLocation,
                    onOpenGallery = ::openGallery,
                    onOpenProjectInfo = ::openProjectInfo
                )
            }
        }
    }

    private fun setupRequireLocationPermissionLauncher() {
        requireLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { wasGranted ->
            if (wasGranted) {
                openChooseStyle()
            } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                openLocationAccessDetailScene()
            }
        }
    }

    private fun verifyPermissionToAccessLocation() {
        val didUserAlreadyGivePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        when {
            didUserAlreadyGivePermission -> openChooseStyle()
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) -> openLocationAccessDetailScene()
            else -> requireLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun openChooseStyle() {
        startActivity(Intent(this, ChooseArtStyleActivity::class.java))
    }

    private fun openGallery() {
        startActivity(Intent(this, GalleryActivity::class.java))
    }

    private fun openProjectInfo() {
        startActivity(Intent(this, MartpProjectInfoActivity::class.java))
    }

    private fun openLocationAccessDetailScene() {
        startActivity(Intent(this, LocationAccessDetailsActivity::class.java))
    }
}

@Composable
private fun CreativeHubScreen(
    contentPadding: PaddingValues,
    onStartCreating: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenProjectInfo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(HubBackgroundStart, Color(0xFF091321), HubBackgroundEnd)
                )
            )
            .padding(contentPadding)
    ) {
        Glow(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter),
            colors = listOf(Color(0x55A8FFE3), Color.Transparent)
        )
        Glow(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .align(Alignment.CenterEnd),
            colors = listOf(Color(0x44FFD36E), Color.Transparent)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .statusBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HubHeader(onOpenProjectInfo = onOpenProjectInfo)
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                HeroPanel()
                ActionPanel(
                    onStartCreating = onStartCreating,
                    onOpenGallery = onOpenGallery
                )
            }
            FooterPanel()
        }
    }
}

@Composable
private fun HubHeader(onOpenProjectInfo: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.creative_hub_overline),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HubAccentWarm
                )
            )
            Text(
                text = stringResource(R.string.app_name),
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
        }
        OutlinedButton(
            onClick = onOpenProjectInfo,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, HubSurfaceBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
        ) {
            Text(text = stringResource(R.string.creative_hub_about_action))
        }
    }
}

@Composable
private fun HeroPanel() {
    Card(
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = HubSurface),
        border = BorderStroke(1.dp, HubSurfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF0F2234))
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_default_martp_style),
                    contentDescription = stringResource(R.string.creative_hub_preview_content_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = stringResource(R.string.creative_hub_title),
                style = TextStyle(
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = stringResource(R.string.creative_hub_description),
                style = TextStyle(
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = HubSoftText
                )
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubChip(label = stringResource(R.string.creative_hub_chip_location))
                HubChip(label = stringResource(R.string.creative_hub_chip_processing))
                HubChip(label = stringResource(R.string.creative_hub_chip_compose))
            }
        }
    }
}

@Composable
private fun ActionPanel(
    onStartCreating: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x1CF5F7FB)),
        border = BorderStroke(1.dp, HubSurfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.creative_hub_actions_title),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = stringResource(R.string.creative_hub_actions_description),
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = HubSoftText
                )
            )
            Button(
                onClick = onStartCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HubAccent,
                    contentColor = Color(0xFF05121A)
                )
            ) {
                Text(
                    text = stringResource(R.string.creative_hub_primary_action),
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                )
            }
            OutlinedButton(
                onClick = onOpenGallery,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, HubSurfaceBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text(
                    text = stringResource(R.string.creative_hub_secondary_action),
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
                )
            }
        }
    }
}

@Composable
private fun FooterPanel() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.creative_hub_footer_title),
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        )
        Text(
            text = stringResource(R.string.creative_hub_footer_description),
            style = TextStyle(fontSize = 13.sp, lineHeight = 20.sp, color = HubSoftText)
        )
        Spacer(modifier = Modifier.size(4.dp))
    }
}

@Composable
private fun HubChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0x16FFFFFF))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFF0F6FF)
            )
        )
    }
}

@Composable
private fun Glow(
    modifier: Modifier,
    colors: List<Color>
) {
    Box(modifier = modifier.background(Brush.radialGradient(colors = colors)))
}

@Preview(showBackground = true)
@Composable
private fun CreativeHubPreview() {
    Scaffold(
        containerColor = HubBackgroundStart,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { contentPadding ->
        CreativeHubScreen(
            contentPadding = contentPadding,
            onStartCreating = {},
            onOpenGallery = {},
            onOpenProjectInfo = {}
        )
    }
}
