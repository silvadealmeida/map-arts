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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
            Scaffold(
                containerColor = ArtColors.Surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { contentPadding ->
                ChooseStyleContent(Modifier.padding(contentPadding))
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
private fun ChooseStyleContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val styles = buildStylesList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { TopBar() }
        item { HeroSection() }
        item { Spacer(modifier = Modifier.height(24.dp)) }

        // Section label
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Engines",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ArtColors.OnSurface
                )
                Text(
                    text = "${styles.size} styles",
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = ArtColors.Outline
                )
            }
        }

        items(styles) { style ->
            StyleListItem(
                styleModel = style,
                onClick = { navigateToCreateNewArtScreen(context, style.type) }
            )
        }
    }
}

@Composable
private fun TopBar() {
    val onBackPressedDispatcher =
        LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onBackPressedDispatcher?.onBackPressed() },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ArtColors.SurfaceContainerLow)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = ArtColors.OnSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Map-Arts",
                fontFamily = NunitoFamily,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 24.sp,
                color = ArtColors.OnSurface,
                letterSpacing = (-0.5).sp
            )
        }
        IconButton(
            onClick = { },
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ArtColors.SurfaceContainerLow)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info),
                contentDescription = "Info",
                tint = ArtColors.OnSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HeroSection() {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "ART ENGINE",
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = ArtColors.Tertiary,
            letterSpacing = 3.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose Your Style",
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Black,
            fontSize = 30.sp,
            color = ArtColors.OnSurface,
            letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.choose_art_style_description),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = ArtColors.OnSurfaceVariant,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun StyleListItem(
    styleModel: MapArtStyleModel,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ArtColors.SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview thumbnail
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                styleModel.accentColor.copy(alpha = 0.15f),
                                styleModel.accentColor.copy(alpha = 0.05f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(styleModel.drawableImage),
                    contentDescription = null,
                    contentScale = ContentScale.Inside,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                )
            }

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = styleModel.title,
                    fontFamily = NunitoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ArtColors.Primary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = styleModel.description,
                    fontFamily = NunitoFamily,
                    fontSize = 13.sp,
                    color = ArtColors.OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            // Accent dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(styleModel.accentColor, CircleShape)
            )
        }
    }
}

@Composable
private fun buildStylesList(): List<MapArtStyleModel> {
    return listOf(
        MapArtStyleModel(
            title = stringResource(R.string.martp_default),
            description = stringResource(R.string.martp_default_description),
            drawableImage = R.drawable.ic_default_martp_style,
            type = SketchArtType.DEFAULT,
            accentColor = ArtColors.Primary
        ),
        MapArtStyleModel(
            title = stringResource(R.string.cyberpunk),
            description = stringResource(R.string.cyberpunk_description),
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.CYBERPUNK,
            accentColor = ArtColors.TertiaryContainer
        ),
        MapArtStyleModel(
            title = stringResource(R.string.pointillism),
            description = stringResource(R.string.pointillism_description),
            drawableImage = R.drawable.ic_pointllism_martp_style,
            type = SketchArtType.POINTILLISM,
            accentColor = ArtColors.TertiaryFixedDim
        ),
        MapArtStyleModel(
            title = stringResource(R.string.watercolor),
            description = stringResource(R.string.watercolor_description),
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.WATERCOLOR,
            accentColor = Color(0xFF00C9FF)
        ),
        MapArtStyleModel(
            title = stringResource(R.string.heatmap),
            description = stringResource(R.string.heatmap_description),
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.HEATMAP,
            accentColor = ArtColors.Error
        ),
        MapArtStyleModel(
            title = stringResource(R.string.abstract_geometry),
            description = stringResource(R.string.abstract_geometry_description),
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.ABSTRACT_GEOMETRY,
            accentColor = ArtColors.PrimaryFixedDim
        )
    )
}
