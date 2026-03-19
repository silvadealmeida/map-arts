package manoellribeiro.dev.martp.scenes.chooseArtStyle

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.*
import manoellribeiro.dev.martp.core.extensions.putExtra
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtActivity

class ChooseArtStyleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Dark Mode "Dream Stack" UI
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F0F1A)) // Deep space background
            ) {
                // Background Gradient Glow
                Box(
                    modifier = Modifier
                        .size(400.dp)
                        .offset(x = (-100).dp, y = (-100).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0x336200EE), Color.Transparent)
                            )
                        )
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { contentPadding ->
                    Column(modifier = Modifier.padding(contentPadding)) {
                        Header()
                        StyleDescription()
                        ListOfStyles()
                    }
                }
            }
        }
    }
}

private fun navigateToCreateNewArtScreen(context: Context, type: SketchArtType) {
    val intent = Intent(context, CreateNewMapArtActivity::class.java)
    intent.putExtra(type)
    context.startActivity(intent)
    (context as ComponentActivity).finish()
}

@Composable
private fun ListOfStyles() {
    val context = LocalContext.current
    val styles = listOf(
        MapArtStyleModel(
            title = stringResource(R.string.martp_default),
            description = stringResource(R.string.martp_default_description),
            drawableImage = R.drawable.ic_default_martp_style,
            type = SketchArtType.DEFAULT
        ),
        MapArtStyleModel(
            title = stringResource(R.string.pointillism),
            description = stringResource(R.string.pointillism_description),
            drawableImage = R.drawable.ic_pointllism_martp_style,
            type = SketchArtType.POINTILLISM
        ),
        MapArtStyleModel(
            title = stringResource(R.string.cyberpunk),
            description = stringResource(R.string.cyberpunk_description),
            drawableImage = R.drawable.ic_martp_logo, // Placeholder
            type = SketchArtType.CYBERPUNK
        ),
        MapArtStyleModel(
            title = stringResource(R.string.watercolor),
            description = stringResource(R.string.watercolor_description),
            drawableImage = R.drawable.ic_martp_logo, // Placeholder
            type = SketchArtType.WATERCOLOR
        ),
        MapArtStyleModel(
            title = stringResource(R.string.abstract_geometry),
            description = stringResource(R.string.abstract_geometry_description),
            drawableImage = R.drawable.ic_martp_logo, // Placeholder
            type = SketchArtType.ABSTRACT_GEOMETRY
        ),
        MapArtStyleModel(
            title = stringResource(R.string.heatmap),
            description = stringResource(R.string.heatmap_description),
            drawableImage = R.drawable.ic_martp_logo, // Placeholder
            type = SketchArtType.HEATMAP
        )
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(styles) { style ->
            ArtStyleCard(
                modifier = Modifier.clickable {
                    navigateToCreateNewArtScreen(context, style.type)
                },
                mapStyleModel = style
            )
        }
    }
}

@Composable
private fun StyleDescription() {
    Text(
        text = stringResource(R.string.choose_art_style_description),
        style = TextMiddleScreenInfoText.copy(color = Color.White.copy(alpha = 0.7f)),
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
private fun Header() {
    val onBackPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { onBackPressedDispatcher?.onBackPressed() },
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.choose_art_style_title),
            style = TextScreenTitle.copy(color = Color.White, fontSize = 20.sp)
        )
    }
}

@Composable
fun ArtStyleCard(
    mapStyleModel: MapArtStyleModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
    ) {
        Box(modifier = Modifier
            .fillMaxSize()
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.2f))
                ) {
                    Image(
                        painter = painterResource(mapStyleModel.drawableImage),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = mapStyleModel.title,
                    style = TextTitle.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = mapStyleModel.description,
                    style = TextGraySubTitle.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp),
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}
