package app.rustcord.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DiscordBlurple = Color(0xFF5865F2)
private val AppBackground = Color(0xFF1E1F22)
private val Panel = Color(0xFF2B2D31)
private val Muted = Color(0xFFB5BAC1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = DiscordBlurple,
                background = AppBackground,
                surface = Panel
            )) {
                RustCordApp()
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun RustCordApp() {
    Surface(modifier = Modifier.fillMaxSize(), color = AppBackground) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Panel)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RustCord", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Android", color = Muted, fontSize = 12.sp)
                }
                Text(
                    "NOT CONNECTED",
                    color = Color(0xFFF0B232),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color(0xFF40351F), RoundedCornerShape(6.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("RustCord", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Your RustCord Android client",
                    color = Muted,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    "Discord connection is not available in this build.",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "The desktop networking crate has not yet been adapted and verified for Android. This app will not show sample servers or pretend to be connected.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    "Next engineering milestone: a supported sign-in flow, followed by live server, channel, and message data.",
                    color = Color(0xFF949BA4),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
