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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFF5865F2),
                background = Color(0xFF1E1F22),
                surface = Color(0xFF2B2D31)
            )) {
                RustCordHome()
            }
        }
    }
}

private data class PreviewChannel(val name: String, val unread: Boolean = false)

@Composable
private fun RustCordHome() {
    val channels = listOf(
        PreviewChannel("welcome"),
        PreviewChannel("general", unread = true),
        PreviewChannel("development"),
        PreviewChannel("screenshots")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF1E1F22)) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2D31))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RustCord", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Android preview", color = Color(0xFFB5BAC1), fontSize = 12.sp)
                }
                Text("●", color = Color(0xFF23A55A), fontSize = 12.sp)
                Text("  Prototype", color = Color(0xFFB5BAC1), fontSize = 12.sp)
            }

            Row(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .weight(0.34f)
                        .fillMaxSize()
                        .background(Color(0xFF232428))
                        .padding(10.dp)
                ) {
                    Text("CHANNELS", color = Color(0xFF949BA4), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(channels) { channel ->
                            Text(
                                text = (if (channel.unread) "• " else "") + "# " + channel.name,
                                color = if (channel.unread) Color.White else Color(0xFFB5BAC1),
                                fontWeight = if (channel.unread) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (channel.name == "general") Color(0xFF35373C) else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.66f)
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("# general", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "The Android client foundation is in place.",
                        color = Color(0xFFB5BAC1),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Next: connect the Rust Discord core and load real channels and messages.",
                        color = Color(0xFF949BA4),
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                "Early UI scaffold · No Discord connection yet",
                color = Color(0xFF949BA4),
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2D31))
                    .padding(12.dp)
            )
        }
    }
}
