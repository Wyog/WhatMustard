package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AvatarConfig
import com.example.data.model.Conversation
import com.example.data.model.FamilyMember
import com.example.data.model.FriendEntry
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.ui.components.AvatarCanvas
import com.example.ui.components.AvatarCustomizerPanel
import com.example.ui.components.UserCheckmarkBadge
import com.example.ui.theme.MustardGold
import com.example.ui.theme.SignalMint
import com.example.ui.theme.TangyCoral

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialAndFamilyScreen(
    account: UserAccount,
    publicProfilesState: UiState<List<PublicProfile>>,
    friendsState: UiState<List<FriendEntry>>,
    familyState: UiState<List<FamilyMember>>,
    discoverableGroupsState: UiState<List<Conversation>>,
    onAddFriendOrFollow: (PublicProfile, String) -> Unit,
    onAddManualFriend: (username: String, displayName: String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onAddFamilyMember: (relation: String, name: String, linkedUsername: String, note: String, avatar: AvatarConfig) -> Unit,
    onRemoveFamilyMember: (String) -> Unit,
    onStartChatWith: (title: String, convType: String, otherUid: String?) -> Unit,
    onJoinSchoolGroup: (Conversation) -> Unit,
    onCreateSchoolGroup: (title: String, schoolTag: String) -> Unit,
    onSendFamilyGift: (name: String, username: String, dollars: Int, wrap: String, note: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Family Tree", "Friends & Follow", "School Groups")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Circles & Bloodline", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Meet your bloodline, search @usernames, follow friends, and join School Groups",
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
            0 -> FamilyBloodlinePane(
                account = account,
                familyState = familyState,
                onAddMember = onAddFamilyMember,
                onRemoveMember = onRemoveFamilyMember,
                onStartFamilyChat = {
                    onStartChatWith("${account.displayName}'s Bloodline Chat", "family", null)
                },
                onSendGift = onSendFamilyGift
            )
            1 -> FriendsAndFollowPane(
                account = account,
                publicProfilesState = publicProfilesState,
                friendsState = friendsState,
                onAddFriendOrFollow = onAddFriendOrFollow,
                onAddManualFriend = onAddManualFriend,
                onRemoveFriend = onRemoveFriend,
                onStartDirectChat = { title, uid ->
                    onStartChatWith(title, "direct", uid)
                }
            )
            2 -> SchoolGroupsPane(
                currentUserId = account.userId,
                groupsState = discoverableGroupsState,
                onJoinGroup = onJoinSchoolGroup,
                onCreateGroup = onCreateSchoolGroup
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilyBloodlinePane(
    account: UserAccount,
    familyState: UiState<List<FamilyMember>>,
    onAddMember: (String, String, String, String, AvatarConfig) -> Unit,
    onRemoveMember: (String) -> Unit,
    onStartFamilyChat: () -> Unit,
    onSendGift: (String, String, Int, String, String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var presetRelation by remember { mutableStateOf("Mom") }
    var giftTarget by remember { mutableStateOf<FamilyMember?>(null) }
    val members = (familyState as? UiState.Success)?.data ?: emptyList()

    val grandparents = members.filter { it.relation in listOf("Grandma", "Grandpa") }
    val parents = members.filter { it.relation in listOf("Mom", "Dad") }
    val siblings = members.filter { it.relation in listOf("Sister", "Brother") }
    val extended = members.filter { it.relation in listOf("Aunt", "Uncle", "Cousin") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Diversity3, contentDescription = null)
                        Text("Meet All of Your Bloodline", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Add your Mom, Dad, Sister, Brother, Grandparents, and Cousins into a living tree.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Mom", "Dad", "Sister", "Brother").forEach { rel ->
                            OutlinedButton(
                                onClick = {
                                    presetRelation = rel
                                    showAddDialog = true
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("+ $rel")
                            }
                        }
                        Button(onClick = onStartFamilyChat) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Family Group Chat")
                        }
                    }
                }
            }
        }

        // Visual Tree Canvas
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val cx = size.width / 2f
                        drawLine(lineColor, Offset(cx, 30f), Offset(cx, size.height - 30f), strokeWidth = 5f)
                        if (parents.isNotEmpty()) {
                            drawLine(lineColor, Offset(cx * 0.45f, size.height * 0.34f), Offset(cx * 1.55f, size.height * 0.34f), strokeWidth = 4f)
                        }
                        if (siblings.isNotEmpty()) {
                            drawLine(lineColor, Offset(cx * 0.35f, size.height * 0.68f), Offset(cx * 1.65f, size.height * 0.68f), strokeWidth = 4f)
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BloodlineTierRow("Grandparents", grandparents)
                        BloodlineTierRow("Mom & Dad", parents)
                        // You + Siblings
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("You & Siblings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AvatarCanvas(config = account.avatarConfig, size = 54.dp, ringColor = MustardGold)
                                    Text("You (@${account.username})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                siblings.forEach { member ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AvatarCanvas(config = member.avatarConfig, size = 52.dp, ringColor = SignalMint)
                                        Text("${member.name} (${member.relation})", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        if (extended.isNotEmpty()) {
                            BloodlineTierRow("Aunt / Uncle / Cousins", extended)
                        }
                    }
                }
            }
        }

        if (members.isNotEmpty()) {
            item { Text("Bloodline Directory (${members.size})", style = MaterialTheme.typography.titleMedium) }
            items(members, key = { it.id }) { member ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarCanvas(config = member.avatarConfig, size = 48.dp, ringColor = TangyCoral)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${member.name} • ${member.relation}", style = MaterialTheme.typography.titleMedium)
                            val handle = if (member.linkedUsername.isNotBlank()) "@${member.linkedUsername}" else "Family Card"
                            Text("$handle ${if (member.note.isNotBlank()) "• ${member.note}" else ""}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { giftTarget = member }) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = "Send Gift", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onRemoveMember(member.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove")
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("add_family_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Family Member")
            }
        }
    }

    if (showAddDialog) {
        AddFamilyMemberDialog(
            initialRelation = presetRelation,
            onSave = { rel, name, user, note, avatar ->
                onAddMember(rel, name, user, note, avatar)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    giftTarget?.let { target ->
        MoneyGiftDialog(
            recipientName = "${target.name} (${target.relation})",
            walletBalanceCents = account.walletBalanceCents,
            onSend = { dollars, wrap, note ->
                onSendGift(target.name, target.linkedUsername.ifBlank { target.relation.lowercase() }, dollars, wrap, note)
                giftTarget = null
            },
            onDismiss = { giftTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BloodlineTierRow(title: String, members: List<FamilyMember>) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        if (members.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("None added yet", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                members.forEach { member ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarCanvas(config = member.avatarConfig, size = 48.dp, ringColor = MustardGold)
                        Text("${member.name} (${member.relation})", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFamilyMemberDialog(
    initialRelation: String,
    onSave: (String, String, String, String, AvatarConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var relation by remember { mutableStateOf(initialRelation) }
    var name by remember { mutableStateOf("") }
    var linkedUsername by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(AvatarConfig()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Family Bloodline") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Relation", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Mom", "Dad", "Sister", "Brother", "Grandma", "Grandpa", "Aunt", "Uncle", "Cousin").forEach { rel ->
                        FilterChip(
                            selected = relation == rel,
                            onClick = { relation = rel },
                            label = { Text(rel) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name (e.g. Mom, Sarah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = linkedUsername,
                    onValueChange = { linkedUsername = it.lowercase().take(24) },
                    label = { Text("Whatmustard @username (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Family note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                AvatarCustomizerPanel(config = avatar, onChange = { avatar = it })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(relation, name.ifBlank { relation }, linkedUsername, note, avatar) }
            ) {
                Text("Add $relation")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun FriendsAndFollowPane(
    account: UserAccount,
    publicProfilesState: UiState<List<PublicProfile>>,
    friendsState: UiState<List<FriendEntry>>,
    onAddFriendOrFollow: (PublicProfile, String) -> Unit,
    onAddManualFriend: (String, String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onStartDirectChat: (title: String, otherUid: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var manualUsername by remember { mutableStateOf("") }

    val profiles = (publicProfilesState as? UiState.Success)?.data ?: emptyList()
    val friends = (friendsState as? UiState.Success)?.data ?: emptyList()
    val filteredProfiles = remember(profiles, searchQuery) {
        profiles.filter {
            it.userId != account.userId &&
                (searchQuery.isBlank() || it.username.contains(searchQuery, ignoreCase = true) || it.displayName.contains(searchQuery, ignoreCase = true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search people by @username (no phone #)") },
                leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualUsername,
                        onValueChange = { manualUsername = it.lowercase().take(24) },
                        label = { Text("Quick-add @username") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (manualUsername.length >= 3) {
                                onAddManualFriend(manualUsername, "@$manualUsername")
                                manualUsername = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Friend")
                    }
                }
            }
        }

        if (friends.isNotEmpty()) {
            item { Text("Your Friends & Following (${friends.size})", style = MaterialTheme.typography.titleMedium) }
            items(friends, key = { it.id }) { friend ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.targetDisplayName, style = MaterialTheme.typography.titleMedium)
                            Text("@${friend.targetUsername} • ${friend.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = SignalMint)
                        }
                        IconButton(onClick = { onStartDirectChat(friend.targetDisplayName, friend.targetUid) }) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onRemoveFriend(friend.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove")
                        }
                    }
                }
            }
        }

        item { Text("Discover People (${filteredProfiles.size})", style = MaterialTheme.typography.titleMedium) }
        if (filteredProfiles.isEmpty()) {
            item {
                Text(
                    text = "Other Whatmustard users who join will appear here for instant @username follow & friend requests.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(filteredProfiles, key = { it.id }) { profile ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarCanvas(config = profile.avatarConfig, size = 48.dp, ringColor = MustardGold)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(profile.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                UserCheckmarkBadge(profile.badgeType)
                            }
                            Text("@${profile.username} • ${profile.followersCount} followers", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { onAddFriendOrFollow(profile, "following") }) {
                            Text("Follow")
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(onClick = { onAddFriendOrFollow(profile, "friend") }) {
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SchoolGroupsPane(
    currentUserId: String,
    groupsState: UiState<List<Conversation>>,
    onJoinGroup: (Conversation) -> Unit,
    onCreateGroup: (title: String, schoolTag: String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var schoolTag by remember { mutableStateOf("") }

    val groups = (groupsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.School, contentDescription = null)
                            Text("School Groups Hub", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Study halls, clubs, sports & class chats without giving out phone numbers.", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = { showCreate = true }) {
                        Text("Create")
                    }
                }
            }
        }

        if (groups.isEmpty()) {
            item {
                Text(
                    text = "No public School Groups yet. Tap Create to launch your class or club group!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(groups, key = { it.id }) { group ->
                val isMember = currentUserId in group.memberUids
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${group.schoolTag ?: "Campus Group"} • ${group.memberUids.size} members",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalMint
                            )
                        }
                        Button(onClick = { onJoinGroup(group) }) {
                            Text(if (isMember) "Open" else "Join")
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create School Group") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(60) },
                        label = { Text("Class or Club Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = schoolTag,
                        onValueChange = { schoolTag = it.take(40) },
                        label = { Text("School / Subject Tag (e.g. AP Bio)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroup(
                            title.ifBlank { "Study Hall" },
                            schoolTag.ifBlank { "Campus Club" }
                        )
                        showCreate = false
                    }
                ) {
                    Text("Create Group")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel") }
            }
        )
    }
}
