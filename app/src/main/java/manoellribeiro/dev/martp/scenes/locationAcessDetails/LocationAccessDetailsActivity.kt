package manoellribeiro.dev.martp.scenes.locationAcessDetails

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.NunitoFamily
import manoellribeiro.dev.martp.core.extensions.putExtra
import manoellribeiro.dev.martp.core.models.failures.SketchArtType
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtActivity

class LocationAccessDetailsActivity : ComponentActivity() {

    private lateinit var requireLocationPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setupRequireLocationPermissionLauncher()

        setContent {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF050711),
                                    Color(0xFF0B1226),
                                    Color(0xFF05070D)
                                )
                            )
                        )
                        .padding(paddingValues)
                ) {
                    PermissionBackdrop()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(32.dp),
                            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(32.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(Color(0x2272F1D1), CircleShape)
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_my_location),
                                        contentDescription = null,
                                        tint = Color(0xFF72F1D1),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                Text(
                                    text = "Localizacao para um mapa realmente vivo",
                                    color = Color.White,
                                    fontFamily = NunitoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp,
                                    lineHeight = 32.sp
                                )

                                Text(
                                    text = "O novo editor usa sua posicao para centralizar o MapLibre, preparar o snapshot com coordenadas e reagir como o layout de mapa que voce pediu.",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontFamily = NunitoFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PermissionPill("Live position")
                                    PermissionPill("Snapshot footer")
                                    PermissionPill("Tilt reactive")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { requireLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF72F1D1),
                                        contentColor = Color(0xFF04111D)
                                    )
                                ) {
                                    Text(
                                        text = "Enable live map",
                                        fontFamily = NunitoFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "A localizacao serve para gerar a obra e enquadrar o mapa. Nao existe dupla CTA aqui: o fluxo segue direto para o studio.",
                                    color = Color.White.copy(alpha = 0.58f),
                                    fontFamily = NunitoFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setupRequireLocationPermissionLauncher() {
        requireLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { wasGranted ->
            if (wasGranted) {
                val intent = Intent(this, CreateNewMapArtActivity::class.java)
                intent.putExtra(SketchArtType.CYBERPUNK)
                startActivity(intent)
                finish()
            }
        }
    }
}

@Composable
private fun PermissionBackdrop() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val points = listOf(
            Offset(size.width * 0.18f, size.height * 0.2f),
            Offset(size.width * 0.76f, size.height * 0.26f),
            Offset(size.width * 0.34f, size.height * 0.7f),
            Offset(size.width * 0.82f, size.height * 0.8f)
        )
        points.forEachIndexed { index, point ->
            drawCircle(
                color = if (index % 2 == 0) Color(0xFF72F1D1).copy(alpha = 0.08f) else Color(0xFF2E90FA).copy(alpha = 0.08f),
                radius = 120f - (index * 14f),
                center = point
            )
        }
    }
}

@Composable
private fun PermissionPill(text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
    ) {
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.84f),
            fontFamily = NunitoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
