package com.example.data.catalog

import androidx.compose.ui.graphics.Color

data class BridgeNetwork(
    val id: String,
    val name: String,
    val badgeLabel: String,
    val color: Color,
    val packageName: String,
    val description: String
)

object BridgeNetworkCatalog {
    val all: List<BridgeNetwork> = listOf(
        BridgeNetwork("whatmustard", "Whatmustard", "WM", Color(0xFFF4B400), "", "Native zero-surveillance chat"),
        BridgeNetwork("signal", "Signal", "SG", Color(0xFF3A76F0), "org.thoughtcrime.securesms", "End-to-end encrypted Signal bridge"),
        BridgeNetwork("messenger", "Facebook Messenger", "FB", Color(0xFF0084FF), "com.facebook.orca", "Messenger thread & sticker bridge"),
        BridgeNetwork("whatsapp", "WhatsApp", "WA", Color(0xFF25D366), "com.whatsapp", "WhatsApp relay without sharing your SIM"),
        BridgeNetwork("telegram", "Telegram", "TG", Color(0xFF2AABEE), "org.telegram.messenger", "Cloud channels & Telegram relay"),
        BridgeNetwork("qq", "QQ", "QQ", Color(0xFF12B7F5), "com.tencent.mobileqq", "Tencent QQ bridge & red packets"),
        BridgeNetwork("wechat", "WeChat", "WC", Color(0xFF07C160), "com.tencent.mm", "WeChat moments & chat relay"),
        BridgeNetwork("discord", "Discord", "DC", Color(0xFF5865F2), "com.discord", "Discord servers & DM relay"),
        BridgeNetwork("imessage", "iMessage", "iM", Color(0xFF34C759), "", "iMessage bubbles & mini-game relay"),
        BridgeNetwork("snapchat", "Snapchat", "SC", Color(0xFFFFFC00), "com.snapchat.android", "Snapchat streaks & filter relay")
    )

    val externalBridges: List<BridgeNetwork> = all.filter { it.id != "whatmustard" }

    fun get(id: String): BridgeNetwork =
        all.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: all.first()
}
