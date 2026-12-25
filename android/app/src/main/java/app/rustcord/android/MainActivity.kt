package app.rustcord.android

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture

private val Blurple = Color(0xFF5865F2)
private val Background = Color(0xFF1E1F22)
private val Panel = Color(0xFF2B2D31)
private val Muted = Color(0xFFB5BAC1)
private val MainHandler = Handler(Looper.getMainLooper())

data class Guild(val id: String, val name: String)
data class Channel(val id: String, val guildId: String, val name: String, val type: Int)
data class ChatMessage(val id: String, val channelId: String, val author: String, val content: String, val timestamp: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Blurple, background = Background, surface = Panel)) {
                RustCordScreen()
            }
        }
    }
}

@Composable
private fun RustCordScreen() {
    var token by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Disconnected") }
    var error by remember { mutableStateOf("") }
    var client by remember { mutableStateOf<BotDiscordClient?>(null) }
    var selectedGuild by remember { mutableStateOf<Guild?>(null) }
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    var draft by remember { mutableStateOf("") }
    val guilds = remember { mutableStateListOf<Guild>() }
    val channels = remember { mutableStateListOf<Channel>() }
    val messages = remember { mutableStateListOf<ChatMessage>() }

    fun disconnect() {
        client?.close()
        client = null
        guilds.clear()
        channels.clear()
        messages.clear()
        selectedGuild = null
        selectedChannel = null
        status = "Disconnected"
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RustCord", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Bot client · $status", color = Muted, fontSize = 12.sp)
                }
                if (client != null) TextButton(onClick = { disconnect() }) { Text("Disconnect") }
            }

            if (client == null) {
                Column(modifier = Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Connect a Discord bot", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Paste a bot token created in the Discord Developer Portal. This client uses the supported bot API; personal user-account tokens are not supported.", color = Muted, fontSize = 14.sp)
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Bot token") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    Button(
                        onClick = {
                            error = ""
                            if (token.isBlank()) {
                                error = "Enter your bot token."
                            } else {
                                status = "Connecting…"
                                val newClient = BotDiscordClient(token.trim(),
                                    onStatus = { MainHandler.post { status = it } },
                                    onGuild = { guild -> MainHandler.post {
                                        if (guilds.none { it.id == guild.id }) guilds.add(guild)
                                        guilds.sortBy { it.name.lowercase() }
                                    } },
                                    onMessage = { message -> MainHandler.post {
                                        if (message.channelId == selectedChannel?.id && messages.none { it.id == message.id }) messages.add(message)
                                    } },
                                    onError = { msg -> MainHandler.post { error = msg } }
                                )
                                client = newClient
                                newClient.connect()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Connect") }
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 13.sp)
                    Text("Setup: create a bot in the Developer Portal, enable the Message Content Intent, invite it to a server with View Channels, Read Message History and Send Messages, then paste its bot token here.", color = Muted, fontSize = 12.sp)
                    Text("Security: the token stays in memory for this app session and is cleared when you disconnect. Never share it or paste a personal account token.", color = Color(0xFFE0B85C), fontSize = 12.sp)
                }
            } else {
                if (guilds.isEmpty()) {
                    Text("Waiting for servers… Make sure the bot has been invited to a server.", color = Muted, modifier = Modifier.padding(18.dp))
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().height(76.dp).background(Panel)) {
                        items(guilds, key = { it.id }) { guild ->
                            Text(
                                guild.name,
                                color = if (selectedGuild?.id == guild.id) Color.White else Muted,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedGuild = guild
                                    selectedChannel = null
                                    channels.clear()
                                    messages.clear()
                                    client?.loadChannels(guild.id) { result ->
                                        MainHandler.post {
                                            channels.clear()
                                            channels.addAll(result)
                                        }
                                    }
                                }.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (selectedGuild != null) {
                    Text(" #  Channels · ${selectedGuild!!.name}", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 4.dp))
                    LazyColumn(modifier = Modifier.fillMaxWidth().height(112.dp).background(Panel)) {
                        items(channels, key = { it.id }) { channel ->
                            Text(
                                "# ${channel.name}",
                                color = if (selectedChannel?.id == channel.id) Color.White else Muted,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    selectedChannel = channel
                                    messages.clear()
                                    client?.loadMessages(channel.id) { result ->
                                        MainHandler.post {
                                            messages.clear()
                                            messages.addAll(result)
                                        }
                                    }
                                }.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (selectedChannel == null) {
                    Text("Choose a server and text channel. Only servers and channels the bot can access appear here.", color = Muted, modifier = Modifier.padding(18.dp))
                } else {
                    Text("# ${selectedChannel!!.name}", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(14.dp))
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().background(Background).padding(horizontal = 12.dp)) {
                        items(messages, key = { it.id }) { message ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                                Text(message.author, color = Color(0xFFB9C1FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(message.content.ifBlank { "[No message content — enable Message Content Intent for this bot]" }, color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Message #${selectedChannel!!.name}") },
                            maxLines = 4
                        )
                        Button(
                            onClick = {
                                val text = draft.trim()
                                val channelId = selectedChannel?.id
                                if (text.isNotEmpty() && channelId != null) {
                                    client?.sendMessage(channelId, text) { result ->
                                        MainHandler.post {
                                            if (result != null) {
                                                if (messages.none { it.id == result.id }) messages.add(result)
                                                draft = ""
                                            } else error = "Message could not be sent. Check bot permissions."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.padding(start = 8.dp)
                        ) { Text("Send") }
                    }
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF7777), fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
}

private class BotDiscordClient(
    private val token: String,
    private val onStatus: (String) -> Unit,
    private val onGuild: (Guild) -> Unit,
    private val onMessage: (ChatMessage) -> Unit,
    private val onError: (String) -> Unit
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    private val io = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)
    private var socket: WebSocket? = null
    private var heartbeat: ScheduledExecutorService? = null
    private var heartbeatTask: ScheduledFuture<*>? = null
    @Volatile private var sequence: Int? = null
    @Volatile private var closed = false

    fun connect() {
        val request = Request.Builder()
            .url("wss://gateway.discord.gg/?v=10&encoding=json")
            .build()
        socket = http.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                MainHandler.post { onStatus("Gateway connected · identifying") }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val packet = JSONObject(text)
                    if (!packet.isNull("s")) sequence = packet.optInt("s")
                    when (packet.optInt("op")) {
                        10 -> {
                            val interval = packet.getJSONObject("d").optLong("heartbeat_interval", 41250L)
                            webSocket.send(JSONObject().put("op", 2).put("d", JSONObject()
                                .put("token", token)
                                .put("intents", 1 or 512 or 32768)
                                .put("properties", JSONObject()
                                    .put("$os", "android")
                                    .put("$browser", "rustcord")
                                    .put("$device", "rustcord-android"))).toString())
                            startHeartbeat(interval)
                        }
                        11 -> { /* heartbeat acknowledged */ }
                        0 -> handleDispatch(packet.optString("t"), packet.optJSONObject("d"))
                    }
                } catch (e: Exception) {
                    MainHandler.post { onError("Gateway data error: ${e.message ?: "invalid payload"}") }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                stopHeartbeat()
                if (!closed) MainHandler.post { onStatus("Gateway closed ($code)") }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                stopHeartbeat()
                if (!closed) MainHandler.post {
                    onStatus("Connection failed")
                    onError(t.message ?: "Could not connect to Discord Gateway")
                }
            }
        })
    }

    private fun startHeartbeat(interval: Long) {
        stopHeartbeat()
        heartbeat = Executors.newSingleThreadScheduledExecutor()
        heartbeatTask = heartbeat?.scheduleAtFixedRate({
            val data = JSONObject().put("op", 1).put("d", sequence)
            socket?.send(data.toString())
        }, interval, interval, TimeUnit.MILLISECONDS)
    }

    private fun stopHeartbeat() {
        heartbeatTask?.cancel(true)
        heartbeatTask = null
        heartbeat?.shutdownNow()
        heartbeat = null
    }

    private fun handleDispatch(event: String, data: JSONObject?) {
        if (data == null) return
        when (event) {
            "READY" -> MainHandler.post { onStatus("Connected") }
            "GUILD_CREATE" -> {
                val id = data.optString("id")
                val name = data.optString("name", "Unnamed server")
                if (id.isNotBlank()) onGuild(Guild(id, name))
            }
            "MESSAGE_CREATE" -> {
                val author = data.optJSONObject("author")
                val member = data.optJSONObject("member")
                val display = member?.optString("nick")?.takeIf { !it.isNullOrBlank() }
                    ?: author?.optString("global_name")?.takeIf { !it.isNullOrBlank() }
                    ?: author?.optString("username") ?: "Unknown"
                onMessage(ChatMessage(
                    data.optString("id"),
                    data.optString("channel_id"),
                    display,
                    data.optString("content"),
                    data.optString("timestamp")
                ))
            }
        }
    }

    fun loadChannels(guildId: String, done: (List<Channel>) -> Unit) {
        io.launch {
            try {
                val json = apiGet("/guilds/$guildId/channels")
                val result = buildList {
                    for (i in 0 until json.length()) {
                        val item = json.getJSONObject(i)
                        val type = item.optInt("type")
                        if (type == 0 || type == 5) add(Channel(item.optString("id"), guildId, item.optString("name"), type))
                    }
                }.sortedBy { it.name.lowercase() }
                MainHandler.post { done(result) }
            } catch (e: Exception) {
                MainHandler.post { onError("Could not load channels: ${e.message}") }
            }
        }
    }

    fun loadMessages(channelId: String, done: (List<ChatMessage>) -> Unit) {
        io.launch {
            try {
                val json = apiGet("/channels/$channelId/messages?limit=50")
                val result = buildList {
                    for (i in 0 until json.length()) {
                        val item = json.getJSONObject(i)
                        val author = item.optJSONObject("author")
                        add(ChatMessage(
                            item.optString("id"),
                            channelId,
                            author?.optString("global_name")?.takeIf { !it.isNullOrBlank() }
                                ?: author?.optString("username") ?: "Unknown",
                            item.optString("content"),
                            item.optString("timestamp")
                        ))
                    }
                }.reversed()
                MainHandler.post { done(result) }
            } catch (e: Exception) {
                MainHandler.post { onError("Could not load messages: ${e.message}") }
            }
        }
    }

    fun sendMessage(channelId: String, content: String, done: (ChatMessage?) -> Unit) {
        io.launch {
            try {
                val body = JSONObject().put("content", content).toString()
                val request = Request.Builder()
                    .url("https://discord.com/api/v10/channels/$channelId/messages")
                    .header("Authorization", "Bot $token")
                    .header("Content-Type", "application/json")
                    .post(okhttp3.RequestBody.create("application/json".toMediaTypeCompat(), body))
                    .build()
                http.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}: $raw")
                    val item = JSONObject(raw)
                    val author = item.optJSONObject("author")
                    val msg = ChatMessage(item.optString("id"), channelId,
                        author?.optString("username") ?: "Bot", item.optString("content"), item.optString("timestamp"))
                    MainHandler.post { done(msg) }
                }
            } catch (e: Exception) {
                MainHandler.post { onError("Send failed: ${e.message}"); done(null) }
            }
        }
    }

    private fun apiGet(path: String): JSONArray {
        val request = Request.Builder()
            .url("https://discord.com/api/v10$path")
            .header("Authorization", "Bot $token")
            .header("Accept", "application/json")
            .get()
            .build()
        http.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}: $raw")
            return JSONArray(raw)
        }
    }

    fun close() {
        closed = true
        stopHeartbeat()
        socket?.close(1000, "User disconnected")
        io.coroutineContext[kotlinx.coroutines.Job]?.cancel()
        onStatus("Disconnected")
    }
}

private fun String.toMediaTypeCompat(): okhttp3.MediaType = okhttp3.MediaType.get(this)
