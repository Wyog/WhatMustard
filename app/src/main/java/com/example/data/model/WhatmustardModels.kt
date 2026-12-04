package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AvatarConfig(
    val style: String = "mii",
    val skinHex: String = "#FAD4B8",
    val hairStyle: Long = 1L,
    val hairHex: String = "#2C1B18",
    val eyeStyle: Long = 0L,
    val eyebrowStyle: Long = 0L,
    val mouthStyle: Long = 1L,
    val accessory: Long = 0L,
    val outfitHex: String = "#F4B400"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "style" to style.ifBlank { "mii" },
        "skinHex" to skinHex.ifBlank { "#FAD4B8" },
        "hairStyle" to hairStyle.coerceIn(0L, 20L),
        "hairHex" to hairHex.ifBlank { "#2C1B18" },
        "eyeStyle" to eyeStyle.coerceIn(0L, 20L),
        "eyebrowStyle" to eyebrowStyle.coerceIn(0L, 20L),
        "mouthStyle" to mouthStyle.coerceIn(0L, 20L),
        "accessory" to accessory.coerceIn(0L, 20L),
        "outfitHex" to outfitHex.ifBlank { "#F4B400" }
    )
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val pinHash: String = "",
    val walletBalanceCents: Long = 5000L,
    val selectedBackgroundId: Long = 0L,
    val disappearingHours: Long = 24L,
    val discoveredEggs: List<String> = emptyList(),
    val connectedNetworks: List<String> = emptyList(),
    val avatarConfig: AvatarConfig = AvatarConfig(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val badgeType: String = "none",
    val discoverable: Boolean = true,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val avatarConfig: AvatarConfig = AvatarConfig(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val targetUid: String = "",
    val targetUsername: String = "",
    val targetDisplayName: String = "",
    val status: String = "friend",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMember(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val relation: String = "Mom",
    val name: String = "",
    val linkedUsername: String = "",
    val note: String = "",
    val avatarConfig: AvatarConfig = AvatarConfig(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MoneyGift(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val recipientName: String = "",
    val recipientUsername: String = "",
    val amountCents: Long = 500L,
    val wrapStyle: String = "mustard_drop",
    val note: String = "",
    val direction: String = "sent",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val convType: String = "direct",
    val network: String = "whatmustard",
    val schoolTag: String? = null,
    val backgroundId: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val lastMessageText: String = "",
    val lastMessageCheckmark: String = "sent",
    val discoverableGroup: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderUsername: String = "",
    val text: String = "",
    val messageType: String = "text",
    val checkmark: String = "sent",
    val filterId: Long? = null,
    val giftAmountCents: Long? = null,
    val gameMoveData: String? = null,
    val memberUids: List<String> = emptyList(),
    val discoverable: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Story(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorUsername: String = "",
    val caption: String = "",
    val filterId: Long = 0L,
    val backgroundId: Long = 0L,
    val stickerText: String = "",
    val active: Boolean = true,
    val viewCount: Long = 0L,
    val avatarConfig: AvatarConfig = AvatarConfig(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostUsername: String = "",
    val title: String = "",
    val youtubeVideoId: String = "jfKfPfyJRdk",
    val playing: Boolean = true,
    val positionSeconds: Long = 0L,
    val viewerCount: Long = 1L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun serverTimestampOr(existing: Timestamp?): Any = existing ?: FieldValue.serverTimestamp()
