package manoellribeiro.dev.martp.scenes.chooseArtStyle

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.extensions.putExtra
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtActivity

private val ScreenBackgroundStart = Color(0xFF07111B)
private val ScreenBackgroundEnd = Color(0xFF13293D)
private val CardBackground = Color(0x260E2233)
private val CardBorder = Color(0x2FFFFFFF)
private val SoftText = Color(0xFFB7C8D9)
private val AccentColor = Color(0xFFFFD36E)

class ChooseArtStyleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold(
                containerColor = ScreenBackgroundStart,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { contentPadding ->
                ChooseArtStyleScreen(contentPadding)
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
private fun ChooseArtStyleScreen(contentPadding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ScreenBackgroundStart, Color(0xFF0A1824), ScreenBackgroundEnd)
                )
            )
            .padding(contentPadding)
    ) {
        BackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .align(Alignment.TopCenter),
            colors = listOf(Color(0x66A8FFE3), Color(0x22A8FFE3), Color.Transparent)
        )
        BackgroundGlow(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .align(Alignment.TopEnd),
            colors = listOf(Color(0x55FFD36E), Color.Transparent)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Header() }
            item { HeroCard() }
            item { StyleDescription() }
            item { ListOfStyles() }
        }
    }
}

@Composable
private fun BackgroundGlow(
    modifier: Modifier,
    colors: List<Color>
) {
    Box(
        modifier = modifier.background(brush = Brush.radialGradient(colors = colors))
    )
}

@Composable
private fun ListOfStyles() {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ArtStyleCard(
            modifier = Modifier.clickable {
                navigateToCreateNewArtScreen(context, SketchArtType.DEFAULT)
            },
            mapStyleModel = MapArtStyleModel(
                title = stringResource(R.string.martp_default),
                description = stringResource(R.string.martp_default_description),
                drawableImage = R.drawable.ic_default_martp_style,
                badge = stringResource(R.string.choose_art_style_default_badge)
            )
        )
        ArtStyleCard(
            modifier = Modifier.clickable {
                navigateToCreateNewArtScreen(context, SketchArtType.POINTILLISM)
            },
            mapStyleModel = MapArtStyleModel(
                title = stringResource(R.string.pointillism),
                description = stringResource(R.string.pointillism_description),
                drawableImage = R.drawable.ic_pointllism_martp_style,
                badge = stringResource(R.string.choose_art_style_pointillism_badge)
            )
        )
    }
}

@Composable
private fun StyleDescription() {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x1AF5F7FB)),
        border = BorderStroke(1.dp, Color(0x29FFFFFF))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.choose_art_style_style_section),
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.choose_art_style_description),
                style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, color = SoftText)
            )
        }
    }
}

@Composable
private fun HeroCard() {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x2B0F2230)),
        border = BorderStroke(1.dp, Color(0x33FFFFFF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.choose_art_style_hero_eyebrow),
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentColor)
            )
            Text(
                text = stringResource(R.string.choose_art_style_hero_title),
                style = TextStyle(fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
                text = stringResource(R.string.choose_art_style_hero_description),
                style = TextStyle(fontSize = 15.sp, lineHeight = 24.sp, color = SoftText)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassChip(label = stringResource(R.string.choose_art_style_live_location))
                GlassChip(label = stringResource(R.string.choose_art_style_native_rendering))
                GlassChip(label = stringResource(R.string.choose_art_style_kotlin_first))
            }
        }
    }
}

@Composable
private fun Header() {
    val activity = LocalContext.current as ComponentActivity
    BackHandler {
        activity.onBackPressedDispatcher.onBackPressed()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                activity.onBackPressedDispatcher.onBackPressed()
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.back),
                tint = Color.White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.choose_art_style_title),
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
                text = stringResource(R.string.choose_art_style_preview_label),
                style = TextStyle(fontSize = 13.sp, color = SoftText)
            )
        }
        Spacer(modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun GlassChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0x1FFFFFFF))
            .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(999.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFFEAF2FF))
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
            .navigationBarsPadding(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF122739))
            ) {
                Image(
                    painter = painterResource(mapStyleModel.drawableImage),
                    contentDescription = mapStyleModel.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            GlassChip(label = mapStyleModel.badge)
            Text(
                text = mapStyleModel.title,
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
                text = mapStyleModel.description,
                style = TextStyle(fontSize = 14.sp, lineHeight = 22.sp, color = SoftText)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Scaffold(
        containerColor = ScreenBackgroundStart,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { contentPadding ->
        ChooseArtStyleScreen(contentPadding)
    }
}
