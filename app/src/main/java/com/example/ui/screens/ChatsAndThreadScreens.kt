package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.BackgroundCatalog
import com.example.data.catalog.BridgeNetworkCatalog
import com.example.data.catalog.FilterCatalog
import com.example.data.model.AvatarConfig
import com.example.data.model.Conversation
import com.example.data.model.Story
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.ui.components.AvatarCanvas
import com.example.ui.components.BackgroundPickerDialog
import com.example.ui.components.CheckmarkStatusIcon
import com.example.ui.components.FilterPickerStrip
import com.example.ui.components.NetworkBridgeChip
import com.example.ui.components.ProceduralBackgroundBox
import com.example.ui.components.RoleCheckmarkBadge
import com.example.ui.components.WhatmustardWmLogo
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

@Composable
fun ChatsHomeTab(
    account: UserAccount,
    conversationsState: UiState<List<Conversation>>,
    storiesState: UiState<List<Story>>,
    onOpenConversation: (Conversation) -> Unit,
    onCreateConversation: (title: String, convType: String, network: String, schoolTag: String?, discoverable: Boolean) -> Unit,
    onPostStory: (caption: String, filterId: Int, backgroundId: Int, sticker: String) -> Unit,
    onViewStory: (String) -> Unit,
    onLogoSecretTap: () -> Unit,
    onJumpToTab: (Int) -> Unit,
    onLockVault: () -> Unit,
    onOpenPrivacyAudit: () -> Unit,
    onShareCityCheckIn: (String) -> Unit
) {
    var selectedNetworkFilter by remember { mutableStateOf("all") }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showStoryCreator by remember { mutableStateOf(false) }
    var showCrewDialog by remember { mutableStateOf(false) }
    var showMapDialog by remember { mutableStateOf(false) }
    var activeStory by remember { mutableStateOf<Story?>(null) }
    var logoTapCount by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    val conversations = (conversationsState as? UiState.Success)?.data ?: emptyList()
    val stories = (storiesState as? UiState.Success)?.data ?: emptyList()
    val filteredConvs = remember(conversations, selectedNetworkFilter) {
        when (selectedNetworkFilter) {
            "all" -> conversations
            "bridges" -> conversations.filter { it.network != "whatmustard" }
            "groups" -> conversations.filter { it.convType in listOf("group", "school", "family") }
            else -> conversations.filter { it.network == selectedNetworkFilter }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Brand Header inspired by Sketch #11 (Wm Logo + WHATMUSTARD + NEW! LIVE + Eggs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            logoTapCount++
                            if (logoTapCount >= 7) {
                                logoTapCount = 0
                                onLogoSecretTap()
                            }
                        }
                        .padding(4.dp)
                ) {
                    WhatmustardWmLogo(size = 42.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("WHATMUSTARD", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                            Surface(
                                color = Color(0xFF7C3AED).copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "LIVE",
                                    color = Color(0xFF7C3AED),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "@${account.username} • v1.4",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${account.discoveredEggs.size}/50 Eggs",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Stories Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { showStoryCreator = true }
                            .testTag("add_story_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Post Story")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Add Story", style = MaterialTheme.typography.labelSmall)
                    }
                }
                items(stories, key = { it.id }) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(66.dp)
                            .clickable {
                                activeStory = story
                                onViewStory(story.id)
                            }
                    ) {
                        AvatarCanvas(
                            config = story.avatarConfig,
                            size = 58.dp,
                            ringColor = TangyCoral
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "@${story.authorUsername}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Quick-Access Shortcut Strip inspired by Sketch #11 (Watch Videos, School Groups, Janie & Bob, Family, Shop, Map, Share Link)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { onJumpToTab(2) },
                        leadingIcon = { Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp)) },
                        label = { Text("Watch Videos") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { onJumpToTab(1) },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp)) },
                        label = { Text("School Groups") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { showCrewDialog = true },
                        leadingIcon = { Icon(Icons.Default.SmartToy, contentDescription = null, tint = SignalMint, modifier = Modifier.size(16.dp)) },
                        label = { Text("Janie & Bob") },
                        modifier = Modifier.testTag("janie_bob_chip")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onJumpToTab(3) },
                        leadingIcon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MustardGold, modifier = Modifier.size(16.dp)) },
                        label = { Text("Shop Hub") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { onJumpToTab(1) },
                        leadingIcon = { Icon(Icons.Default.Diversity3, contentDescription = null, tint = TangyCoral, modifier = Modifier.size(16.dp)) },
                        label = { Text("Family") }
                    )
                }
                item {
                    AssistChip(
                        onClick = { showMapDialog = true },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(16.dp)) },
                        label = { Text("Map") },
                        modifier = Modifier.testTag("friends_map_chip")
                    )
                }
                item {
                    AssistChip(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Add me on Whatmustard! mustard.ws/join/${account.username}")
                            }
                            context.startActivity(Intent.createChooser(share, "Share Invite Link"))
                        },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("mustard.ws/join") }
                    )
                }
            }

            // Unified Network Filter Chips (Signal, Messenger, WhatsApp, Telegram, QQ, WeChat, Discord, iMessage, Snapchat)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedNetworkFilter == "all",
                        onClick = { selectedNetworkFilter = "all" },
                        label = { Text("All (${conversations.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedNetworkFilter == "bridges",
                        onClick = { selectedNetworkFilter = "bridges" },
                        label = { Text("Bridges (9)") }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedNetworkFilter == "groups",
                        onClick = { selectedNetworkFilter = "groups" },
                        label = { Text("Groups & School") }
                    )
                }
                items(BridgeNetworkCatalog.externalBridges, key = { it.id }) { net ->
                    FilterChip(
                        selected = selectedNetworkFilter == net.id,
                        onClick = { selectedNetworkFilter = net.id },
                        label = { Text(net.name) }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            if (conversationsState is UiState.Error) {
                Text(
                    text = conversationsState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (filteredConvs.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Your Unified Inbox is Ready", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Start a private Whatmustard chat, bridge WhatsApp / Telegram / Signal / Messenger / QQ / WeChat / Discord / iMessage / Snapchat, or open a School or Family group.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { showNewChatDialog = true }) {
                                        Text("Start Chat / Bridge")
                                    }
                                    OutlinedButton(onClick = { showStoryCreator = true }) {
                                        Text("Post Story")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredConvs, key = { it.id }) { conv ->
                        ConversationRowCard(
                            conversation = conv,
                            onClick = { onOpenConversation(conv) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showNewChatDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("new_chat_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Chat or Bridge")
        }
    }

    if (showNewChatDialog) {
        NewConversationDialog(
            onCreate = { title, type, net, schoolTag, discoverable ->
                onCreateConversation(title, type, net, schoolTag, discoverable)
                showNewChatDialog = false
            },
            onDismiss = { showNewChatDialog = false }
        )
    }

    if (showStoryCreator) {
        StoryCreatorDialog(
            avatar = account.avatarConfig,
            onPost = { cap, fid, bid, sticker ->
                onPostStory(cap, fid, bid, sticker)
                showStoryCreator = false
            },
            onDismiss = { showStoryCreator = false }
        )
    }

    if (showCrewDialog) {
        JanieAndBobCrewDialog(
            account = account,
            onLockVault = onLockVault,
            onOpenPrivacyAudit = onOpenPrivacyAudit,
            onDismiss = { showCrewDialog = false }
        )
    }

    if (showMapDialog) {
        HangoutMapDialog(
            username = account.username,
            onShareCityCheckIn = onShareCityCheckIn,
            onDismiss = { showMapDialog = false }
        )
    }

    activeStory?.let { story ->
        StoryViewerDialog(
            story = story,
            onDismiss = { activeStory = null }
        )
    }
}

@Composable
private fun ConversationRowCard(
    conversation: Conversation,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("conversation_card_${conversation.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProceduralBackgroundBox(
                backgroundId = conversation.backgroundId.toInt(),
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
            ) {
                Text(
                    text = conversation.title.take(2).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (BackgroundCatalog.get(conversation.backgroundId.toInt()).darkSurface) Color.White else Color.Black,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    when (conversation.convType) {
                        "school" -> RoleCheckmarkBadge("School", SignalMint)
                        "family" -> RoleCheckmarkBadge("Family", TangyCoral)
                        "group" -> RoleCheckmarkBadge("Squad", Color(0xFF2563EB))
                    }
                    NetworkBridgeChip(conversation.network)
                }
                if (!conversation.schoolTag.isNullOrBlank()) {
                    Text(
                        text = conversation.schoolTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalMint
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CheckmarkStatusIcon(conversation.lastMessageCheckmark)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = conversation.lastMessageText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewConversationDialog(
    onCreate: (title: String, convType: String, network: String, schoolTag: String?, discoverable: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var convType by remember { mutableStateOf("direct") }
    var network by remember { mutableStateOf("whatmustard") }
    var schoolTag by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Chat, Group or Bridge") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Chat or Group Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_chat_title_input")
                )
                Text("Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("direct" to "DM", "group" to "Group", "school" to "School Group", "family" to "Family", "bridge" to "App Bridge").forEach { (id, label) ->
                        FilterChip(
                            selected = convType == id,
                            onClick = { convType = id },
                            label = { Text(label) }
                        )
                    }
                }
                if (convType == "school") {
                    OutlinedTextField(
                        value = schoolTag,
                        onValueChange = { schoolTag = it.take(40) },
                        label = { Text("School / Class Tag (e.g. CS 101)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("Network Bridge", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BridgeNetworkCatalog.all.forEach { net ->
                        FilterChip(
                            selected = network == net.id,
                            onClick = { network = net.id },
                            label = { Text(net.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalTitle = title.trim().ifBlank { "${BridgeNetworkCatalog.get(network).name} Chat" }
                    onCreate(finalTitle, convType, network, schoolTag.takeIf { it.isNotBlank() }, convType == "school")
                },
                modifier = Modifier.testTag("confirm_new_chat_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoneyGiftDialog(
    recipientName: String,
    walletBalanceCents: Long,
    onSend: (dollars: Int, wrapStyle: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDollars by remember { mutableIntStateOf(5) }
    var customDollars by remember { mutableStateOf("") }
    var wrapStyle by remember { mutableStateOf("mustard_drop") }
    var note by remember { mutableStateOf("") }

    val effectiveDollars = customDollars.toIntOrNull()?.coerceIn(1, 1000) ?: selectedDollars

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Money Gift (No Bank App)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "To: $recipientName • Credits: $${walletBalanceCents / 100}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 5, 10, 25).forEach { amt ->
                        FilterChip(
                            selected = customDollars.isBlank() && selectedDollars == amt,
                            onClick = {
                                customDollars = ""
                                selectedDollars = amt
                            },
                            label = { Text("$$amt") }
                        )
                    }
                }
                OutlinedTextField(
                    value = customDollars,
                    onValueChange = { customDollars = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Custom $ amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Gift Wrap", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "mustard_drop" to "Mustard Drop",
                        "red_envelope" to "Red Envelope",
                        "birthday_gold" to "Birthday Gold",
                        "coffee_treat" to "Coffee Treat"
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = wrapStyle == id,
                            onClick = { wrapStyle = id },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Gift note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(effectiveDollars, wrapStyle, note) },
                enabled = walletBalanceCents >= effectiveDollars * 100L
            ) {
                Text("Send $$effectiveDollars")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun StoryCreatorDialog(
    avatar: AvatarConfig,
    onPost: (caption: String, filterId: Int, backgroundId: Int, sticker: String) -> Unit,
    onDismiss: () -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var sticker by remember { mutableStateOf("NO PHONE NEEDED") }
    var filterId by remember { mutableIntStateOf(0) }
    var backgroundId by remember { mutableIntStateOf(0) }
    var showBgPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create 24h Story") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProceduralBackgroundBox(
                    backgroundId = backgroundId,
                    filterId = filterId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AvatarCanvas(config = avatar, size = 72.dp, ringColor = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Surface(color = Color.Black.copy(0.6f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = sticker.ifBlank { "WHATMUSTARD" },
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                OutlinedButton(onClick = { showBgPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Pick Background (#${backgroundId + 1} of 450)")
                }

                FilterPickerStrip(
                    selectedFilterId = filterId,
                    onSelect = { filterId = it }
                )

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it.take(160) },
                    label = { Text("Story caption") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sticker,
                    onValueChange = { sticker = it.take(40) },
                    label = { Text("Sticker badge") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onPost(caption, filterId, backgroundId, sticker) }) {
                Text("Post Story")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showBgPicker) {
        BackgroundPickerDialog(
            selectedId = backgroundId,
            onSelect = { backgroundId = it },
            onDismiss = { showBgPicker = false }
        )
    }
}

@Composable
fun StoryViewerDialog(
    story: Story,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            ProceduralBackgroundBox(
                backgroundId = story.backgroundId.toInt(),
                filterId = story.filterId.toInt(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                LinearProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopCenter)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 6.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarCanvas(config = story.avatarConfig, size = 104.dp, ringColor = MustardGold)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "@${story.authorUsername}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (story.stickerText.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(color = MustardGold, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = story.stickerText,
                                color = Color(0xFF1D1912),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (story.caption.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(color = Color.Black.copy(0.55f), shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = story.caption,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${story.viewCount + 1} views • ${FilterCatalog.get(story.filterId.toInt()).name}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
