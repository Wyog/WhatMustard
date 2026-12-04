package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.catalog.EasterEggCatalog
import com.example.data.model.MoneyGift
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArcadeAndExtrasScreen(
    account: UserAccount,
    conversations: List<com.example.data.model.Conversation>,
    giftsState: UiState<List<MoneyGift>>,
    onTriggerEgg: (String) -> Unit,
    onSendGift: (name: String, username: String, dollars: Int, wrap: String, note: String) -> Unit,
    onShareShopItemToChat: (com.example.data.model.Conversation, com.example.data.catalog.ShopItem, String?) -> Unit,
    onTopUpCredits: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Mini-Games", "Shop", "50 Eggs", "Gifts")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Arcade, Shop & Eggs", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "iMessage mini-games, Shop Together & Phone Deals, 50 Easter eggs, and money gifts",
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
            0 -> MiniGamesPane(onUnlockGameEgg = onTriggerEgg)
            1 -> ShopHubPane(
                account = account,
                conversations = conversations,
                onBuyWithCredits = { item, variant ->
                    val dollars = (item.priceCents / 100L).toInt().coerceAtLeast(1)
                    onSendGift(
                        "Whatmustard Shop",
                        "wm_shop",
                        dollars,
                        "mustard_drop",
                        "Ordered ${item.name}${if (variant != null) " ($variant)" else ""}"
                    )
                },
                onShareItemToConversation = onShareShopItemToChat,
                onTopUpCredits = onTopUpCredits
            )
            2 -> EasterEggsVaultPane(
                discoveredIds = account.discoveredEggs,
                onTestSecretCode = onTriggerEgg
            )
            3 -> MoneyGiftsWalletPane(
                account = account,
                giftsState = giftsState,
                onSendGift = onSendGift,
                onTopUp = onTopUpCredits
            )
        }
    }
}

@Composable
private fun MiniGamesPane(
    onUnlockGameEgg: (String) -> Unit
) {
    var gameMode by remember { mutableIntStateOf(0) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = gameMode == 0, onClick = { gameMode = 0 }, label = { Text("8-Ball Pool") })
                FilterChip(selected = gameMode == 1, onClick = { gameMode = 1 }, label = { Text("Cup Pong") })
                FilterChip(selected = gameMode == 2, onClick = { gameMode = 2 }, label = { Text("4x4 Grid") })
            }
        }
        item {
            when (gameMode) {
                0 -> EightBallMiniGame(onScore = { onUnlockGameEgg("game:8ball") })
                1 -> CupPongMiniGame(onScore = { onUnlockGameEgg("game:pong") })
                else -> SpeedGridMiniGame(onWin = { onUnlockGameEgg("game:grid") })
            }
        }
    }
}

@Composable
private fun EightBallMiniGame(onScore: () -> Unit) {
    var aimAngle by remember { mutableFloatStateOf(-45f) }
    var power by remember { mutableFloatStateOf(0.75f) }
    var cueX by remember { mutableFloatStateOf(0.28f) }
    var cueY by remember { mutableFloatStateOf(0.50f) }
    var targetX by remember { mutableFloatStateOf(0.68f) }
    var targetY by remember { mutableFloatStateOf(0.45f) }
    var targetSunk by remember { mutableStateOf(false) }
    var shots by remember { mutableIntStateOf(0) }
    var shooting by remember { mutableStateOf(false) }

    LaunchedEffect(shooting) {
        if (!shooting) return@LaunchedEffect
        val rad = aimAngle * PI.toFloat() / 180f
        var vx = cos(rad) * 0.032f * power
        var vy = sin(rad) * 0.032f * power
        var tvx = 0f
        var tvy = 0f
        repeat(48) {
            cueX += vx
            cueY += vy
            if (cueX < 0.08f || cueX > 0.92f) { vx = -vx; cueX = cueX.coerceIn(0.08f, 0.92f) }
            if (cueY < 0.12f || cueY > 0.88f) { vy = -vy; cueY = cueY.coerceIn(0.12f, 0.88f) }

            if (!targetSunk) {
                val dist = hypot(cueX - targetX, cueY - targetY)
                if (dist < 0.09f) {
                    tvx = vx * 1.15f
                    tvy = vy * 1.15f
                    vx = -vx * 0.4f
                    vy = -vy * 0.4f
                }
                targetX += tvx
                targetY += tvy
                if (targetX < 0.08f || targetX > 0.92f) { tvx = -tvx; targetX = targetX.coerceIn(0.08f, 0.92f) }
                if (targetY < 0.12f || targetY > 0.88f) { tvy = -tvy; targetY = targetY.coerceIn(0.12f, 0.88f) }
                tvx *= 0.96f
                tvy *= 0.96f

                val inCorner = (targetX < 0.14f || targetX > 0.86f) && (targetY < 0.18f || targetY > 0.82f)
                if (inCorner) {
                    targetSunk = true
                    onScore()
                }
            }
            vx *= 0.96f
            vy *= 0.96f
            delay(20L)
        }
        shooting = false
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("iMessage 8-Ball Pool", style = MaterialTheme.typography.titleMedium)
                Text(if (targetSunk) "SUNK! ($shots shots)" else "Shots: $shots", style = MaterialTheme.typography.labelLarge, color = SignalMint)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                drawRect(Color(0xFF1E5631))
                drawRoundRect(
                    color = Color(0xFF5C3A21),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 24f)
                )
                val pockets = listOf(
                    Offset(24f, 24f), Offset(size.width / 2f, 20f), Offset(size.width - 24f, 24f),
                    Offset(24f, size.height - 24f), Offset(size.width / 2f, size.height - 20f), Offset(size.width - 24f, size.height - 24f)
                )
                pockets.forEach { drawCircle(Color.Black, 18f, it) }

                val cuePos = Offset(cueX * size.width, cueY * size.height)
                if (!shooting) {
                    val rad = aimAngle * PI.toFloat() / 180f
                    drawLine(
                        color = Color.White.copy(alpha = 0.6f),
                        start = cuePos,
                        end = Offset(cuePos.x + cos(rad) * 140f * power, cuePos.y + sin(rad) * 140f * power),
                        strokeWidth = 5f
                    )
                }
                if (!targetSunk) {
                    drawCircle(Color(0xFF1D1912), 20f, Offset(targetX * size.width, targetY * size.height))
                    drawCircle(Color.White, 8f, Offset(targetX * size.width, targetY * size.height))
                }
                drawCircle(Color.White, 20f, cuePos)
            }
            Text("Aim Angle: ${aimAngle.toInt()}°", style = MaterialTheme.typography.labelSmall)
            Slider(value = aimAngle, onValueChange = { aimAngle = it }, valueRange = -180f..180f)
            Text("Shot Power: ${(power * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(value = power, onValueChange = { power = it }, valueRange = 0.3f..1.0f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (!shooting) {
                            shots++
                            shooting = true
                        }
                    },
                    enabled = !shooting,
                    modifier = Modifier.weight(1f).testTag("shoot_8ball_button")
                ) {
                    Text("Shoot Cue Ball")
                }
                OutlinedButton(onClick = {
                    cueX = 0.28f; cueY = 0.50f; targetX = 0.68f; targetY = 0.45f; targetSunk = false; shots = 0
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }
            }
        }
    }
}

@Composable
private fun CupPongMiniGame(onScore: () -> Unit) {
    var aimX by remember { mutableFloatStateOf(0.5f) }
    var power by remember { mutableFloatStateOf(0.68f) }
    val cupsAlive = remember { mutableStateListOf(true, true, true, true, true, true) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.86f) }
    var throwing by remember { mutableStateOf(false) }

    val cupPositions = listOf(
        Offset(0.36f, 0.22f), Offset(0.50f, 0.22f), Offset(0.64f, 0.22f),
        Offset(0.43f, 0.34f), Offset(0.57f, 0.34f),
        Offset(0.50f, 0.46f)
    )

    LaunchedEffect(throwing) {
        if (!throwing) return@LaunchedEffect
        val targetY = 0.86f - power * 0.72f
        val startX = 0.5f
        for (step in 1..20) {
            val t = step / 20f
            ballX = startX + (aimX - startX) * t
            ballY = 0.86f + (targetY - 0.86f) * t
            delay(22L)
        }
        cupPositions.forEachIndexed { idx, pos ->
            if (cupsAlive[idx] && hypot(ballX - pos.x, ballY - pos.y) < 0.08f) {
                cupsAlive[idx] = false
                onScore()
            }
        }
        delay(200L)
        ballX = 0.5f
        ballY = 0.86f
        throwing = false
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("iMessage Cup Pong", style = MaterialTheme.typography.titleMedium)
                Text("${cupsAlive.count { !it }}/6 Sunk", style = MaterialTheme.typography.labelLarge, color = TangyCoral)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.4f)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                drawRect(Color(0xFF1D4ED8))
                cupPositions.forEachIndexed { idx, pos ->
                    if (cupsAlive[idx]) {
                        val center = Offset(pos.x * size.width, pos.y * size.height)
                        drawCircle(Color(0xFFEF4444), 24f, center)
                        drawCircle(Color.White, 16f, center)
                    }
                }
                if (!throwing) {
                    drawLine(
                        Color.Yellow.copy(0.6f),
                        Offset(0.5f * size.width, 0.86f * size.height),
                        Offset(aimX * size.width, (0.86f - power * 0.72f) * size.height),
                        strokeWidth = 4f
                    )
                }
                drawCircle(Color(0xFFF4B400), 14f, Offset(ballX * size.width, ballY * size.height))
            }
            Text("Aim Left / Right", style = MaterialTheme.typography.labelSmall)
            Slider(value = aimX, onValueChange = { aimX = it }, valueRange = 0.2f..0.8f)
            Text("Toss Distance", style = MaterialTheme.typography.labelSmall)
            Slider(value = power, onValueChange = { power = it }, valueRange = 0.35f..0.95f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { if (!throwing) throwing = true },
                    enabled = !throwing,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Toss Ball")
                }
                OutlinedButton(onClick = { for (i in cupsAlive.indices) cupsAlive[i] = true }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }
            }
        }
    }
}

@Composable
private fun SpeedGridMiniGame(onWin: () -> Unit) {
    val board = remember { mutableStateListOf<String>().apply { repeat(16) { add("") } } }
    var status by remember { mutableStateOf("Tap any square (Get 3 in a row!)") }
    var gameOver by remember { mutableStateOf(false) }

    fun checkWinner(): String? {
        for (r in 0..3) {
            for (c in 0..1) {
                val p = board[r * 4 + c]
                if (p.isNotEmpty() && p == board[r * 4 + c + 1] && p == board[r * 4 + c + 2]) return p
            }
        }
        for (c in 0..3) {
            for (r in 0..1) {
                val p = board[r * 4 + c]
                if (p.isNotEmpty() && p == board[(r + 1) * 4 + c] && p == board[(r + 2) * 4 + c]) return p
            }
        }
        return null
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("4x4 Speed Grid", style = MaterialTheme.typography.titleMedium)
                Text(status, style = MaterialTheme.typography.labelSmall, color = SignalMint)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0..3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        for (c in 0..3) {
                            val idx = r * 4 + c
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !gameOver && board[idx].isEmpty()) {
                                        board[idx] = "X"
                                        val w1 = checkWinner()
                                        if (w1 == "X") {
                                            status = "You Win!"
                                            gameOver = true
                                            onWin()
                                        } else {
                                            val emptyIdx = board.indexOfFirst { it.isEmpty() }
                                            if (emptyIdx >= 0) {
                                                board[emptyIdx] = "O"
                                                if (checkWinner() == "O") {
                                                    status = "Bot Wins — Rematch!"
                                                    gameOver = true
                                                }
                                            } else {
                                                status = "Draw!"
                                                gameOver = true
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = board[idx],
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (board[idx] == "X") MustardGold else TangyCoral
                                )
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    for (i in board.indices) board[i] = ""
                    gameOver = false
                    status = "Tap any square (Get 3 in a row!)"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("New Match")
            }
        }
    }
}

@Composable
private fun EasterEggsVaultPane(
    discoveredIds: List<String>,
    onTestSecretCode: (String) -> Unit
) {
    var secretInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("50 Easter Eggs Hunter", style = MaterialTheme.typography.titleMedium)
                    Text("${discoveredIds.size} / 50", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { discoveredIds.size / 50f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = { secretInput = it },
                        placeholder = { Text("Try /mustard, /konami, /matrix...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("easter_egg_input")
                    )
                    Button(onClick = {
                        onTestSecretCode(secretInput)
                        secretInput = ""
                    }) {
                        Text("Unlock")
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(EasterEggCatalog.all, key = { it.id }) { egg ->
                val found = egg.id in discoveredIds
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (found) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = if (found) Icons.Default.Egg else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (found) MustardGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("#${egg.number} ${egg.title}", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        Text(
                            text = if (found) egg.celebrationText else egg.hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoneyGiftsWalletPane(
    account: UserAccount,
    giftsState: UiState<List<MoneyGift>>,
    onSendGift: (String, String, Int, String, String) -> Unit,
    onTopUp: () -> Unit
) {
    var showSendDialog by remember { mutableStateOf(false) }
    var recipientName by remember { mutableStateOf("") }
    var recipientUser by remember { mutableStateOf("") }
    val gifts = (giftsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gifts in Money (No Bank App Needed)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$${account.walletBalanceCents / 100}.00",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Text(
                        text = "Whatmustard Gift Credits • Send Red Envelopes, Coffee Treats & Birthday Gold directly in chat",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showSendDialog = true }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Send Gift")
                        }
                        OutlinedButton(onClick = onTopUp) {
                            Text("+$25 Credits")
                        }
                    }
                }
            }
        }

        item { Text("Gift Ledger (${gifts.size})", style = MaterialTheme.typography.titleMedium) }
        if (gifts.isEmpty()) {
            item {
                Text(
                    text = "No money gifts sent yet. Wrap a Red Envelope or Mustard Drop without opening any bank app!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(gifts, key = { it.id }) { gift ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${gift.recipientName} (@${gift.recipientUsername})", style = MaterialTheme.typography.titleMedium)
                            Text("${gift.wrapStyle} ${if (gift.note.isNotBlank()) "• ${gift.note}" else ""}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = "-$${gift.amountCents / 100}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TangyCoral
                        )
                    }
                }
            }
        }
    }

    if (showSendDialog) {
        var stepOneDone by remember { mutableStateOf(false) }
        if (!stepOneDone) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showSendDialog = false },
                title = { Text("Who gets the Money Gift?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it.take(40) },
                            label = { Text("Recipient Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = recipientUser,
                            onValueChange = { recipientUser = it.lowercase().take(24) },
                            label = { Text("@username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { stepOneDone = true }) { Text("Choose Amount") }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showSendDialog = false }) { Text("Cancel") }
                }
            )
        } else {
            MoneyGiftDialog(
                recipientName = recipientName.ifBlank { "Friend" },
                walletBalanceCents = account.walletBalanceCents,
                onSend = { dollars, wrap, note ->
                    onSendGift(recipientName.ifBlank { "Friend" }, recipientUser.ifBlank { "friend" }, dollars, wrap, note)
                    showSendDialog = false
                },
                onDismiss = { showSendDialog = false }
            )
        }
    }
}
