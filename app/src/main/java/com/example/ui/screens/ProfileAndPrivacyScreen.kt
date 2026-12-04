package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoCell
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.catalog.BackgroundCatalog
import com.example.data.catalog.BridgeNetworkCatalog
import com.example.data.firebase.signOut
import com.example.data.model.AvatarConfig
import com.example.data.model.UserAccount
import com.example.ui.components.AvatarCustomizerPanel
import com.example.ui.components.BackgroundPickerDialog
import com.example.ui.components.FilterPickerStrip
import com.example.ui.components.ProceduralBackgroundBox
import com.example.ui.theme.SignalMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAndPrivacyScreen(
    account: UserAccount,
    onSaveAvatarProfile: (displayName: String, bio: String, avatar: AvatarConfig) -> Unit,
    onSelectGlobalBackground: (Int) -> Unit,
    onToggleBridge: (String) -> Unit,
    onStartBridgeChat: (title: String, networkId: String) -> Unit,
    onSetDisappearingHours: (Long) -> Unit,
    onLockWithPin: () -> Unit,
    onTriggerEgg: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Mii & Studio", "9 App Bridges", "Privacy & Sync")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Studio & Privacy Vault", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "@${account.username} • Nobody watches your chats • Available everywhere",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SecondaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> AvatarAndThemeStudioPane(
                account = account,
                onSaveAvatarProfile = onSaveAvatarProfile,
                onSelectGlobalBackground = onSelectGlobalBackground,
                onTriggerFilterEgg = { onTriggerEgg("filter:299") }
            )
            1 -> BridgesHubPane(
                account = account,
                onToggleBridge = onToggleBridge,
                onStartBridgeChat = onStartBridgeChat
            )
            2 -> PrivacyAndEverywherePane(
                account = account,
                onSetDisappearingHours = onSetDisappearingHours,
                onLockWithPin = onLockWithPin,
                onInspectPrivacy = { onTriggerEgg("action:privacy") },
                onInspectEverywhere = { onTriggerEgg("action:everywhere") }
            )
        }
    }
}

@Composable
private fun AvatarAndThemeStudioPane(
    account: UserAccount,
    onSaveAvatarProfile: (String, String, AvatarConfig) -> Unit,
    onSelectGlobalBackground: (Int) -> Unit,
    onTriggerFilterEgg: () -> Unit
) {
    var displayName by remember(account.displayName) { mutableStateOf(account.displayName) }
    var bio by remember { mutableStateOf("No phone number needed • On Whatmustard") }
    var avatar by remember(account.avatarConfig) { mutableStateOf(account.avatarConfig) }
    var previewFilterId by remember { mutableIntStateOf(0) }
    var showBgDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom Avatars (Mii & More)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(160) },
                        label = { Text("Bio") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AvatarCustomizerPanel(config = avatar, onChange = { avatar = it })
                    Button(
                        onClick = { onSaveAvatarProfile(displayName, bio, avatar) },
                        modifier = Modifier.fillMaxWidth().testTag("save_avatar_button")
                    ) {
                        Text("Save Avatar & Profile")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("450 Backgrounds & 300 Filters Studio", style = MaterialTheme.typography.titleMedium)
                    ProceduralBackgroundBox(
                        backgroundId = account.selectedBackgroundId.toInt(),
                        filterId = previewFilterId,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = BackgroundCatalog.get(account.selectedBackgroundId.toInt()).name,
                            color = if (BackgroundCatalog.get(account.selectedBackgroundId.toInt()).darkSurface) Color.White else Color.Black,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.align(Alignment.Center).padding(8.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { showBgDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("open_450_bg_button")
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Browse All 450 Backgrounds")
                    }
                    FilterPickerStrip(
                        selectedFilterId = previewFilterId,
                        onSelect = {
                            previewFilterId = it
                            if (it == 299) onTriggerFilterEgg()
                        }
                    )
                }
            }
        }
    }

    if (showBgDialog) {
        BackgroundPickerDialog(
            selectedId = account.selectedBackgroundId.toInt(),
            onSelect = onSelectGlobalBackground,
            onDismiss = { showBgDialog = false }
        )
    }
}

@Composable
private fun BridgesHubPane(
    account: UserAccount,
    onToggleBridge: (String) -> Unit,
    onStartBridgeChat: (title: String, networkId: String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Connect All 9 Messaging Apps", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Bridge Signal, Facebook Messenger, WhatsApp, Telegram, QQ, WeChat, Discord, iMessage & Snapchat into one unified inbox — without exposing your phone number.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        items(BridgeNetworkCatalog.externalBridges, key = { it.id }) { net ->
            val connected = net.id in account.connectedNetworks
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(net.color),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = net.badgeLabel,
                            color = if (net.id == "snapchat") Color.Black else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(net.name, style = MaterialTheme.typography.titleMedium)
                        Text(net.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (connected) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                OutlinedButton(
                                    onClick = { onStartBridgeChat("${net.name} Bridge Chat", net.id) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Open Bridge Chat")
                                }
                                if (net.packageName.isNotBlank()) {
                                    IconButton(onClick = {
                                        val launch = context.packageManager.getLaunchIntentForPackage(net.packageName)
                                        if (launch != null) {
                                            context.startActivity(launch)
                                        } else {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "Add me on Whatmustard @${account.username} (${net.name} Bridge)")
                                            }
                                            context.startActivity(Intent.createChooser(share, "Share ${net.name} Bridge"))
                                        }
                                    }) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Launch ${net.name}")
                                    }
                                }
                            }
                        }
                    }
                    Switch(
                        checked = connected,
                        onCheckedChange = { onToggleBridge(net.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrivacyAndEverywherePane(
    account: UserAccount,
    onSetDisappearingHours: (Long) -> Unit,
    onLockWithPin: () -> Unit,
    onInspectPrivacy: () -> Unit,
    onInspectEverywhere: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_privacy_shield),
                contentDescription = "Zero-surveillance chat protection shield",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Security, contentDescription = null)
                        Text("Nobody Watches Your Chats", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("• Zero phone number collection — username & PIN only")
                    Text("• Per-user Firestore zero-trust isolation rules")
                    Text("• No ad trackers, no data brokers, no AI snooping")
                    Button(onClick = onInspectPrivacy) {
                        Icon(Icons.Default.NoCell, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verify Privacy Audit")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null)
                        Text("Disappearing Messages Timer", style = MaterialTheme.typography.titleMedium)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0L to "Off", 1L to "1 Hour", 24L to "24 Hours", 168L to "7 Days").forEach { (hrs, label) ->
                            FilterChip(
                                selected = account.disappearingHours == hrs,
                                onClick = { onSetDisappearingHours(hrs) },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedButton(onClick = onLockWithPin, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Lock App Now with PIN")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Devices, contentDescription = null, tint = SignalMint)
                        Text("Available Everywhere!", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Instant cloud sync across Android Phones, Foldables, Tablets, ChromeOS & all 9 Bridges using @${account.username}.")
                    OutlinedButton(onClick = onInspectEverywhere) {
                        Text("Check Multi-Device Sync")
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { signOut(credentialManager, scope) },
                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out (@${account.username})")
            }
        }
    }
}
