package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.model.UiState
import com.example.data.model.WatchRoom
import com.example.ui.theme.SignalMint

private data class QuickYoutubePick(val title: String, val videoId: String)

private val quickYoutubePicks = listOf(
    QuickYoutubePick("Lofi Hip Hop Radio", "jfKfPfyJRdk"),
    QuickYoutubePick("Blender Open Movie: Sintel", "eRsGyueVLvQ"),
    QuickYoutubePick("Space Ambient 4K", "xRPjKQtRXR8")
)

@Composable
fun WatchTogetherScreen(
    roomsState: UiState<List<WatchRoom>>,
    onCreateRoom: (title: String, youtubeUrlOrId: String) -> Unit,
    onSyncPlayback: (roomId: String, playing: Boolean, positionSeconds: Long, newVideoId: String?) -> Unit
) {
    var activeRoomId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val rooms = (roomsState as? UiState.Success)?.data ?: emptyList()
    val activeRoom = rooms.firstOrNull { it.id == activeRoomId }

    if (activeRoom != null) {
        WatchPartyPlayerView(
            room = activeRoom,
            onBack = { activeRoomId = null },
            onSyncPlayback = { playing, pos, newVid ->
                onSyncPlayback(activeRoom.id, playing, pos, newVid)
            }
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_watch_party_banner),
                contentDescription = "Watch YouTube together inside Whatmustard",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Watch YouTube Together", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Stream right inside Whatmustard without ever opening the YouTube app. Sync play/pause & reactions live.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("create_watch_room_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start In-App Watch Party")
                }
            }
        }

        item { Text("Live Party Rooms (${rooms.size})", style = MaterialTheme.typography.titleMedium) }

        if (rooms.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Launch a quick room:", style = MaterialTheme.typography.titleMedium)
                        quickYoutubePicks.forEach { pick ->
                            OutlinedButton(
                                onClick = { onCreateRoom(pick.title, pick.videoId) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Watch: ${pick.title}")
                            }
                        }
                    }
                }
            }
        } else {
            items(rooms, key = { it.id }) { room ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeRoomId = room.id }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1D1912)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFFF4B400))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Host @${room.hostUsername} • ${if (room.playing) "Playing" else "Paused"} at ${room.positionSeconds}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalMint
                            )
                        }
                        Button(onClick = { activeRoomId = room.id }) {
                            Text("Watch")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var roomTitle by remember { mutableStateOf("") }
        var videoUrl by remember { mutableStateOf("jfKfPfyJRdk") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Start Watch Party (In-App)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = roomTitle,
                        onValueChange = { roomTitle = it.take(80) },
                        label = { Text("Party Room Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it },
                        label = { Text("YouTube URL or Video ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    quickYoutubePicks.forEach { pick ->
                        TextButton(onClick = {
                            if (roomTitle.isBlank()) roomTitle = pick.title
                            videoUrl = pick.videoId
                        }) {
                            Text("Use ${pick.title}")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateRoom(roomTitle.ifBlank { "Mustard Watch Party" }, videoUrl)
                    showCreateDialog = false
                }) {
                    Text("Launch Player")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WatchPartyPlayerView(
    room: WatchRoom,
    onBack: () -> Unit,
    onSyncPlayback: (playing: Boolean, positionSeconds: Long, newVideoId: String?) -> Unit
) {
    BackHandler(onBack = onBack)

    var swapUrl by remember { mutableStateOf("") }
    val reactions = remember { mutableStateListOf("Room synced inside Whatmustard!") }

    val embedUrl = remember(room.youtubeVideoId, room.playing, room.positionSeconds) {
        val autoplay = if (room.playing) 1 else 0
        "https://www.youtube-nocookie.com/embed/${room.youtubeVideoId}?autoplay=$autoplay&playsinline=1&start=${room.positionSeconds}&rel=0"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Rooms")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(room.title, style = MaterialTheme.typography.titleMedium)
                Text("Playing inside Whatmustard • Host @${room.hostUsername}", style = MaterialTheme.typography.labelSmall, color = SignalMint)
            }
        }

        // Inline YouTube Player inside WebView (no external YouTube app needed)
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    loadUrl(embedUrl)
                }
            },
            update = { webView ->
                if (webView.tag != embedUrl) {
                    webView.tag = embedUrl
                    webView.loadUrl(embedUrl)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onSyncPlayback(!room.playing, room.positionSeconds, null) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (room.playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (room.playing) "Sync Pause" else "Sync Play")
                }
                OutlinedButton(
                    onClick = { onSyncPlayback(true, room.positionSeconds + 15L, null) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FastForward, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("+15s Sync")
                }
                IconButton(onClick = { onSyncPlayback(room.playing, room.positionSeconds, null) }) {
                    Icon(Icons.Default.Sync, contentDescription = "Resync Room")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = swapUrl,
                    onValueChange = { swapUrl = it },
                    placeholder = { Text("Paste new YouTube link / ID...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (swapUrl.isNotBlank()) {
                        onSyncPlayback(true, 0L, swapUrl)
                        swapUrl = ""
                    }
                }) {
                    Text("Queue")
                }
            }

            Text("Live Watch Party Reactions", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Fire!", "LOL", "Popcorn", "Mustard!", "Encore!").forEach { react ->
                    AssistChip(
                        onClick = { reactions.add(0, "You reacted: $react") },
                        label = { Text(react) }
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                items(reactions) { line ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(line, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
