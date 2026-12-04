package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.EasterEggCatalog
import com.example.data.catalog.EasterEggItem
import com.example.data.firebase.WhatmustardRepository
import com.example.data.model.AvatarConfig
import com.example.data.model.ChatMessage
import com.example.data.model.Conversation
import com.example.data.model.FamilyMember
import com.example.data.model.FriendEntry
import com.example.data.model.MoneyGift
import com.example.data.model.PublicProfile
import com.example.data.model.Story
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.data.model.WatchRoom
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WhatmustardViewModel(
    private val repository: WhatmustardRepository,
    val currentUserId: String
) : ViewModel() {

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _unlockedEggBanner = MutableStateFlow<EasterEggItem?>(null)
    val unlockedEggBanner: StateFlow<EasterEggItem?> = _unlockedEggBanner.asStateFlow()

    private val _pinUnlocked = MutableStateFlow(true)
    val pinUnlocked: StateFlow<Boolean> = _pinUnlocked.asStateFlow()

    private val _activeConversation = MutableStateFlow<Conversation?>(null)
    val activeConversation: StateFlow<Conversation?> = _activeConversation.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val accountState: StateFlow<UiState<UserAccount?>> =
        repository.observeAccount(currentUserId).toUiStateFlow("account")

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observePublicProfiles().toUiStateFlow("public_profiles")

    val friendsState: StateFlow<UiState<List<FriendEntry>>> =
        repository.observeFriends(currentUserId).toUiStateFlow("friends")

    val familyState: StateFlow<UiState<List<FamilyMember>>> =
        repository.observeFamily(currentUserId).toUiStateFlow("family")

    val giftsState: StateFlow<UiState<List<MoneyGift>>> =
        repository.observeGifts(currentUserId).toUiStateFlow("gifts")

    val conversationsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeMyConversations(currentUserId).toUiStateFlow("conversations")

    val discoverableGroupsState: StateFlow<UiState<List<Conversation>>> =
        repository.observeDiscoverableGroups().toUiStateFlow("school_groups")

    val storiesState: StateFlow<UiState<List<Story>>> =
        repository.observeStories().toUiStateFlow("stories")

    val watchRoomsState: StateFlow<UiState<List<WatchRoom>>> =
        repository.observeWatchRooms().toUiStateFlow("watch_rooms")

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeConversation.flatMapLatest { conv ->
            if (conv == null) flowOf(UiState.Success(emptyList()))
            else repository.observeMessages(conv.id, currentUserId, conv.discoverableGroup)
                .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(UiState.Error(rootError.message ?: "Failed to load messages"))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    private val currentAccount: UserAccount?
        get() = (accountState.value as? UiState.Success)?.data

    fun showBanner(message: String) {
        _bannerMessage.value = message
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun dismissEggBanner() {
        _unlockedEggBanner.value = null
    }

    fun lockWithPin() {
        _pinUnlocked.value = false
    }

    fun unlockWithPin(pin: String): Boolean {
        val acc = currentAccount ?: return true
        val ok = repository.verifyPin(pin, acc.pinHash)
        if (ok) {
            _pinUnlocked.value = true
            triggerEggByCode("action:pin")
        } else {
            _bannerMessage.value = "Incorrect PIN (check your 4-7 digit PIN)"
        }
        return ok
    }

    fun createProfile(
        username: String,
        displayName: String,
        pin: String,
        avatar: AvatarConfig,
        initialBridges: List<String> = emptyList(),
        starterGroupName: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.createProfile(username, displayName, pin, avatar, initialBridges)
            res.onFailure { _bannerMessage.value = it.localizedMessage ?: "Profile creation failed" }
            res.onSuccess {
                _bannerMessage.value = "Welcome to Whatmustard, @$username!"
                if (!starterGroupName.isNullOrBlank()) {
                    repository.createConversation(
                        title = starterGroupName,
                        convType = "group",
                        network = "whatmustard",
                        backgroundId = 0,
                        discoverableGroup = false
                    )
                }
            }
        }
    }

    fun updateProfile(displayName: String, bio: String, avatar: AvatarConfig) {
        viewModelScope.launch {
            val res = repository.updateAvatarAndProfile(displayName, bio, avatar)
            res.onFailure { _bannerMessage.value = it.localizedMessage ?: "Update failed" }
            res.onSuccess {
                _bannerMessage.value = "Avatar & profile saved"
                if (avatar.accessory == 4L) triggerEggByCode("avatar:crown")
                if (avatar.accessory == 1L) triggerEggByCode("avatar:shades")
            }
        }
    }

    fun setGlobalBackground(bgId: Int) {
        viewModelScope.launch {
            repository.updateSelectedBackground(bgId).onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to update background"
            }
            if (bgId == 449) triggerEggByCode("bg:449")
        }
    }

    fun setDisappearingHours(hours: Long) {
        viewModelScope.launch {
            repository.updateDisappearingTimer(hours).onSuccess {
                _bannerMessage.value = if (hours == 0L) "Disappearing timer off" else "Messages auto-burn after ${hours}h"
            }
        }
    }

    fun toggleNetworkBridge(networkId: String) {
        val acc = currentAccount ?: return
        viewModelScope.launch {
            repository.toggleConnectedNetwork(networkId, acc.connectedNetworks).onSuccess {
                if (networkId == "signal") triggerEggByCode("bridge:signal")
                if (networkId == "qq") triggerEggByCode("/qq")
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to update bridge"
            }
        }
    }

    fun openConversation(conv: Conversation) {
        _activeConversation.value = conv
    }

    fun closeConversation() {
        _activeConversation.value = null
    }

    fun startConversation(
        title: String,
        convType: String,
        network: String,
        schoolTag: String? = null,
        otherUids: List<String> = emptyList(),
        discoverableGroup: Boolean = false,
        onCreated: (Conversation) -> Unit = {}
    ) {
        val bgId = (currentAccount?.selectedBackgroundId ?: 0L).toInt()
        viewModelScope.launch {
            repository.createConversation(
                title = title,
                convType = convType,
                network = network,
                schoolTag = schoolTag,
                backgroundId = bgId,
                otherUids = otherUids,
                discoverableGroup = discoverableGroup
            ).onSuccess { newId ->
                if (convType == "school") triggerEggByCode("group:school")
                val created = Conversation(
                    id = newId,
                    ownerId = currentUserId,
                    title = title,
                    convType = convType,
                    network = network,
                    schoolTag = schoolTag,
                    backgroundId = bgId.toLong(),
                    memberUids = (listOf(currentUserId) + otherUids).distinct(),
                    lastMessageText = "Conversation started on Whatmustard",
                    lastMessageCheckmark = "sent",
                    discoverableGroup = discoverableGroup
                )
                _activeConversation.value = created
                onCreated(created)
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Could not start chat"
            }
        }
    }

    fun joinSchoolGroup(conv: Conversation) {
        viewModelScope.launch {
            repository.joinDiscoverableGroup(conv).onSuccess {
                triggerEggByCode("group:school")
                _activeConversation.value = conv.copy(memberUids = (conv.memberUids + currentUserId).distinct())
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to join group"
            }
        }
    }

    fun setConversationBackground(convId: String, bgId: Int) {
        viewModelScope.launch {
            repository.updateConversationBackground(convId, bgId).onSuccess {
                _activeConversation.value = _activeConversation.value?.let {
                    if (it.id == convId) it.copy(backgroundId = bgId.toLong()) else it
                }
                if (bgId == 449) triggerEggByCode("bg:449")
            }
        }
    }

    fun sendMessage(
        conversation: Conversation,
        text: String,
        messageType: String = "text",
        filterId: Int? = null,
        gameMoveData: String? = null
    ) {
        val username = currentAccount?.username ?: "mustard_user"
        viewModelScope.launch {
            repository.sendMessage(
                conversation = conversation,
                senderUsername = username,
                text = text,
                messageType = messageType,
                filterId = filterId,
                gameMoveData = gameMoveData
            ).onSuccess {
                triggerEggByCode("action:checkmark")
                EasterEggCatalog.matchTrigger(text)?.let { egg ->
                    unlockEgg(egg)
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to send message"
            }
        }
    }

    fun markMessagesRead(conversationId: String, messageIds: List<String>) {
        if (messageIds.isEmpty()) return
        viewModelScope.launch {
            repository.markConversationRead(conversationId, messageIds)
        }
    }

    fun addFriendOrFollow(profile: PublicProfile, status: String) {
        viewModelScope.launch {
            repository.addFriendOrFollow(
                targetUid = profile.userId,
                targetUsername = profile.username,
                targetDisplayName = profile.displayName,
                status = status
            ).onSuccess {
                if (status == "friend") triggerEggByCode("action:friend")
                if (status == "following") triggerEggByCode("action:follow")
                _bannerMessage.value = if (status == "friend") {
                    "Added @${profile.username} as friend!"
                } else {
                    "Following @${profile.username}!"
                }
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Action failed"
            }
        }
    }

    fun addManualFriend(username: String, displayName: String) {
        val clean = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "")
        if (clean.length < 3) {
            _bannerMessage.value = "Username must be at least 3 characters"
            return
        }
        viewModelScope.launch {
            repository.addFriendOrFollow(
                targetUid = "ext_$clean",
                targetUsername = clean,
                targetDisplayName = displayName.trim().ifBlank { "@$clean" },
                status = "friend"
            ).onSuccess {
                triggerEggByCode("action:friend")
                _bannerMessage.value = "Added @$clean to your Friends!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Could not add friend"
            }
        }
    }

    fun removeFriend(friendId: String) {
        viewModelScope.launch {
            repository.removeFriend(friendId)
        }
    }

    fun addFamilyMember(
        relation: String,
        name: String,
        linkedUsername: String,
        note: String,
        avatarConfig: AvatarConfig
    ) {
        viewModelScope.launch {
            repository.addFamilyMember(relation, name, linkedUsername, note, avatarConfig)
                .onSuccess {
                    if (relation in listOf("Mom", "Dad")) triggerEggByCode("family:parent")
                    if (relation in listOf("Sister", "Brother")) triggerEggByCode("family:sibling")
                    _bannerMessage.value = "$name ($relation) added to your Bloodline!"
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Failed to add family member"
                }
        }
    }

    fun removeFamilyMember(memberId: String) {
        viewModelScope.launch {
            repository.removeFamilyMember(memberId)
        }
    }

    fun sendMoneyGift(
        recipientName: String,
        recipientUsername: String,
        amountDollars: Int,
        wrapStyle: String,
        note: String,
        conversation: Conversation? = null
    ) {
        val acc = currentAccount ?: return
        val cents = amountDollars.toLong() * 100L
        viewModelScope.launch {
            repository.sendMoneyGift(
                recipientName = recipientName,
                recipientUsername = recipientUsername,
                amountCents = cents,
                wrapStyle = wrapStyle,
                note = note,
                currentBalanceCents = acc.walletBalanceCents,
                conversationId = conversation?.id,
                senderUsername = acc.username,
                convMemberUids = conversation?.memberUids ?: emptyList(),
                isDiscoverableConv = conversation?.discoverableGroup ?: false
            ).onSuccess {
                if (wrapStyle == "red_envelope") triggerEggByCode("gift:red_envelope")
                if (wrapStyle == "coffee_treat") triggerEggByCode("gift:coffee_treat")
                _bannerMessage.value = "Sent $$amountDollars gift to $recipientName without leaving Whatmustard!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Gift failed"
            }
        }
    }

    fun topUpCredits() {
        val acc = currentAccount ?: return
        viewModelScope.launch {
            repository.topUpGiftCredits(acc.walletBalanceCents).onSuccess {
                _bannerMessage.value = "Added $25 Whatmustard Gift Credits"
            }
        }
    }

    fun postStory(caption: String, filterId: Int, backgroundId: Int, stickerText: String) {
        val acc = currentAccount ?: return
        viewModelScope.launch {
            repository.postStory(
                authorUsername = acc.username,
                caption = caption,
                filterId = filterId,
                backgroundId = backgroundId,
                stickerText = stickerText,
                avatarConfig = acc.avatarConfig
            ).onSuccess {
                triggerEggByCode("action:story")
                if (filterId == 299) triggerEggByCode("filter:299")
                if (backgroundId == 449) triggerEggByCode("bg:449")
                _bannerMessage.value = "Story posted with Filter #${filterId + 1}!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Story failed"
            }
        }
    }

    fun viewStory(storyId: String) {
        viewModelScope.launch {
            repository.incrementStoryView(storyId)
        }
    }

    fun createWatchRoom(title: String, youtubeUrlOrId: String, onCreated: (String) -> Unit = {}) {
        val username = currentAccount?.username ?: "mustard_host"
        viewModelScope.launch {
            repository.createWatchRoom(username, title, youtubeUrlOrId).onSuccess { roomId ->
                triggerEggByCode("action:watch_party")
                onCreated(roomId)
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to create watch party"
            }
        }
    }

    fun syncWatchRoomPlayback(roomId: String, playing: Boolean, positionSeconds: Long, newVideoId: String? = null) {
        viewModelScope.launch {
            repository.updateWatchRoomPlayback(roomId, playing, positionSeconds, newVideoId)
        }
    }

    fun triggerEggByCode(code: String) {
        val egg = EasterEggCatalog.byTriggerCode(code) ?: EasterEggCatalog.matchTrigger(code) ?: return
        unlockEgg(egg)
    }

    private fun unlockEgg(egg: EasterEggItem) {
        val acc = currentAccount ?: return
        if (egg.id in acc.discoveredEggs) return
        viewModelScope.launch {
            repository.unlockEasterEgg(egg.id, acc.discoveredEggs).onSuccess { newlyUnlocked ->
                if (newlyUnlocked) {
                    _unlockedEggBanner.value = egg
                }
            }
        }
    }

    private companion object {
        const val TAG = "WhatmustardVM"
    }
}
