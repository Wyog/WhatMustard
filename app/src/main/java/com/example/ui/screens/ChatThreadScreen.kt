package com.example.ui.screens

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BackgroundCatalog
import com.example.data.catalog.BridgeNetworkCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.ui.components.BackgroundPickerDialog
import com.example.ui.components.CheckmarkStatusIcon
import com.example.ui.components.NetworkBridgeChip
import com.example.ui.components.ProceduralBackgroundBox
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

private enum class ComposerFontStyle(val label: String, val tag: String, val family: FontFamily, val italic: Boolean) {
    NORMAL("Normal", "", FontFamily.Default, false),
    GOTHIC("Gothic", "[gothic]", FontFamily.Serif, false),
    SCRIPT("Script", "[script]", FontFamily.Cursive, true),
    MONO("Mono", "[mono]", FontFamily.Monospace, false)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatThreadScreen(
    account: UserAccount,
    conversation: Conversation,
    messagesState: UiState<List<ChatMessage>>,
    onBack: () -> Unit,
    onSendMessage: (text: String, type: String, filterId: Int?, gameData: String?) -> Unit,
    onMarkRead: (List<String>) -> Unit,
    onChangeBackground: (Int) -> Unit,
    onSendGift: (amountDollars: Int, wrapStyle: String, note: String) -> Unit,
    onOpenArcade: () -> Unit,
    onOpenWatchTogether: () -> Unit,
    onTriggerShhEgg: () -> Unit
) {
    BackHandler(onBack = onBack)

    var messageText by remember { mutableStateOf("") }
    var fontStyle by remember { mutableStateOf(ComposerFontStyle.NORMAL) }
    var showBgPicker by remember { mutableStateOf(false) }
    var showGiftDialog by remember { mutableStateOf(false) }
    var showShopPicker by remember { mutableStateOf(false) }
    var showEmojiOrGifSheet by remember { mutableStateOf<String?>(null) }
    var activeFilterId by remember { mutableStateOf<Int?>(null) }
    val context = LocalContext.current

    // Zero-permission Photo Picker (Photos & Videos) inspired by Sketch #12
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "media"
            val label = if (mime.startsWith("video")) "Video Clip" else "Photo"
            onSendMessage("Shared a $label from Gallery", "attachment", activeFilterId, "media:$mime")
        }
    }

    // Zero-permission File Picker (.txt, .zip, .pdf, any file) inspired by Sketch #12
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var fileName = "attachment"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) fileName = c.getString(idx) ?: "attachment"
                }
            }
            onSendMessage("Attached file: $fileName", "attachment", activeFilterId, "file:$fileName")
        }
    }

    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val bgPreset = remember(conversation.backgroundId) { BackgroundCatalog.get(conversation.backgroundId.toInt()) }

    LaunchedEffect(messages.size) {
        val unread = messages.filter { it.senderId != account.userId && it.checkmark != "read" }.map { it.id }
        if (unread.isNotEmpty()) {
            onMarkRead(unread)
        }
    }

    ProceduralBackgroundBox(
        backgroundId = conversation.backgroundId.toInt(),
        filterId = activeFilterId,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            // Top bar inspired by Sketch #13 (User | VIDEO CALL | CALL + Palette + Bridge)
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = conversation.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            NetworkBridgeChip(conversation.network)
                        }
                        Text(
                            text = "BG #${conversation.backgroundId + 1} (${bgPreset.category}) • Nobody watches",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            onSendMessage("Started a Video Call / Watch Room!", "youtube_clip", activeFilterId, "call:video")
                            onOpenWatchTogether()
                        }
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = SignalMint)
                    }
                    IconButton(
                        onClick = {
                            onSendMessage("Started a Voice Call ping!", "voice_note", activeFilterId, "call:voice")
                        }
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = MustardGold)
                    }
                    IconButton(onClick = { showBgPicker = true }, modifier = Modifier.testTag("chat_bg_button")) {
                        Icon(Icons.Default.Palette, contentDescription = "Pick from 450 Backgrounds")
                    }
                    val bridgeNet = BridgeNetworkCatalog.get(conversation.network)
                    if (bridgeNet.packageName.isNotBlank()) {
                        IconButton(onClick = {
                            val launch = context.packageManager.getLaunchIntentForPackage(bridgeNet.packageName)
                            if (launch != null) {
                                context.startActivity(launch)
                            } else {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Join me on Whatmustard @${account.username} (${bridgeNet.name} bridge)")
                                }
                                context.startActivity(Intent.createChooser(share, "Bridge to ${bridgeNet.name}"))
                            }
                        }) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Open ${bridgeNet.name} Bridge")
                        }
                    }
                }
            }

            // Messages list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Try Shop Together, Gothic/Script fonts, GIF stickers, Gallery/Files, or tap SHH for a surprise!",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    val isMe = msg.senderId == account.userId
                    val (parsedFamily, parsedItalic, cleanBody) = remember(msg.text) {
                        when {
                            msg.text.startsWith("[gothic] ") -> Triple(FontFamily.Serif, false, msg.text.removePrefix("[gothic] "))
                            msg.text.startsWith("[script] ") -> Triple(FontFamily.Cursive, true, msg.text.removePrefix("[script] "))
                            msg.text.startsWith("[mono] ") -> Triple(FontFamily.Monospace, false, msg.text.removePrefix("[mono] "))
                            else -> Triple(FontFamily.Default, false, msg.text)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = when (msg.messageType) {
                                "money_gift" -> Color(0xFFFFE082)
                                "game_invite" -> Color(0xFFDCFCE7)
                                "shop_item" -> Color(0xFFFFF3CD)
                                "attachment" -> Color(0xFFE0F2FE)
                                "voice_note" -> Color(0xFFEDE9FE)
                                else -> if (isMe) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            },
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMe) 18.dp else 4.dp,
                                bottomEnd = if (isMe) 4.dp else 18.dp
                            ),
                            tonalElevation = 2.dp,
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                if (!isMe) {
                                    Text(
                                        text = "@${msg.senderUsername}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (msg.messageType == "shop_item") {
                                    Text(
                                        text = "SHOP TOGETHER",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TangyCoral
                                    )
                                } else if (msg.messageType == "voice_note") {
                                    Text(
                                        text = "VOICE MEMO • 0:04",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF6D28D9)
                                    )
                                } else if (msg.messageType == "attachment") {
                                    Text(
                                        text = "ATTACHMENT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0369A1)
                                    )
                                }
                                Text(
                                    text = cleanBody,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = parsedFamily,
                                        fontStyle = if (parsedItalic) FontStyle.Italic else FontStyle.Normal
                                    ),
                                    color = if (isMe || msg.messageType in listOf("money_gift", "game_invite", "shop_item", "attachment", "voice_note")) {
                                        Color(0xFF1D1912)
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (msg.messageType == "game_invite") {
                                        TextButton(
                                            onClick = onOpenArcade,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text("Play Mini-Game")
                                        }
                                    }
                                    CheckmarkStatusIcon(msg.checkmark)
                                }
                            }
                        }
                    }
                }
            }

            // Rich "TEXT BOX" Composer inspired by Sketch #12
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    // Font style & feature chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ComposerFontStyle.entries) { style ->
                            FilterChip(
                                selected = fontStyle == style,
                                onClick = { fontStyle = style },
                                label = {
                                    Text(
                                        text = style.label,
                                        fontFamily = style.family,
                                        fontStyle = if (style.italic) FontStyle.Italic else FontStyle.Normal
                                    )
                                }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    onSendMessage(
                                        "8-Ball Pool iMessage Mini-Game Challenge! Tap to play.",
                                        "game_invite",
                                        activeFilterId,
                                        "8ball:challenge"
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Mini-Game") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = { showGiftDialog = true },
                                leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Gift $") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = { activeFilterId = ((activeFilterId ?: -1) + 27) % 300 },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(if (activeFilterId == null) "Filter FX" else "FX #${activeFilterId!! + 1}") }
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Message via ${BridgeNetworkCatalog.get(conversation.network).name}...") },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = fontStyle.family,
                                fontStyle = if (fontStyle.italic) FontStyle.Italic else FontStyle.Normal
                            ),
                            maxLines = 3,
                            modifier = Modifier.weight(1f).testTag("chat_message_input")
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val txt = messageText.trim()
                                if (txt.isNotEmpty()) {
                                    val prefix = if (fontStyle.tag.isNotEmpty()) "${fontStyle.tag} " else ""
                                    onSendMessage("$prefix$txt", "text", activeFilterId, null)
                                    messageText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("send_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Sketch #12 Bottom Icon Bar: GIF | Shopping | Custom Emoji | Voice | Gallery | Files | YouTube | SHH
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            IconButton(onClick = { showEmojiOrGifSheet = "GIF" }) {
                                Icon(Icons.Default.GifBox, contentDescription = "GIF Stickers", tint = Color(0xFF16A34A))
                            }
                        }
                        item {
                            IconButton(onClick = { showShopPicker = true }, modifier = Modifier.testTag("in_chat_shop_button")) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Shop Together", tint = Color(0xFF2563EB))
                            }
                        }
                        item {
                            IconButton(onClick = { showEmojiOrGifSheet = "EMOJI" }) {
                                Icon(Icons.Default.EmojiEmotions, contentDescription = "Custom Emoji", tint = MustardGold)
                            }
                        }
                        item {
                            IconButton(onClick = {
                                onSendMessage("🎤 Voice Note from @${account.username} (0:04)", "voice_note", activeFilterId, "voice:4s")
                            }) {
                                Icon(Icons.Default.GraphicEq, contentDescription = "Record Voice Memo", tint = Color(0xFF7C3AED))
                            }
                        }
                        item {
                            IconButton(onClick = {
                                mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            }) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery Photos & Videos", tint = Color(0xFFDB2777))
                            }
                        }
                        item {
                            IconButton(onClick = {
                                filePicker.launch(arrayOf("*/*"))
                            }) {
                                Icon(Icons.Default.AttachFile, contentDescription = "Send Files (.txt, .zip, etc.)", tint = Color(0xFF0284C7))
                            }
                        }
                        item {
                            IconButton(onClick = onOpenWatchTogether) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "Watch YouTube Together", tint = Color(0xFFEF4444))
                            }
                        }
                        item {
                            Surface(
                                color = Color(0xFF06B6D4).copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clickable {
                                        onSendMessage("🤫 SHH! Never gonna give you up, never gonna let you down!", "easter_egg", activeFilterId, "shh:rickroll")
                                        onTriggerShhEgg()
                                    }
                                    .testTag("shh_rickroll_button")
                            ) {
                                Text(
                                    text = "SHH",
                                    color = Color(0xFF0E7490),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBgPicker) {
        BackgroundPickerDialog(
            selectedId = conversation.backgroundId.toInt(),
            onSelect = onChangeBackground,
            onDismiss = { showBgPicker = false }
        )
    }

    if (showGiftDialog) {
        MoneyGiftDialog(
            recipientName = conversation.title,
            walletBalanceCents = account.walletBalanceCents,
            onSend = { dollars, wrap, note ->
                onSendGift(dollars, wrap, note)
                showGiftDialog = false
            },
            onDismiss = { showGiftDialog = false }
        )
    }

    if (showShopPicker) {
        InChatShopPickerDialog(
            onPickItem = { item ->
                onSendMessage(
                    "I'm getting ${item.name} — ${item.displayPrice} (${item.yuanPrice})!",
                    "shop_item",
                    activeFilterId,
                    "shop:${item.id}"
                )
            },
            onDismiss = { showShopPicker = false }
        )
    }

    showEmojiOrGifSheet?.let { kind ->
        val stickers = if (kind == "GIF") {
            listOf("💀 When is DuckGoose release?", "🔥 700 Million Subs!!", "🐐 GOAT mode activated", "🟡 Wm Mustard Splash!", "🎮 8-Ball? Let's go!")
        } else {
            listOf("🟠 Musty Wave!", "🩵 Janie Zero-Read!", "🟣 Bob Guard!", "🟡 Wm Logo!", "🌶️ Takis Heat!")
        }
        AlertDialog(
            onDismissRequest = { showEmojiOrGifSheet = null },
            title = { Text(if (kind == "GIF") "GIF & Reaction Drops" else "Custom Musty & Wm Emoji") },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stickers.forEach { s ->
                        AssistChip(
                            onClick = {
                                onSendMessage(s, "text", activeFilterId, null)
                                showEmojiOrGifSheet = null
                            },
                            label = { Text(s) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmojiOrGifSheet = null }) { Text("Close") }
            }
        )
    }
}
