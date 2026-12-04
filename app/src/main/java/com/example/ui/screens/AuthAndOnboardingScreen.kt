package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NoCell
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.BridgeNetworkCatalog
import com.example.data.firebase.GoogleSignInButton
import com.example.data.model.AvatarConfig
import com.example.ui.components.AvatarCanvas
import com.example.ui.components.AvatarCustomizerPanel
import com.example.ui.components.MascotCharacter
import com.example.ui.components.MascotSpeechCard
import com.example.ui.components.MascotType
import com.example.ui.components.WhatmustardWmLogo
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WhatmustardWmLogo(size = 64.dp)
                Column {
                    Text(
                        text = "WHATMUSTARD",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TangyCoral
                    )
                    Text(
                        text = "v1.4 • No phone number needed",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.img_auth_hero),
                contentDescription = "Whatmustard customizable avatars chatting together",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clip(RoundedCornerShape(26.dp))
            )

            MascotSpeechCard(
                mascot = MascotType.MUSTY,
                name = "Musty",
                roleTag = "Mascot",
                message = "Hi! I am Musty, mascot of Whatmustard! Tap Continue below to accept our zero-surveillance Privacy Promise."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color(0xFF14C2D6).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MascotCharacter(mascot = MascotType.JANIE, size = 48.dp)
                        Text("Janie", fontWeight = FontWeight.Bold, color = Color(0xFF0E8E9E), style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Personal guide — never reads your chats!",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Surface(
                    color = Color(0xFF7C3AED).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MascotCharacter(mascot = MascotType.BOB, size = 48.dp)
                        Text("Bob", fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED), style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Safety guardian — keeps bad actors out!",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.NoCell, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("No Phone #") }
                )
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Nobody Watches") }
                )
                AssistChip(
                    onClick = {},
                    leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("9 App Bridges") }
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Continue & sync across every device",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "WhatsApp • Telegram • Signal • Snapchat • iMessage • QQ • WeChat • Messenger • Discord",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg -> errorMessage = msg }
                    )
                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onCreateProfile: (
        username: String,
        displayName: String,
        pin: String,
        avatar: AvatarConfig,
        initialBridges: List<String>,
        starterGroupName: String?
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(AvatarConfig()) }
    var wantsStarterGroup by remember { mutableStateOf<Boolean?>(null) }
    var starterGroupName by remember { mutableStateOf("") }
    val selectedBridges = remember { mutableStateListOf("whatsapp", "telegram", "imessage") }
    var localError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WhatmustardWmLogo(size = 40.dp)
                    Text("Setup • Step ${step + 1} of 3", style = MaterialTheme.typography.titleMedium)
                }
                if (step > 0) {
                    IconButton(onClick = { step--; localError = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous step")
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1) / 3f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
            )

            when (step) {
                0 -> {
                    MascotSpeechCard(
                        mascot = MascotType.MUSTY,
                        name = "Musty",
                        roleTag = "Name & PIN",
                        message = "Now make a Name, @username, and a 4 to 7-digit PIN (like 8910254)! Zero phone numbers needed."
                    )

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
                        label = { Text("Name (e.g. Bob)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_display_input")
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' || c == '.' }.take(24) },
                        label = { Text("Username (no phone number)") },
                        leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_username_input")
                    )

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Make a PIN (4–7 digits, e.g. 8910254)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_pin_input")
                    )

                    if (username.length >= 3) {
                        Surface(
                            color = SignalMint.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your personal invite link: mustard.ws/join/$username",
                                style = MaterialTheme.typography.labelLarge,
                                color = SignalMint,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                1 -> {
                    MascotSpeechCard(
                        mascot = MascotType.JANIE,
                        name = "Janie",
                        roleTag = "Profile Pic",
                        message = "Add a Profile Pic! Pick Mii Classic, Chibi Clay, Pixel Retro, or Cyber Neon and tap + to remix."
                    )

                    // Cyan-framed portrait inspired by Sketch "ADD A PROFILE PIC"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(132.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .border(3.dp, Color(0xFF14C2D6), RoundedCornerShape(22.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            AvatarCanvas(config = avatar, size = 104.dp, ringColor = MustardGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        IconButton(
                            onClick = {
                                avatar = avatar.copy(
                                    hairStyle = (avatar.hairStyle + 1) % 6,
                                    eyeStyle = (avatar.eyeStyle + 1) % 4,
                                    mouthStyle = (avatar.mouthStyle + 1) % 4,
                                    accessory = (avatar.accessory + 1) % 5
                                )
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color(0xFF14C2D6), CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Remix Profile Pic", tint = Color(0xFF14C2D6))
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            AvatarCustomizerPanel(config = avatar, onChange = { avatar = it })
                        }
                    }
                }

                else -> {
                    MascotSpeechCard(
                        mascot = MascotType.MUSTY,
                        name = "Musty",
                        roleTag = "Groups & Bridges",
                        message = if (wantsStarterGroup == false) "It's OK! Tap Continue to jump right into Whatmustard." else "Great! Wanna make a group & add your messaging apps?"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { wantsStarterGroup = false },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (wantsStarterGroup == false) TangyCoral.copy(alpha = 0.16f) else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Text("NO, IT'S OK!", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                wantsStarterGroup = true
                                if (starterGroupName.isBlank()) {
                                    starterGroupName = "${displayName.ifBlank { username }}'s Squad"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (wantsStarterGroup == true) SignalMint else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Text("OFC BRO!", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (wantsStarterGroup == true) {
                        OutlinedTextField(
                            value = starterGroupName,
                            onValueChange = { starterGroupName = it.take(60) },
                            label = { Text("Starter Group Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ADD PEOPLE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text("mustard.ws/join/${username.ifBlank { "you" }}", style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Join me on Whatmustard! mustard.ws/join/$username")
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Whatmustard Link"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share invite link")
                                }
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add Messages (Chat with anyone without Whatmustard!)", style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                BridgeNetworkCatalog.externalBridges.forEach { net ->
                                    val active = net.id in selectedBridges
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            if (active) selectedBridges.remove(net.id)
                                            else selectedBridges.add(net.id)
                                        },
                                        label = { Text(net.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!localError.isNullOrBlank()) {
                Text(
                    text = localError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    when (step) {
                        0 -> {
                            when {
                                username.length < 3 -> localError = "Username must be at least 3 characters."
                                pin.length !in 4..7 -> localError = "Enter a 4 to 7-digit PIN."
                                else -> {
                                    localError = null
                                    step = 1
                                }
                            }
                        }
                        1 -> {
                            localError = null
                            step = 2
                        }
                        else -> {
                            onCreateProfile(
                                username,
                                displayName.ifBlank { username },
                                pin,
                                avatar,
                                selectedBridges.toList(),
                                if (wantsStarterGroup == true) starterGroupName.ifBlank { "$username's Squad" } else null
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(if (step < 2) "onboarding_next_button" else "create_profile_button")
            ) {
                Text(
                    text = if (step < 2) "Continue" else "Continue into Whatmustard",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun PinLockScreen(
    username: String,
    onUnlock: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 420.dp).padding(24.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MascotCharacter(mascot = MascotType.BOB, size = 64.dp)
                Text("Whatmustard Vault Locked", style = MaterialTheme.typography.headlineMedium)
                Text("@$username • Enter your 4–7 digit PIN", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.filter { ch -> ch.isDigit() }.take(7) },
                    label = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pin_unlock_input")
                )
                Button(
                    onClick = { onUnlock(pinInput) },
                    enabled = pinInput.length in 4..7,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pin_unlock_button")
                ) {
                    Text("Unlock Chats")
                }
            }
        }
    }
}
