package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.EasterEggCatalog
import com.example.data.model.UserAccount
import com.example.ui.components.MascotSpeechCard
import com.example.ui.components.MascotType
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

@Composable
fun JanieAndBobCrewDialog(
    account: UserAccount,
    onLockVault: () -> Unit,
    onOpenPrivacyAudit: () -> Unit,
    onDismiss: () -> Unit
) {
    var hintIndex by remember { mutableIntStateOf(0) }
    val undiscovered = remember(account.discoveredEggs) {
        EasterEggCatalog.all.filter { it.id !in account.discoveredEggs }
    }
    val currentHint = undiscovered.getOrNull(hintIndex % undiscovered.size.coerceAtLeast(1))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Whatmustard Crew") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MascotSpeechCard(
                    mascot = MascotType.MUSTY,
                    name = "Musty",
                    roleTag = "Mascot",
                    message = "Hey @${account.username}! Meet my sister Janie and our guardian Bob!"
                )
                MascotSpeechCard(
                    mascot = MascotType.JANIE,
                    name = "Janie",
                    roleTag = "Zero-Read Guide",
                    message = if (currentHint != null) {
                        "I never read your chats! Here's an Easter Egg hint (#${currentHint.number}): ${currentHint.hint}"
                    } else {
                        "You found all 50 Easter Eggs! Still zero chat snooping!"
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { hintIndex++ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Egg, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Next Hint")
                    }
                    OutlinedButton(
                        onClick = {
                            onOpenPrivacyAudit()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Audit")
                    }
                }
                MascotSpeechCard(
                    mascot = MascotType.BOB,
                    name = "Bob",
                    roleTag = "Safety Guardian",
                    message = "I guard your PIN vault & keep bad actors out! Tap below anytime to lock your chats."
                )
                Button(
                    onClick = {
                        onDismiss()
                        onLockVault()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lock Vault with PIN")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

private data class CityHangoutPin(
    val city: String,
    val label: String,
    val nx: Float,
    val ny: Float,
    val color: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HangoutMapDialog(
    username: String,
    onShareCityCheckIn: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var myCity by remember { mutableStateOf("Pilsen") }
    val worldPins = remember(myCity, username) {
        listOf(
            CityHangoutPin("Pilsen", "Maggie • Pilsen", 0.54f, 0.34f, Color(0xFFEC4899)),
            CityHangoutPin("Milan", "ShopFully • Milan", 0.51f, 0.43f, SignalMint),
            CityHangoutPin("Tokyo", "Kanju Tea • Tokyo", 0.84f, 0.44f, Color(0xFF16A34A)),
            CityHangoutPin("Lisbon", "CR7 GOAT • Lisbon", 0.42f, 0.46f, Color(0xFF0EA5E9)),
            CityHangoutPin(myCity, "@$username • $myCity", 0.25f, 0.39f, TangyCoral)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Friends Map (No GPS Tracking)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Set a manual city vibe without sharing live GPS coordinates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0E2A38))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Stylized latitude/longitude grid & continents silhouette
                        for (i in 1..4) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(0f, size.height * i / 5f),
                                end = Offset(size.width, size.height * i / 5f),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(size.width * i / 5f, 0f),
                                end = Offset(size.width * i / 5f, size.height),
                                strokeWidth = 2f
                            )
                        }
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.55f)
                            quadraticTo(size.width * 0.25f, size.height * 0.25f, size.width * 0.52f, size.height * 0.50f)
                            quadraticTo(size.width * 0.78f, size.height * 0.72f, size.width, size.height * 0.38f)
                        }
                        drawPath(wave, MustardGold.copy(alpha = 0.28f), style = Stroke(width = 4f))

                        worldPins.forEach { pin ->
                            val pt = Offset(pin.nx * size.width, pin.ny * size.height)
                            drawCircle(pin.color.copy(alpha = 0.32f), radius = 20f, center = pt)
                            drawCircle(pin.color, radius = 9f, center = pt)
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                    ) {
                        Text(
                            text = "Your pin: $myCity",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    worldPins.forEach { pin ->
                        FilterChip(
                            selected = myCity.equals(pin.city, ignoreCase = true),
                            onClick = { myCity = pin.city },
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = pin.color) },
                            label = { Text(pin.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = myCity,
                    onValueChange = { myCity = it.take(30) },
                    label = { Text("Your City Pin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onShareCityCheckIn(myCity.ifBlank { "Everywhere" })
                onDismiss()
            }) {
                Text("Update Pin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
