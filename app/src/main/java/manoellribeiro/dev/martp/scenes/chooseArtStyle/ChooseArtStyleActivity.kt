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
import androidx.compose.foundation.lazy.LazyRow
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
        // ── TopAppBar (frosted glass style, matching explorar_arte) ──
        item { TopAppBar() }

        // ── Category Chips (horizontal scroll, matching explorar_arte) ──
        item {
            LazyRow(
                modifier = Modifier.padding(bottom = 24.dp),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = {},
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArtColors.Primary,
                            contentColor = ArtColors.OnPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            "All Styles",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
                val categories = listOf("Classic", "Abstract", "Reactive", "Experimental")
                items(categories) { cat ->
                    FilledTonalButton(
                        onClick = {},
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ArtColors.SurfaceContainerLow,
                            contentColor = ArtColors.OnSurfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                    ) {
                        Text(
                            cat,
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // ── "Artworks Near You" → "Featured Styles" Carousel ──
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "CURATED SELECTION",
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
                    fontStyle = FontStyle.Italic,
                    fontSize = 28.sp,
                    color = ArtColors.OnSurface
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Horizontal cards 4:5 aspect with scrim (exact copy of explorar_arte)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(styles.take(3)) { style ->
                    // Card 280dp wide, 4:5 aspect, rounded-xl, shadow
                    Box(
                        modifier = Modifier
                            .width(260.dp)
                            .aspectRatio(4f / 5f)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        // Background gradient with accent color
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            style.accentColor.copy(alpha = 0.15f),
                                            style.accentColor.copy(alpha = 0.05f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(style.drawableImage),
                                contentDescription = null,
                                contentScale = ContentScale.Inside,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(40.dp)
                            )
                        }
                        // Scrim gradient (from-primary/80)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            ArtColors.Primary.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                        )
                        // Bottom text overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = style.type.name.replace("_", " "),
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = style.title,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        }
                        // Clickable overlay
                        Surface(
                            onClick = { navigateToCreateNewArtScreen(context, style.type) },
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxSize()
                        ) {}
                    }
                }
            }
        }

        // ── "Top Galleries" → "All Styles" section (rounded-t-[40px] bg) ──
        item { Spacer(modifier = Modifier.height(32.dp)) }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        ArtColors.SurfaceContainerLow,
                        RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                // Header row with dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All Styles",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = ArtColors.OnSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).background(ArtColors.Tertiary, CircleShape))
                        Box(Modifier.size(6.dp).background(ArtColors.OutlineVariant, CircleShape))
                        Box(Modifier.size(6.dp).background(ArtColors.OutlineVariant, CircleShape))
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Style items (matching "Gallery 1/2" pattern exactly)
                styles.forEach { style ->
                    StyleCard(
                        style = style,
                        onClick = { navigateToCreateNewArtScreen(context, style.type) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Featured CTA callout (matching "Meet the Curators" block)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ArtColors.PrimaryContainer)
                        .padding(28.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.65f)) {
                        Text(
                            text = "Create Your Art",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 22.sp,
                            color = ArtColors.OnPrimary,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pick a style above and transform your location into unique map art.",
                            fontFamily = NunitoFamily,
                            fontSize = 13.sp,
                            color = ArtColors.OnPrimaryContainer.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { navigateToCreateNewArtScreen(context, SketchArtType.DEFAULT) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArtColors.Tertiary,
                                contentColor = ArtColors.OnTertiary
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Text(
                                "Quick Start",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    // Decorative icon (palette) - top right
                    Icon(
                        painter = painterResource(R.drawable.ic_martp_logo),
                        contentDescription = null,
                        tint = ArtColors.OnPrimary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
        }
    }
}

// ── TopAppBar: exactly matching explorar_arte header ──
@Composable
private fun TopAppBar() {
    val onBackPressedDispatcher =
        LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = { onBackPressedDispatcher?.onBackPressed() },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = ArtColors.Primary,
                modifier = Modifier.size(24.dp)
            )
        }

        // Center title (italic serif style, matching "Map-Arts" in header)
        Text(
            text = "Map-Arts",
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontSize = 22.sp,
            color = ArtColors.OnSurface,
            letterSpacing = (-0.5).sp
        )

        IconButton(
            onClick = { },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info),
                contentDescription = "Settings",
                tint = ArtColors.Primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ── Style Card: matching "Gallery item" pattern from explorar_arte exactly ──
// bg-surface-container-lowest p-4 rounded-xl flex items-center gap-4
@Composable
private fun StyleCard(style: MapArtStyleModel, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = ArtColors.SurfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thumbnail 80x80 rounded-lg (matching w-20 h-20 from HTML)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                style.accentColor.copy(alpha = 0.2f),
                                style.accentColor.copy(alpha = 0.06f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(style.drawableImage),
                    contentDescription = null,
                    contentScale = ContentScale.Inside,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            // Info section
            Column(modifier = Modifier.weight(1f)) {
                // Title row with badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        // Title (font-bold text-lg text-primary)
                        Text(
                            text = style.title,
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = ArtColors.Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Subtitle (text-sm text-on-surface-variant)
                        Text(
                            text = style.description,
                            fontFamily = NunitoFamily,
                            fontSize = 13.sp,
                            color = ArtColors.OnSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 17.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    // Badge (bg-tertiary-container, matching "Gold Tier")
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ArtColors.TertiaryContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = style.type.name.replace("_", " "),
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = ArtColors.OnTertiaryContainer,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Meta row (matching location_on + star pattern)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Type indicator dot + label
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(style.accentColor, CircleShape)
                        )
                        Text(
                            text = if (style.type == SketchArtType.DEFAULT) "Classic" else "Creative",
                            fontFamily = NunitoFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = ArtColors.OnSurfaceVariant
                        )
                    }
                    // Interactive badge
                    Text(
                        text = "Interactive",
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ArtColors.OnSurfaceVariant
                    )
                }
            }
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
