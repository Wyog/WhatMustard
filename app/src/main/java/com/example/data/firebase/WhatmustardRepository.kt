package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AvatarConfig
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.FamilyMember
import com.example.data.model.FriendEntry
import com.example.data.model.MoneyGift
import com.example.data.model.PublicProfile
import com.example.data.model.Story
import com.example.data.model.UserAccount
import com.example.data.model.WatchRoom
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class WhatmustardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> safeSnapshotFlow(
        path: String,
        upstream: Flow<T>
    ): Flow<T> = flow {
        val uid = requireUserId()
        emitAll(
            upstream.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
        )
    }

    fun observeAccount(userId: String): Flow<UserAccount?> {
        val path = "users/$userId"
        return safeSnapshotFlow(
            path,
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    fun observePublicProfiles(): Flow<List<PublicProfile>> {
        val path = "public_profiles"
        return safeSnapshotFlow(
            path,
            db.collection("public_profiles")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> {
        val path = "users/$userId/friends"
        return safeSnapshotFlow(
            path,
            db.collection("users").document(userId).collection("friends")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    fun observeFamily(userId: String): Flow<List<FamilyMember>> {
        val path = "users/$userId/family"
        return safeSnapshotFlow(
            path,
            db.collection("users").document(userId).collection("family")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }

    fun observeGifts(userId: String): Flow<List<MoneyGift>> {
        val path = "users/$userId/gifts"
        return safeSnapshotFlow(
            path,
            db.collection("users").document(userId).collection("gifts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MoneyGift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
        )
    }

    fun observeMyConversations(userId: String): Flow<List<Conversation>> {
        val path = "conversations"
        return safeSnapshotFlow(
            path,
            db.collection("conversations")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
        )
    }

    fun observeDiscoverableGroups(): Flow<List<Conversation>> {
        val path = "conversations"
        return safeSnapshotFlow(
            path,
            db.collection("conversations")
                .whereEqualTo("discoverableGroup", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
        )
    }

    fun observeMessages(conversationId: String, userId: String, isDiscoverable: Boolean): Flow<List<ChatMessage>> {
        val path = "conversations/$conversationId/messages"
        val query = if (isDiscoverable) {
            db.collection("conversations").document(conversationId).collection("messages")
                .whereEqualTo("discoverable", true)
        } else {
            db.collection("conversations").document(conversationId).collection("messages")
                .whereArrayContains("memberUids", userId)
        }
        return safeSnapshotFlow(
            path,
            query.snapshots().map { snap ->
                snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
            }
        )
    }

    fun observeStories(): Flow<List<Story>> {
        val path = "stories"
        return safeSnapshotFlow(
            path,
            db.collection("stories")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Story::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
        )
    }

    fun observeWatchRooms(): Flow<List<WatchRoom>> {
        val path = "watch_rooms"
        return safeSnapshotFlow(
            path,
            db.collection("watch_rooms")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
        )
    }

    suspend fun createProfile(
        username: String,
        displayName: String,
        pin: String,
        avatarConfig: AvatarConfig,
        connectedNetworks: List<String> = emptyList()
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "").take(24)
            require(cleanUsername.length >= 3) { "Username must be at least 3 characters" }
            val cleanDisplay = displayName.trim().take(40).ifBlank { cleanUsername }
            require(pin.length in 4..7 && pin.all { it.isDigit() }) { "PIN must be 4 to 7 digits" }

            path = "users/$uid"
            val pinHash = sha256(pin)
            val userPayload = mapOf(
                "userId" to uid,
                "username" to cleanUsername,
                "displayName" to cleanDisplay,
                "pinHash" to pinHash,
                "walletBalanceCents" to 5000L,
                "selectedBackgroundId" to 0L,
                "disappearingHours" to 24L,
                "discoveredEggs" to listOf("egg_05"),
                "connectedNetworks" to connectedNetworks.distinct().take(10),
                "avatarConfig" to avatarConfig.toMap(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val publicPayload = mapOf(
                "userId" to uid,
                "username" to cleanUsername,
                "displayName" to cleanDisplay,
                "bio" to "On Whatmustard • No phone number needed",
                "badgeType" to "none",
                "discoverable" to true,
                "followersCount" to 0L,
                "followingCount" to 0L,
                "avatarConfig" to avatarConfig.toMap(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(db.collection("users").document(uid), userPayload)
            batch.set(db.collection("public_profiles").document(uid), publicPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAvatarAndProfile(
        displayName: String,
        bio: String,
        avatarConfig: AvatarConfig
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40)
            require(cleanName.isNotEmpty()) { "Display name required" }
            val cleanBio = bio.trim().take(160)
            path = "users/$uid"
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "avatarConfig" to avatarConfig.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "bio" to cleanBio,
                    "avatarConfig" to avatarConfig.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedBackground(backgroundId: Int): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val bounded = backgroundId.coerceIn(0, 449).toLong()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "selectedBackgroundId" to bounded,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisappearingTimer(hours: Long): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "disappearingHours" to hours.coerceIn(0L, 168L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleConnectedNetwork(networkId: String, currentList: List<String>): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updated = if (networkId in currentList) {
                currentList.filterNot { it == networkId }
            } else {
                (currentList + networkId).distinct().take(10)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "connectedNetworks" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockEasterEgg(eggId: String, currentEggs: List<String>): Result<Boolean> {
        var path = "users"
        return try {
            val uid = requireUserId()
            if (eggId in currentEggs || currentEggs.size >= 50) return Result.success(false)
            path = "users/$uid"
            val updated = (currentEggs + eggId).distinct().take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "discoveredEggs" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addFriendOrFollow(
        targetUid: String,
        targetUsername: String,
        targetDisplayName: String,
        status: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(targetUsername.isNotBlank())
            val safeId = targetUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
            path = "users/$uid/friends/$safeId"
            val payload = mapOf(
                "ownerId" to uid,
                "targetUid" to targetUid.take(128),
                "targetUsername" to targetUsername.take(30),
                "targetDisplayName" to targetDisplayName.take(40),
                "status" to status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("friends").document(safeId).set(payload).await()
            if (status == "following" && targetUid != uid) {
                db.collection("public_profiles").document(targetUid).update(
                    mapOf(
                        "followersCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendDocId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/friends/$friendDocId"
            db.collection("users").document(uid).collection("friends").document(friendDocId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addFamilyMember(
        relation: String,
        name: String,
        linkedUsername: String,
        note: String,
        avatarConfig: AvatarConfig
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Family member name is required" }
            val docRef = db.collection("users").document(uid).collection("family").document()
            path = docRef.path
            val payload = mapOf(
                "ownerId" to uid,
                "relation" to relation,
                "name" to cleanName,
                "linkedUsername" to linkedUsername.trim().take(24),
                "note" to note.trim().take(120),
                "avatarConfig" to avatarConfig.toMap(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFamilyMember(memberId: String): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid/family/$memberId"
            db.collection("users").document(uid).collection("family").document(memberId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMoneyGift(
        recipientName: String,
        recipientUsername: String,
        amountCents: Long,
        wrapStyle: String,
        note: String,
        currentBalanceCents: Long,
        conversationId: String? = null,
        senderUsername: String = "me",
        convMemberUids: List<String> = emptyList(),
        isDiscoverableConv: Boolean = false
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(amountCents in 100L..1000000L) { "Gift amount must be between $1 and $10,000" }
            require(currentBalanceCents >= amountCents) { "Insufficient Whatmustard Gift Credits" }

            val giftRef = db.collection("users").document(uid).collection("gifts").document()
            path = giftRef.path
            val batch = db.batch()
            batch.set(
                giftRef,
                mapOf(
                    "ownerId" to uid,
                    "recipientName" to recipientName.trim().take(40).ifBlank { "Friend" },
                    "recipientUsername" to recipientUsername.trim().take(30).ifBlank { "friend" },
                    "amountCents" to amountCents,
                    "wrapStyle" to wrapStyle,
                    "note" to note.trim().take(120),
                    "direction" to "sent",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "walletBalanceCents" to (currentBalanceCents - amountCents),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!conversationId.isNullOrBlank()) {
                val msgRef = db.collection("conversations").document(conversationId)
                    .collection("messages").document()
                val members = (convMemberUids + uid).distinct().take(20)
                val dollars = "$${amountCents / 100}"
                val msgText = "Sent a $dollars Money Gift ($wrapStyle)${if (note.isNotBlank()) ": $note" else ""}"
                batch.set(
                    msgRef,
                    mapOf(
                        "conversationId" to conversationId,
                        "senderId" to uid,
                        "senderUsername" to senderUsername.take(30),
                        "text" to msgText.take(1000),
                        "messageType" to "money_gift",
                        "checkmark" to "delivered",
                        "giftAmountCents" to amountCents,
                        "memberUids" to members,
                        "discoverable" to isDiscoverableConv,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    db.collection("conversations").document(conversationId),
                    mapOf(
                        "lastMessageText" to msgText.take(500),
                        "lastMessageCheckmark" to "delivered",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun topUpGiftCredits(currentBalanceCents: Long, addCents: Long = 2500L): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val next = (currentBalanceCents + addCents).coerceAtMost(10000000L)
            db.collection("users").document(uid).update(
                mapOf(
                    "walletBalanceCents" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createConversation(
        title: String,
        convType: String,
        network: String,
        schoolTag: String? = null,
        backgroundId: Int = 0,
        otherUids: List<String> = emptyList(),
        discoverableGroup: Boolean = false
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Chat title cannot be empty" }
            val docRef = db.collection("conversations").document()
            path = docRef.path
            val members = (listOf(uid) + otherUids).distinct().take(20)
            val payload = mutableMapOf<String, Any>(
                "ownerId" to uid,
                "title" to cleanTitle,
                "convType" to convType,
                "network" to network,
                "backgroundId" to backgroundId.coerceIn(0, 449).toLong(),
                "memberUids" to members,
                "lastMessageText" to "Conversation started on Whatmustard",
                "lastMessageCheckmark" to "sent",
                "discoverableGroup" to discoverableGroup,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!schoolTag.isNullOrBlank()) {
                payload["schoolTag"] = schoolTag.trim().take(40)
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinDiscoverableGroup(conversation: Conversation): Result<Unit> {
        var path = "conversations/${conversation.id}"
        return try {
            val uid = requireUserId()
            if (uid in conversation.memberUids) return Result.success(Unit)
            val updatedMembers = (conversation.memberUids + uid).distinct().take(20)
            db.collection("conversations").document(conversation.id).update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateConversationBackground(conversationId: String, backgroundId: Int): Result<Unit> {
        var path = "conversations/$conversationId"
        return try {
            requireUserId()
            db.collection("conversations").document(conversationId).update(
                mapOf(
                    "backgroundId" to backgroundId.coerceIn(0, 449).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        conversation: Conversation,
        senderUsername: String,
        text: String,
        messageType: String = "text",
        filterId: Int? = null,
        gameMoveData: String? = null
    ): Result<Unit> {
        var path = "conversations/${conversation.id}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            val msgRef = db.collection("conversations").document(conversation.id)
                .collection("messages").document()
            path = msgRef.path
            val members = (conversation.memberUids + uid).distinct().take(20)
            val payload = mutableMapOf<String, Any?>(
                "conversationId" to conversation.id,
                "senderId" to uid,
                "senderUsername" to senderUsername.take(30).ifBlank { "mustard_user" },
                "text" to cleanText,
                "messageType" to messageType,
                "checkmark" to "delivered",
                "filterId" to filterId?.coerceIn(0, 299)?.toLong(),
                "gameMoveData" to gameMoveData?.take(200),
                "memberUids" to members,
                "discoverable" to conversation.discoverableGroup,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(msgRef, payload)
            batch.update(
                db.collection("conversations").document(conversation.id),
                mapOf(
                    "lastMessageText" to cleanText.take(500),
                    "lastMessageCheckmark" to "delivered",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markConversationRead(conversationId: String, messageIds: List<String>): Result<Unit> {
        var path = "conversations/$conversationId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("conversations").document(conversationId),
                mapOf(
                    "lastMessageCheckmark" to "read",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            messageIds.takeLast(10).forEach { msgId ->
                batch.update(
                    db.collection("conversations").document(conversationId)
                        .collection("messages").document(msgId),
                    mapOf("checkmark" to "read")
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun postStory(
        authorUsername: String,
        caption: String,
        filterId: Int,
        backgroundId: Int,
        stickerText: String,
        avatarConfig: AvatarConfig
    ): Result<Unit> {
        var path = "stories"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("stories").document()
            path = docRef.path
            val payload = mapOf(
                "authorId" to uid,
                "authorUsername" to authorUsername.take(30).ifBlank { "mustard_user" },
                "caption" to caption.trim().take(160),
                "filterId" to filterId.coerceIn(0, 299).toLong(),
                "backgroundId" to backgroundId.coerceIn(0, 449).toLong(),
                "stickerText" to stickerText.trim().take(40),
                "active" to true,
                "viewCount" to 0L,
                "avatarConfig" to avatarConfig.toMap(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementStoryView(storyId: String): Result<Unit> {
        var path = "stories/$storyId"
        return try {
            requireUserId()
            db.collection("stories").document(storyId).update(
                mapOf("viewCount" to FieldValue.increment(1L))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createWatchRoom(
        hostUsername: String,
        title: String,
        youtubeUrlOrId: String
    ): Result<String> {
        var path = "watch_rooms"
        return try {
            val uid = requireUserId()
            val videoId = extractYoutubeVideoId(youtubeUrlOrId)
            val cleanTitle = title.trim().take(80).ifBlank { "Mustard Watch Party" }
            val docRef = db.collection("watch_rooms").document()
            path = docRef.path
            val payload = mapOf(
                "hostId" to uid,
                "hostUsername" to hostUsername.take(30).ifBlank { "host" },
                "title" to cleanTitle,
                "youtubeVideoId" to videoId,
                "playing" to true,
                "positionSeconds" to 0L,
                "viewerCount" to 1L,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWatchRoomPlayback(
        roomId: String,
        playing: Boolean,
        positionSeconds: Long,
        youtubeVideoId: String? = null
    ): Result<Unit> {
        var path = "watch_rooms/$roomId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "playing" to playing,
                "positionSeconds" to positionSeconds.coerceIn(0L, 86400L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!youtubeVideoId.isNullOrBlank()) {
                updates["youtubeVideoId"] = extractYoutubeVideoId(youtubeUrlOrId = youtubeVideoId)
            }
            db.collection("watch_rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun verifyPin(rawPin: String, storedHash: String): Boolean =
        sha256(rawPin) == storedHash

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(64)
    }

    companion object {
        fun extractYoutubeVideoId(youtubeUrlOrId: String): String {
            val raw = youtubeUrlOrId.trim()
            val patterns = listOf(
                Regex("(?:v=|youtu\\.be/|embed/|shorts/)([a-zA-Z0-9_\\-]{6,15})"),
                Regex("^([a-zA-Z0-9_\\-]{6,15})$")
            )
            for (pattern in patterns) {
                val match = pattern.find(raw)
                if (match != null) return match.groupValues[1]
            }
            return "jfKfPfyJRdk"
        }
    }
}
