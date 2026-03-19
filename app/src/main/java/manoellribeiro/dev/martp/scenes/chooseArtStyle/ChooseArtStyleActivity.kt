package manoellribeiro.dev.martp.scenes.chooseArtStyle

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TwColors.DeepSpace)
            ) {
                // Background glow: top-left purple
                Box(
                    modifier = Modifier
                        .size(500.dp)
                        .align(Alignment.TopStart)
                        .offset(x = (-180).dp, y = (-180).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    TwColors.SecondaryNeon.copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Background glow: bottom-right cyan
                Box(
                    modifier = Modifier
                        .size(400.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 150.dp, y = 150.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    TwColors.PrimaryNeon.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                // Mid-center pink glow
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 120.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    TwColors.CyberPink.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { contentPadding ->
                    ChooseStyleContent(Modifier.padding(contentPadding))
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
private fun ChooseStyleContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val styles = buildStylesList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header
        item { Header() }

        // Description + count badge
        item { StyleDescription(count = styles.size) }

        // Featured hero card (first style)
        item {
            Spacer(modifier = Modifier.height(8.dp))
            FeaturedStyleCard(
                styleModel = styles.first(),
                onClick = { navigateToCreateNewArtScreen(context, styles.first().type) }
            )
        }

        // Section label
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "MORE STYLES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Box(
                    modifier = Modifier
                        .height(1.dp)
                        .weight(1f)
                        .padding(start = 16.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        // Horizontal carousel of remaining styles
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(styles.drop(1)) { style ->
                    CompactStyleCard(
                        styleModel = style,
                        onClick = { navigateToCreateNewArtScreen(context, style.type) }
                    )
                }
            }
        }

        // Bottom section: All styles grid
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ALL ENGINES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Box(
                    modifier = Modifier
                        .height(1.dp)
                        .weight(1f)
                        .padding(start = 16.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        // Grid in pairs
        val pairs = styles.chunked(2)
        items(pairs) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                pair.forEach { style ->
                    Box(modifier = Modifier.weight(1f)) {
                        GridStyleCard(
                            styleModel = style,
                            onClick = { navigateToCreateNewArtScreen(context, style.type) }
                        )
                    }
                }
                // Fill space if odd number
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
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
            description = "The classic, clean map aesthetics. Pure cartographic beauty with minimal distortion.",
            drawableImage = R.drawable.ic_default_martp_style,
            type = SketchArtType.DEFAULT,
            accentColor = TwColors.PrimaryNeon
        ),
        MapArtStyleModel(
            title = "Cyberpunk",
            description = "Glitchy neon vibes for your city.",
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.CYBERPUNK,
            accentColor = TwColors.CyberPink
        ),
        MapArtStyleModel(
            title = "Pointillism",
            description = "Artistic dots and textures.",
            drawableImage = R.drawable.ic_pointllism_martp_style,
            type = SketchArtType.POINTILLISM,
            accentColor = Color(0xFFFFCC00)
        ),
        MapArtStyleModel(
            title = "Watercolor",
            description = "Smooth, painted gradients.",
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.WATERCOLOR,
            accentColor = Color(0xFF00C9FF)
        ),
        MapArtStyleModel(
            title = "Heatmap",
            description = "Visualize the urban energy.",
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.HEATMAP,
            accentColor = Color(0xFFFF4D4D)
        ),
        MapArtStyleModel(
            title = "Abstract",
            description = "Geometric deconstruction.",
            drawableImage = R.drawable.ic_martp_logo,
            type = SketchArtType.ABSTRACT_GEOMETRY,
            accentColor = Color(0xFFA29BFE)
        )
    )
}

@Composable
private fun Header() {
    val onBackPressedDispatcher =
        LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onBackPressedDispatcher?.onBackPressed() },
                modifier = Modifier
                    .size(44.dp)
                    .twGlass()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Art Engine",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp,
                        letterSpacing = (-1).sp
                    )
                )
                Text(
                    text = "SELECT STYLE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TwColors.PrimaryNeon,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Decorative dot indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i == 1) 8.dp else 5.dp)
                        .background(
                            if (i == 1) TwColors.PrimaryNeon
                            else TwColors.PrimaryNeon.copy(alpha = 0.3f),
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun StyleDescription(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Select an engine to transform your location into art.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White.copy(alpha = 0.45f),
                lineHeight = 20.sp
            ),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(TwColors.PrimaryNeon.copy(alpha = 0.1f))
                .border(1.dp, TwColors.PrimaryNeon.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$count",
                color = TwColors.PrimaryNeon,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─── Featured Hero Card ─────────────────────────────────────────────────────

@Composable
private fun FeaturedStyleCard(
    styleModel: MapArtStyleModel,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "heroScale"
    )

    // Animated shimmer
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .scale(scale),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            styleModel.accentColor.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.03f),
                            styleModel.accentColor.copy(alpha = 0.05f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            styleModel.accentColor.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.08f),
                            styleModel.accentColor.copy(alpha = 0.15f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .drawBehind {
                    // Animated shimmer line
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent
                            ),
                            startX = size.width * (shimmerX - 0.2f),
                            endX = size.width * (shimmerX + 0.2f)
                        )
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Preview image
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    styleModel.accentColor.copy(alpha = 0.18f),
                                    styleModel.accentColor.copy(alpha = 0.03f)
                                )
                            )
                        )
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        styleModel.accentColor.copy(alpha = 0.25f),
                                        Color.Transparent
                                    ),
                                    radius = size.minDimension * 0.7f
                                ),
                                center = Offset(size.width * 0.7f, size.height * 0.3f),
                                radius = size.minDimension * 0.5f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(styleModel.drawableImage),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Info
                Column(modifier = Modifier.weight(1f)) {
                    // "RECOMMENDED" chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        styleModel.accentColor.copy(alpha = 0.2f),
                                        styleModel.accentColor.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "RECOMMENDED",
                            color = styleModel.accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = styleModel.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = styleModel.description,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // CTA Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Start creating",
                            color = styleModel.accentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = " →",
                            color = styleModel.accentColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ─── Compact Horizontal Card ────────────────────────────────────────────────

@Composable
private fun CompactStyleCard(
    styleModel: MapArtStyleModel,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "compactScale"
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = Modifier
            .width(160.dp)
            .scale(scale),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.04f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            styleModel.accentColor.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    RoundedCornerShape(18.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    styleModel.accentColor.copy(alpha = 0.12f),
                                    styleModel.accentColor.copy(alpha = 0.02f)
                                )
                            )
                        )
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        styleModel.accentColor.copy(alpha = 0.2f),
                                        Color.Transparent
                                    ),
                                    radius = size.minDimension * 0.6f
                                ),
                                center = Offset(size.width * 0.75f, size.height * 0.25f),
                                radius = size.minDimension * 0.5f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(styleModel.drawableImage),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(styleModel.accentColor, CircleShape)
                    )
                    Text(
                        text = styleModel.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = styleModel.description,
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// ─── Grid Style Card ────────────────────────────────────────────────────────

@Composable
fun GridStyleCard(
    styleModel: MapArtStyleModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(100),
        label = "gridScale"
    )

    Card(
        onClick = {
            isPressed = true
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.04f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            styleModel.accentColor.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Preview area with accent glow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    styleModel.accentColor.copy(alpha = 0.12f),
                                    styleModel.accentColor.copy(alpha = 0.02f)
                                )
                            )
                        )
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        styleModel.accentColor.copy(alpha = 0.2f),
                                        Color.Transparent
                                    ),
                                    radius = size.minDimension * 0.6f
                                ),
                                center = Offset(size.width * 0.8f, size.height * 0.2f),
                                radius = size.minDimension * 0.5f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(styleModel.drawableImage),
                        contentDescription = null,
                        contentScale = ContentScale.Inside,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Accent dot + Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(styleModel.accentColor, CircleShape)
                    )
                    Text(
                        text = styleModel.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = styleModel.description,
                    color = Color.White.copy(alpha = 0.38f),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Type badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(styleModel.accentColor.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = styleModel.type.name.replace("_", " "),
                        color = styleModel.accentColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
