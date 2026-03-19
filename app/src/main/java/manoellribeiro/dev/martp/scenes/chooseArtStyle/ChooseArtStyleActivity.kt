package manoellribeiro.dev.martp.scenes.chooseArtStyle

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import manoellribeiro.dev.martp.core.components.compose.theme.NunitoFamily
import manoellribeiro.dev.martp.core.extensions.putExtra
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtActivity

class ChooseArtStyleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { paddingValues ->
                ChooseStyleScreen(modifier = Modifier.padding(paddingValues))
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
private fun ChooseStyleScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val styles = styleCards()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF050711), Color(0xFF0B1226), Color(0xFF05070D))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(30.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
                        .padding(22.dp)
                ) {
                    Text(
                        text = "STYLE LAB",
                        color = Color(0xFF72F1D1),
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Escolha um preset e entre direto no editor novo.",
                        color = Color.White,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        lineHeight = 32.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Essa tela agora funciona como biblioteca de entrada. O ajuste fino de filtros e camadas acontece dentro do studio.",
                        color = Color.White.copy(alpha = 0.72f),
                        fontFamily = NunitoFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            items(styles) { style ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(style.background, RoundedCornerShape(26.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                        .clickable { navigateToCreateNewArtScreen(context, style.type) }
                        .padding(20.dp)
                ) {
                    Text(
                        text = style.title,
                        color = Color.White,
                        fontFamily = NunitoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = style.description,
                        color = Color.White.copy(alpha = 0.72f),
                        fontFamily = NunitoFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = style.tag,
                                color = Color.White,
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Button(
                            onClick = { navigateToCreateNewArtScreen(context, style.type) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF72F1D1),
                                contentColor = Color(0xFF04111D)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Abrir studio",
                                fontFamily = NunitoFamily,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StyleLabCard(
    val type: SketchArtType,
    val title: String,
    val description: String,
    val tag: String,
    val background: Brush
)

private fun styleCards() = listOf(
    StyleLabCard(
        type = SketchArtType.CYBERPUNK,
        title = "Cyberpunk Pulse",
        description = "Contraste alto, ruas eletricas e leitura noturna para quem quer um editor mais radical.",
        tag = "neon grid",
        background = Brush.linearGradient(listOf(Color(0x332E90FA), Color(0x33141A2F)))
    ),
    StyleLabCard(
        type = SketchArtType.WATERCOLOR,
        title = "Watercolor Drift",
        description = "Leva a malha urbana para um campo mais suave, fluido e atmosferico.",
        tag = "soft blend",
        background = Brush.linearGradient(listOf(Color(0x339BDBFF), Color(0x33151D28)))
    ),
    StyleLabCard(
        type = SketchArtType.ABSTRACT_GEOMETRY,
        title = "Abstract Geometry",
        description = "Recorta o mapa com peso grafico e linguagem de poster editorial.",
        tag = "bento poster",
        background = Brush.linearGradient(listOf(Color(0x33FFB86B), Color(0x33221710)))
    ),
    StyleLabCard(
        type = SketchArtType.HEATMAP,
        title = "Heatmap Drive",
        description = "Traduz densidade e pulso urbano em uma camada intensa para social remix.",
        tag = "density core",
        background = Brush.linearGradient(listOf(Color(0x33FF6B8A), Color(0x33211318)))
    ),
    StyleLabCard(
        type = SketchArtType.POINTILLISM,
        title = "Pointillism Scatter",
        description = "Cria textura de pigmento e uma leitura mais artistica para ruas e bordas.",
        tag = "grain dots",
        background = Brush.linearGradient(listOf(Color(0x33D5D0FF), Color(0x33181627)))
    ),
    StyleLabCard(
        type = SketchArtType.DEFAULT,
        title = "Studio Default",
        description = "Base limpa para quem quer foco no lugar e menos interferencia visual.",
        tag = "clean map",
        background = Brush.linearGradient(listOf(Color(0x332E4C89), Color(0x3310161F)))
    )
)
