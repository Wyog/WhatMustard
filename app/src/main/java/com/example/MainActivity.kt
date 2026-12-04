package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.WhatmustardRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.model.UiState
import com.example.ui.screens.ArcadeAndExtrasScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.ChatsHomeTab
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProfileAndPrivacyScreen
import com.example.ui.screens.SocialAndFamilyScreen
import com.example.ui.screens.WatchTogetherScreen
import com.example.ui.theme.MustardGold
import com.example.ui.theme.WhatmustardTheme
import com.example.ui.viewmodel.WhatmustardViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhatmustardTheme {
                WhatmustardAppRoot()
            }
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navTabs = listOf(
    NavTab("Chats", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    NavTab("Circles", Icons.Filled.Diversity3, Icons.Outlined.Diversity3),
    NavTab("Watch", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircleOutline),
    NavTab("Arcade", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    NavTab("Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

@Composable
fun WhatmustardAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedWhatmustardApp(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedWhatmustardApp(currentUserId: String) {
    val vm: WhatmustardViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                WhatmustardViewModel(WhatmustardRepository(db), currentUserId)
            }
        }
    )

    val accountState by vm.accountState.collectAsStateWithLifecycle()
    val publicProfilesState by vm.publicProfilesState.collectAsStateWithLifecycle()
    val friendsState by vm.friendsState.collectAsStateWithLifecycle()
    val familyState by vm.familyState.collectAsStateWithLifecycle()
    val giftsState by vm.giftsState.collectAsStateWithLifecycle()
    val conversationsState by vm.conversationsState.collectAsStateWithLifecycle()
    val discoverableGroupsState by vm.discoverableGroupsState.collectAsStateWithLifecycle()
    val storiesState by vm.storiesState.collectAsStateWithLifecycle()
    val watchRoomsState by vm.watchRoomsState.collectAsStateWithLifecycle()
    val activeConversation by vm.activeConversation.collectAsStateWithLifecycle()
    val activeMessagesState by vm.activeMessagesState.collectAsStateWithLifecycle()
    val bannerMessage by vm.bannerMessage.collectAsStateWithLifecycle()
    val unlockedEgg by vm.unlockedEggBanner.collectAsStateWithLifecycle()
    val pinUnlocked by vm.pinUnlocked.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    when (val accState = accountState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Error loading profile: ${accState.message}", color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            val account = accState.data
            if (account == null) {
                OnboardingScreen(
                    onCreateProfile = { username, displayName, pin, avatar, bridges, starterGroup ->
                        vm.createProfile(username, displayName, pin, avatar, bridges, starterGroup)
                    }
                )
                return
            }
            if (!pinUnlocked) {
                PinLockScreen(
                    username = account.username,
                    onUnlock = { vm.unlockWithPin(it) }
                )
                return
            }

            var selectedTab by remember { mutableIntStateOf(0) }

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    val openConv = activeConversation
                    if (openConv == null) {
                        BoxWithConstraints {
                            if (maxWidth < 600.dp) {
                                NavigationBar {
                                    navTabs.forEachIndexed { idx, tab ->
                                        NavigationBarItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selectedTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_tab_${tab.label.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val useRail = maxWidth >= 600.dp && activeConversation == null
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                navTabs.forEachIndexed { idx, tab ->
                                    NavigationRailItem(
                                        selected = selectedTab == idx,
                                        onClick = { selectedTab = idx },
                                        icon = {
                                            Icon(
                                                imageVector = if (selectedTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            val openConv = activeConversation
                            if (openConv != null) {
                                ChatThreadScreen(
                                    account = account,
                                    conversation = openConv,
                                    messagesState = activeMessagesState,
                                    onBack = { vm.closeConversation() },
                                    onSendMessage = { text, type, filterId, gameData ->
                                        vm.sendMessage(openConv, text, type, filterId, gameData)
                                    },
                                    onMarkRead = { ids -> vm.markMessagesRead(openConv.id, ids) },
                                    onChangeBackground = { bgId -> vm.setConversationBackground(openConv.id, bgId) },
                                    onSendGift = { dollars, wrap, note ->
                                        vm.sendMoneyGift(
                                            recipientName = openConv.title,
                                            recipientUsername = openConv.title.lowercase().replace(" ", "_"),
                                            amountDollars = dollars,
                                            wrapStyle = wrap,
                                            note = note,
                                            conversation = openConv
                                        )
                                    },
                                    onOpenArcade = {
                                        vm.closeConversation()
                                        selectedTab = 3
                                    },
                                    onOpenWatchTogether = {
                                        vm.closeConversation()
                                        selectedTab = 2
                                    },
                                    onTriggerShhEgg = {
                                        vm.triggerEggByCode("/shh")
                                    }
                                )
                            } else {
                                when (selectedTab) {
                                    0 -> ChatsHomeTab(
                                        account = account,
                                        conversationsState = conversationsState,
                                        storiesState = storiesState,
                                        onOpenConversation = { vm.openConversation(it) },
                                        onCreateConversation = { title, type, net, tag, disc ->
                                            vm.startConversation(title, type, net, tag, emptyList(), disc)
                                        },
                                        onPostStory = { cap, fid, bid, sticker ->
                                            vm.postStory(cap, fid, bid, sticker)
                                        },
                                        onViewStory = { vm.viewStory(it) },
                                        onLogoSecretTap = { vm.triggerEggByCode("tap:logo7") },
                                        onJumpToTab = { selectedTab = it },
                                        onLockVault = { vm.lockWithPin() },
                                        onOpenPrivacyAudit = {
                                            vm.triggerEggByCode("action:privacy")
                                            selectedTab = 4
                                        },
                                        onShareCityCheckIn = { city ->
                                            vm.showBanner("Hangout Map pin updated to $city (No GPS shared!)")
                                        }
                                    )
                                    1 -> SocialAndFamilyScreen(
                                        account = account,
                                        publicProfilesState = publicProfilesState,
                                        friendsState = friendsState,
                                        familyState = familyState,
                                        discoverableGroupsState = discoverableGroupsState,
                                        onAddFriendOrFollow = { profile, status -> vm.addFriendOrFollow(profile, status) },
                                        onAddManualFriend = { user, disp -> vm.addManualFriend(user, disp) },
                                        onRemoveFriend = { vm.removeFriend(it) },
                                        onAddFamilyMember = { rel, name, user, note, avatar ->
                                            vm.addFamilyMember(rel, name, user, note, avatar)
                                        },
                                        onRemoveFamilyMember = { vm.removeFamilyMember(it) },
                                        onStartChatWith = { title, type, uid ->
                                            vm.startConversation(
                                                title = title,
                                                convType = type,
                                                network = "whatmustard",
                                                otherUids = if (uid != null && !uid.startsWith("ext_")) listOf(uid) else emptyList()
                                            )
                                        },
                                        onJoinSchoolGroup = { vm.joinSchoolGroup(it) },
                                        onCreateSchoolGroup = { title, tag ->
                                            vm.startConversation(title, "school", "whatmustard", tag, emptyList(), true)
                                        },
                                        onSendFamilyGift = { name, user, dollars, wrap, note ->
                                            vm.sendMoneyGift(name, user, dollars, wrap, note)
                                        }
                                    )
                                    2 -> WatchTogetherScreen(
                                        roomsState = watchRoomsState,
                                        onCreateRoom = { title, url -> vm.createWatchRoom(title, url) },
                                        onSyncPlayback = { id, play, pos, vid -> vm.syncWatchRoomPlayback(id, play, pos, vid) }
                                    )
                                    3 -> ArcadeAndExtrasScreen(
                                        account = account,
                                        conversations = (conversationsState as? UiState.Success)?.data ?: emptyList(),
                                        giftsState = giftsState,
                                        onTriggerEgg = { vm.triggerEggByCode(it) },
                                        onSendGift = { name, user, dollars, wrap, note ->
                                            vm.sendMoneyGift(name, user, dollars, wrap, note)
                                        },
                                        onShareShopItemToChat = { conv, item, variant ->
                                            val suffix = if (variant != null) " ($variant)" else ""
                                            vm.sendMessage(
                                                conv,
                                                "Shop Together: ${item.name}$suffix — ${item.displayPrice} (${item.yuanPrice})",
                                                "shop_item",
                                                null,
                                                "shop:${item.id}"
                                            )
                                            vm.openConversation(conv)
                                        },
                                        onTopUpCredits = { vm.topUpCredits() }
                                    )
                                    else -> ProfileAndPrivacyScreen(
                                        account = account,
                                        onSaveAvatarProfile = { name, bio, avatar -> vm.updateProfile(name, bio, avatar) },
                                        onSelectGlobalBackground = { vm.setGlobalBackground(it) },
                                        onToggleBridge = { vm.toggleNetworkBridge(it) },
                                        onStartBridgeChat = { title, net ->
                                            vm.startConversation(title, "bridge", net)
                                        },
                                        onSetDisappearingHours = { vm.setDisappearingHours(it) },
                                        onLockWithPin = { vm.lockWithPin() },
                                        onTriggerEgg = { vm.triggerEggByCode(it) }
                                    )
                                }
                            }

                            // Celebratory Easter Egg Unlocked Banner
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(14.dp)
                            ) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = unlockedEgg != null,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                unlockedEgg?.let { egg ->
                                    Surface(
                                        color = MustardGold,
                                        shape = RoundedCornerShape(18.dp),
                                        shadowElevation = 6.dp
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Default.Egg, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                                Text("Easter Egg #${egg.number}: ${egg.title}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                                                Text(egg.celebrationText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
                                            }
                                            TextButton(onClick = { vm.dismissEggBanner() }) {
                                                Text("Nice!", color = MaterialTheme.colorScheme.onPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
