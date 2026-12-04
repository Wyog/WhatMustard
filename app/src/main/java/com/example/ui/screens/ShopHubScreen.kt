package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyBitcoin
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ShopCatalog
import com.example.data.catalog.ShopItem
import com.example.data.model.Conversation
import com.example.data.model.UserAccount
import com.example.ui.components.WhatmustardWmLogo
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopHubPane(
    account: UserAccount,
    conversations: List<Conversation>,
    onBuyWithCredits: (ShopItem, String?) -> Unit,
    onShareItemToConversation: (Conversation, ShopItem, String?) -> Unit,
    onTopUpCredits: () -> Unit
) {
    var cryptoMode by remember { mutableStateOf(false) }
    var shareTargetItem by remember { mutableStateOf<Pair<ShopItem, String?>?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // SHOPPING BY header inspired by Sketch #14 & #15
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            WhatmustardWmLogo(size = 42.dp)
                            Column {
                                Text("Shop Together", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Credits: $${account.walletBalanceCents / 100}.00 • WeChat Pay • ShopFully",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFFF7931A),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.clickable { cryptoMode = !cryptoMode }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CurrencyBitcoin, contentDescription = "Crypto Store", tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (cryptoMode) "BTC ON" else "Crypto",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Bitcoin / Cripto Prices", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = cryptoMode, onCheckedChange = { cryptoMode = it })
                    }

                    Text("Digital Payment Rails", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ShopCatalog.paymentRails) { (rail, color) ->
                            Surface(
                                color = color.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = rail,
                                    color = if (rail == "Whatmustard Pay") Color(0xFF7A5900) else color,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(onClick = onTopUpCredits, modifier = Modifier.fillMaxWidth()) {
                        Text("+$25 Gift Credits")
                    }
                }
            }
        }

        // Coolest Items (Sketch #15)
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Coolest Items", style = MaterialTheme.typography.titleMedium)
            }
        }
        items(ShopCatalog.coolestItems, key = { it.id }) { item ->
            ShopItemCard(
                item = item,
                cryptoMode = cryptoMode,
                onBuy = { variant -> onBuyWithCredits(item, variant) },
                onShare = { variant -> shareTargetItem = item to variant }
            )
        }

        // Phone & Electronics up to 50% off (Sketch #16)
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = TangyCoral)
                    Text("Phone & Electronics", style = MaterialTheme.typography.titleMedium)
                }
                Surface(color = TangyCoral, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "UP TO 50% OFF!",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        items(ShopCatalog.phoneDeals, key = { it.id }) { item ->
            ShopItemCard(
                item = item,
                cryptoMode = cryptoMode,
                onBuy = { variant -> onBuyWithCredits(item, variant) },
                onShare = { variant -> shareTargetItem = item to variant }
            )
        }

        // ShopFully Supermarket Flyers (Sketch #14)
        item {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Storefront, contentDescription = null, tint = SignalMint)
                Text("ShopFully Flyers & Supermarkets", style = MaterialTheme.typography.titleMedium)
            }
        }
        items(ShopCatalog.shopFullyPartners, key = { it.id }) { partner ->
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(partner.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalOffer, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(partner.name, style = MaterialTheme.typography.titleMedium)
                        Text(partner.dealHeadline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    shareTargetItem?.let { (item, variant) ->
        AlertDialog(
            onDismissRequest = { shareTargetItem = null },
            title = { Text("Shop Together in Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Send ${item.name}${if (variant != null) " ($variant)" else ""} to:")
                    if (conversations.isEmpty()) {
                        Text("Start a chat in the Chats tab first so you can share deals together!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        conversations.take(6).forEach { conv ->
                            OutlinedButton(
                                onClick = {
                                    onShareItemToConversation(conv, item, variant)
                                    shareTargetItem = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(conv.title)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { shareTargetItem = null }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopItemCard(
    item: ShopItem,
    cryptoMode: Boolean,
    onBuy: (String?) -> Unit,
    onShare: (String?) -> Unit
) {
    var selectedVariant by remember(item.id) { mutableStateOf(item.variants.firstOrNull()) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, item.accentColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium)
                        item.badge?.let { badge ->
                            Surface(color = item.accentColor, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = badge,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (item.specs.isNotBlank()) {
                        Text(item.specs, style = MaterialTheme.typography.labelSmall, color = item.accentColor)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (item.originalPrice != null) {
                        Text(
                            text = item.originalPrice,
                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (cryptoMode) item.cryptoPrice else item.displayPrice,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (cryptoMode) Color(0xFFF7931A) else item.accentColor
                    )
                    Text(
                        text = item.yuanPrice,
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalMint
                    )
                }
            }

            if (item.variants.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.variants.forEach { variant ->
                        FilterChip(
                            selected = selectedVariant == variant,
                            onClick = { selectedVariant = variant },
                            label = { Text(variant) }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onBuy(selectedVariant) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Order (${if (cryptoMode) item.cryptoPrice else item.displayPrice})")
                }
                OutlinedButton(onClick = { onShare(selectedVariant) }) {
                    Icon(Icons.Default.Share, contentDescription = "Share to Chat", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("In Chat")
                }
            }
        }
    }
}

@Composable
fun InChatShopPickerDialog(
    onPickItem: (ShopItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Shop Together • Drop in Chat") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ShopCatalog.all, key = { it.id }) { item ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPickItem(item)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = item.displayPrice,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = item.accentColor
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
