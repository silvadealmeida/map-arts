package manoellribeiro.dev.martp.scenes.martpProjectInfo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import manoellribeiro.dev.martp.R
import manoellribeiro.dev.martp.core.components.compose.theme.*

class MartpProjectInfoActivity : ComponentActivity() {

    companion object {
        private const val GITHUB_PROFILE_URL = "https://github.com/manoellribeiro"
        private const val MARTP_GITHUB_REPOSITORY_URL = "https://github.com/manoellribeiro/map-arts"
        private const val LINKEDIN_PROFILE_URL = "https://www.linkedin.com/in/manoellribeiro/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfoScreenContent(
                onBackClick = { finish() },
                onUrlClick = { openUrl(it) }
            )
        }
    }

    @Composable
    private fun InfoScreenContent(onBackClick: () -> Unit, onUrlClick: (String) -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F0F1A))
        ) {
            // Background Glow
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-50).dp, y = (-50).dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x226200EE), Color.Transparent)
                        )
                    )
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { contentPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "About Martp",
                        style = TextScreenTitle.copy(color = Color.White, fontSize = 32.sp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.martp_info_description),
                            style = TextMiddleScreenInfoText.copy(
                                color = Color.White.copy(alpha = 0.8f),
                                lineHeight = 24.sp
                            ),
                            modifier = Modifier.padding(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Connect",
                        style = TextTitle.copy(color = Color.White, fontSize = 20.sp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SocialRow(
                        iconRes = R.drawable.ic_github,
                        label = "GitHub Profile",
                        onClick = { onUrlClick(GITHUB_PROFILE_URL) }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    SocialRow(
                        iconRes = R.drawable.ic_code_base,
                        label = "Project Repository",
                        onClick = { onUrlClick(MARTP_GITHUB_REPOSITORY_URL) }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    SocialRow(
                        iconRes = R.drawable.ic_linkedin,
                        label = "LinkedIn",
                        onClick = { onUrlClick(LINKEDIN_PROFILE_URL) }
                    )

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }

    @Composable
    private fun SocialRow(iconRes: Int, label: String, onClick: () -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = label,
                    style = TextTitle.copy(color = Color.White, fontWeight = FontWeight.Medium)
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_share), // Using share as an external link icon
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    private fun openUrl(url: String) {
        val uri = Uri.parse(url)
        val intent = Intent(Intent.ACTION_VIEW, uri)
        startActivity(intent)
    }
}