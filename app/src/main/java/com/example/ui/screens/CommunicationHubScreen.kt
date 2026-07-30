package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppLanguage
import com.example.ui.components.CommunicationLanguageHelper
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.NavyBlue
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationHubScreen(
    lang: AppLanguage,
    currentUserId: String = "user_1",
    currentUserName: String = "Mohammad Rahimi",
    currentUserRole: String = "Customer",
    chatRooms: List<ChatRoom>,
    chatMessagesMap: Map<String, List<ChatMessage>>,
    callLogs: List<CallLog>,
    notifications: List<AppNotification>,
    announcements: List<AppAnnouncement>,
    userPresenceList: List<UserOnlineStatus>,
    blockedUsers: List<String>,
    onSendMessage: (roomId: String, text: String, type: MessageType, attUrl: String?, attName: String?) -> Unit,
    onMakeCall: (peerId: String, peerName: String, peerRole: String, type: CallType, status: CallStatus, duration: Int) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onBlockUser: (userId: String) -> Unit,
    onReportUser: (userId: String, reason: String) -> Unit,
    onCreateGroupChat: (name: String, names: List<String>, roles: List<String>) -> Unit
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableStateOf(0) }
    var selectedRoomId by remember { mutableStateOf<String?>(chatRooms.firstOrNull()?.id) }

    // Active Call Overlay States
    var activeCallType by remember { mutableStateOf<CallType?>(null) }
    var activeCallPeerName by remember { mutableStateOf("") }
    var activeCallPeerRole by remember { mutableStateOf("") }
    var isCallMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(false) }
    var isVideoFrontCam by remember { mutableStateOf(true) }
    var isVideoEnabled by remember { mutableStateOf(true) }
    var callSeconds by remember { mutableStateOf(0) }

    // Dialog states
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showBlockReportDialog by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // Timer effect for active call
    LaunchedEffect(activeCallType) {
        if (activeCallType != null) {
            callSeconds = 0
            while (activeCallType != null) {
                delay(1000)
                callSeconds++
            }
        }
    }

    val selectedRoom = chatRooms.find { it.id == selectedRoomId } ?: chatRooms.firstOrNull()
    val roomMessages = (chatMessagesMap[selectedRoom?.id] ?: emptyList()).filter {
        searchQuery.isEmpty() || it.text.contains(searchQuery, ignoreCase = true)
    }

    val tabs = listOf(
        CommunicationLanguageHelper.getTranslation("tab_chats", lang),
        CommunicationLanguageHelper.getTranslation("tab_groups", lang),
        CommunicationLanguageHelper.getTranslation("tab_calls", lang),
        CommunicationLanguageHelper.getTranslation("tab_notifications", lang),
        CommunicationLanguageHelper.getTranslation("tab_announcements", lang)
    )

    val unreadNotifCount = notifications.count { !it.isRead }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar Title Card
            Surface(
                color = NavyBlue,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Forum,
                                contentDescription = null,
                                tint = IndustrialYellow,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = CommunicationLanguageHelper.getTranslation("comm_title", lang),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = { showCreateGroupDialog = true }) {
                            Icon(Icons.Default.GroupAdd, contentDescription = "New Group", tint = IndustrialYellow)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable Tab Row
                    ScrollableTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent,
                        contentColor = Color.White,
                        edgePadding = 0.dp
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(title, fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal)
                                        if (index == 3 && unreadNotifCount > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Badge(containerColor = IndustrialOrange) {
                                                Text("$unreadNotifCount", color = Color.White, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Tab Content Body
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTabIndex) {
                    0 -> ChatsTabContent(
                        lang = lang,
                        chatRooms = chatRooms.filter { !it.isGroup },
                        selectedRoom = selectedRoom,
                        messages = roomMessages,
                        searchQuery = searchQuery,
                        userPresenceList = userPresenceList,
                        onRoomSelect = { selectedRoomId = it.id },
                        onSearchChange = { searchQuery = it },
                        onSendMessage = { text, type, url, name ->
                            selectedRoom?.let { room ->
                                onSendMessage(room.id, text, type, url, name)
                            }
                        },
                        onOpenAttachment = { showAttachmentSheet = true },
                        onStartCall = { type ->
                            selectedRoom?.let { r ->
                                activeCallPeerName = r.name
                                activeCallPeerRole = r.participantRoles.lastOrNull() ?: "User"
                                activeCallType = type
                            }
                        },
                        onBlockReport = { showBlockReportDialog = selectedRoom?.participantIds?.lastOrNull() ?: "user_2" }
                    )
                    1 -> GroupsTabContent(
                        lang = lang,
                        groups = chatRooms.filter { it.isGroup },
                        onCreateGroup = { showCreateGroupDialog = true },
                        onSelectGroup = { group ->
                            selectedRoomId = group.id
                            selectedTabIndex = 0
                        }
                    )
                    2 -> CallsTabContent(
                        lang = lang,
                        callLogs = callLogs,
                        onCallPeer = { peerName, role, type ->
                            activeCallPeerName = peerName
                            activeCallPeerRole = role
                            activeCallType = type
                        }
                    )
                    3 -> NotificationsTabContent(
                        lang = lang,
                        notifications = notifications,
                        onMarkAllRead = onMarkNotificationsRead
                    )
                    4 -> AnnouncementsTabContent(
                        lang = lang,
                        announcements = announcements
                    )
                }
            }
        }

        // Voice/Video Call Overlay Screen
        activeCallType?.let { callType ->
            CallOverlayView(
                callType = callType,
                peerName = activeCallPeerName,
                peerRole = activeCallPeerRole,
                secondsElapsed = callSeconds,
                isMuted = isCallMuted,
                isSpeakerOn = isSpeakerOn,
                isVideoFront = isVideoFrontCam,
                isVideoEnabled = isVideoEnabled,
                onToggleMute = { isCallMuted = !isCallMuted },
                onToggleSpeaker = { isSpeakerOn = !isSpeakerOn },
                onFlipCamera = { isVideoFrontCam = !isVideoFrontCam },
                onToggleVideo = { isVideoEnabled = !isVideoEnabled },
                onEndCall = {
                    onMakeCall(
                        "peer_1",
                        activeCallPeerName,
                        activeCallPeerRole,
                        callType,
                        CallStatus.COMPLETED,
                        callSeconds
                    )
                    Toast.makeText(context, "Call ended (${callSeconds}s)", Toast.LENGTH_SHORT).show()
                    activeCallType = null
                }
            )
        }

        // Attachment Selector Sheet
        if (showAttachmentSheet) {
            AttachmentSelectorDialog(
                onDismiss = { showAttachmentSheet = false },
                onSelectType = { type, label ->
                    showAttachmentSheet = false
                    selectedRoom?.let { r ->
                        onSendMessage(r.id, label, type, "https://roadrent.app/files/sample", label)
                        Toast.makeText(context, "Sent $label attachment", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        // Create Group Dialog
        if (showCreateGroupDialog) {
            CreateGroupDialog(
                onDismiss = { showCreateGroupDialog = false },
                onCreate = { groupName, selectedMembers ->
                    showCreateGroupDialog = false
                    onCreateGroupChat(groupName, selectedMembers, selectedMembers.map { "Team Member" })
                    Toast.makeText(context, "Group '$groupName' created!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Block / Report Dialog
        showBlockReportDialog?.let { targetUser ->
            BlockReportDialog(
                userId = targetUser,
                onDismiss = { showBlockReportDialog = null },
                onBlock = {
                    onBlockUser(targetUser)
                    showBlockReportDialog = null
                    Toast.makeText(context, "User blocked", Toast.LENGTH_SHORT).show()
                },
                onReport = { reason ->
                    onReportUser(targetUser, reason)
                    showBlockReportDialog = null
                    Toast.makeText(context, "Abuse report submitted", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

// ==========================================
// 1. CHATS TAB CONTENT
// ==========================================
@Composable
fun ChatsTabContent(
    lang: AppLanguage,
    chatRooms: List<ChatRoom>,
    selectedRoom: ChatRoom?,
    messages: List<ChatMessage>,
    searchQuery: String,
    userPresenceList: List<UserOnlineStatus>,
    onRoomSelect: (ChatRoom) -> Unit,
    onSearchChange: (String) -> Unit,
    onSendMessage: (String, MessageType, String?, String?) -> Unit,
    onOpenAttachment: () -> Unit,
    onStartCall: (CallType) -> Unit,
    onBlockReport: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val peerPresence = userPresenceList.find { it.userName == selectedRoom?.name }

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Chat Room Selector Avatars
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    chatRooms.forEach { room ->
                        val isSelected = room.id == selectedRoom?.id
                        Card(
                            onClick = { onRoomSelect(room) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) IndustrialYellow.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, if (isSelected) IndustrialOrange else Color.Transparent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(NavyBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = room.name.take(1).uppercase(),
                                        color = IndustrialYellow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(room.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                    Text(room.lastMessageTimestamp, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Room Header Actions
            selectedRoom?.let { room ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(room.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (peerPresence?.presence == UserPresence.ONLINE) Color(0xFF2E7D32) else Color.Gray
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = peerPresence?.lastSeen ?: "Online",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onStartCall(CallType.VOICE) }) {
                                    Icon(Icons.Default.Phone, contentDescription = "Voice Call", tint = NavyBlue)
                                }
                                IconButton(onClick = { onStartCall(CallType.VIDEO) }) {
                                    Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = NavyBlue)
                                }
                                IconButton(onClick = onBlockReport) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                                }
                            }
                        }
                    }

                    // Message Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search messages...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        singleLine = true
                    )
                }
            }

            // Chat Messages Stream
            items(messages) { msg ->
                val isMe = msg.senderId == "user_1"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) NavyBlue else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (!isMe) {
                                Text(
                                    text = "${msg.senderName} (${msg.senderRole})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = IndustrialYellow
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                            }

                            // Render message payload by type
                            when (msg.type) {
                                MessageType.TEXT -> Text(
                                    msg.text,
                                    color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 13.sp
                                )
                                MessageType.IMAGE -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Image, contentDescription = null, tint = IndustrialYellow)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("[PHOTO] ${msg.text}", color = if (isMe) Color.White else Color.Black, fontSize = 12.sp)
                                    }
                                }
                                MessageType.DOCUMENT -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Description, contentDescription = null, tint = IndustrialOrange)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("[FILE] ${msg.text}", color = if (isMe) Color.White else Color.Black, fontSize = 12.sp)
                                    }
                                }
                                MessageType.VOICE -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.Green)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("🎤 Voice Message (0:14)", color = if (isMe) Color.White else Color.Black, fontSize = 12.sp)
                                    }
                                }
                                MessageType.LOCATION -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Red)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("📍 GPS Location Shared", color = if (isMe) Color.White else Color.Black, fontSize = 12.sp)
                                    }
                                }
                                else -> Text(msg.text, color = if (isMe) Color.White else Color.Black, fontSize = 13.sp)
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    msg.timestamp,
                                    fontSize = 9.sp,
                                    color = if (isMe) Color.LightGray else Color.Gray
                                )
                                if (isMe) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.DoneAll,
                                        contentDescription = "Read",
                                        tint = IndustrialYellow,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar
            item {
                Surface(
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onOpenAttachment) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = NavyBlue)
                        }
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text(CommunicationLanguageHelper.getTranslation("type_message", lang), fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            shape = RoundedCornerShape(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FloatingActionButton(
                            onClick = {
                                if (textInput.isNotBlank()) {
                                    onSendMessage(textInput, MessageType.TEXT, null, null)
                                    textInput = ""
                                }
                            },
                            containerColor = NavyBlue,
                            contentColor = IndustrialYellow,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. GROUPS TAB CONTENT
// ==========================================
@Composable
fun GroupsTabContent(
    lang: AppLanguage,
    groups: List<ChatRoom>,
    onCreateGroup: () -> Unit,
    onSelectGroup: (ChatRoom) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Button(
                onClick = onCreateGroup,
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue, contentColor = IndustrialYellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.GroupAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Project / Fleet Group", fontWeight = FontWeight.Bold)
            }
        }

        items(groups) { group ->
            Card(
                onClick = { onSelectGroup(group) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(IndustrialOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(group.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Members: ${group.participantNames.joinToString(", ")}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text("Latest: ${group.lastMessageText}", fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. CALLS TAB CONTENT
// ==========================================
@Composable
fun CallsTabContent(
    lang: AppLanguage,
    callLogs: List<CallLog>,
    onCallPeer: (name: String, role: String, type: CallType) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Recent Call History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue)
        }

        items(callLogs) { log ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (log.status == CallStatus.MISSED) Color(0xFFD32F2F).copy(alpha = 0.1f) else Color(0xFF2E7D32).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (log.status) {
                                    CallStatus.MISSED -> Icons.Default.CallMissed
                                    CallStatus.OUTGOING -> Icons.Default.CallMade
                                    else -> Icons.Default.CallReceived
                                },
                                contentDescription = null,
                                tint = if (log.status == CallStatus.MISSED) Color.Red else Color(0xFF2E7D32)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(log.peerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("${log.peerRole} • ${log.timestamp}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (log.durationSeconds > 0) "Duration: ${log.durationSeconds}s" else "Missed Call",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (log.status == CallStatus.MISSED) Color.Red else Color.Gray
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = { onCallPeer(log.peerName, log.peerRole, CallType.VOICE) }) {
                            Icon(Icons.Default.Phone, contentDescription = "Voice Call", tint = NavyBlue)
                        }
                        IconButton(onClick = { onCallPeer(log.peerName, log.peerRole, CallType.VIDEO) }) {
                            Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = NavyBlue)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. NOTIFICATIONS TAB CONTENT
// ==========================================
@Composable
fun NotificationsTabContent(
    lang: AppLanguage,
    notifications: List<AppNotification>,
    onMarkAllRead: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("System Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue)
                TextButton(onClick = onMarkAllRead) {
                    Text(CommunicationLanguageHelper.getTranslation("mark_all_read", lang), fontSize = 11.sp, color = IndustrialOrange)
                }
            }
        }

        items(notifications) { notif ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (!notif.isRead) IndustrialYellow.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = when (notif.category) {
                            NotificationCategory.BOOKING_APPROVED -> Icons.Default.CheckCircle
                            NotificationCategory.PAYMENT_RECEIVED -> Icons.Default.Payments
                            NotificationCategory.MAINTENANCE_REMINDER -> Icons.Default.Build
                            else -> Icons.Default.Notifications
                        },
                        contentDescription = null,
                        tint = IndustrialOrange,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(notif.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text(notif.timestamp, fontSize = 10.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(notif.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. ANNOUNCEMENTS TAB CONTENT
// ==========================================
@Composable
fun AnnouncementsTabContent(
    lang: AppLanguage,
    announcements: List<AppAnnouncement>
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Official RoadRent Announcements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue)
        }

        items(announcements) { ann ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (ann.isEmergency) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (ann.isEmergency) Color.Red else Color.LightGray)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = if (ann.isEmergency) Color.Red else NavyBlue) {
                            Text(ann.category, color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp))
                        }
                        Text(ann.timestamp, fontSize = 10.sp, color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(ann.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = NavyBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(ann.content, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Published by: ${ann.author}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                }
            }
        }
    }
}

// ==========================================
// CALL OVERLAY SCREEN (VOICE / VIDEO)
// ==========================================
@Composable
fun CallOverlayView(
    callType: CallType,
    peerName: String,
    peerRole: String,
    secondsElapsed: Int,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isVideoFront: Boolean,
    isVideoEnabled: Boolean,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onFlipCamera: () -> Unit,
    onToggleVideo: () -> Unit,
    onEndCall: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Call Info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(30.dp))
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(IndustrialOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = peerName.take(1).uppercase(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(peerName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                Text(peerRole, fontSize = 14.sp, color = IndustrialYellow)
                Spacer(modifier = Modifier.height(8.dp))
                val mins = secondsElapsed / 60
                val secs = secondsElapsed % 60
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    fontSize = 16.sp,
                    color = Color.LightGray
                )
            }

            // Video PIP Preview Box if Video Call
            if (callType == CallType.VIDEO && isVideoEnabled) {
                Card(
                    modifier = Modifier
                        .size(width = 160.dp, height = 220.dp)
                        .border(2.dp, IndustrialYellow, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVideoFront) "Front Cam HD" else "Rear Cam HD",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom Call Action Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = if (isMuted) Color.Red else Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onToggleSpeaker) {
                    Icon(
                        imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                        contentDescription = "Speaker",
                        tint = if (isSpeakerOn) IndustrialYellow else Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                if (callType == CallType.VIDEO) {
                    IconButton(onClick = onFlipCamera) {
                        Icon(
                            Icons.Default.Cameraswitch,
                            contentDescription = "Flip Camera",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    IconButton(onClick = onToggleVideo) {
                        Icon(
                            imageVector = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = "Video",
                            tint = if (isVideoEnabled) Color.Green else Color.Red,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                FloatingActionButton(
                    onClick = onEndCall,
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End Call")
                }
            }
        }
    }
}

// ==========================================
// ATTACHMENT SELECTOR DIALOG
// ==========================================
@Composable
fun AttachmentSelectorDialog(
    onDismiss: () -> Unit,
    onSelectType: (MessageType, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Attachment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    IconButton(onClick = { onSelectType(MessageType.IMAGE, "Site Photo.jpg") }) {
                        Icon(Icons.Default.Image, contentDescription = "Image", tint = IndustrialOrange)
                    }
                    IconButton(onClick = { onSelectType(MessageType.VIDEO, "Machinery Inspection.mp4") }) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video", tint = NavyBlue)
                    }
                    IconButton(onClick = { onSelectType(MessageType.DOCUMENT, "Rental Agreement.pdf") }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Red)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    IconButton(onClick = { onSelectType(MessageType.VOICE, "Audio Note.m4a") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice", tint = Color(0xFF2E7D32))
                    }
                    IconButton(onClick = { onSelectType(MessageType.LOCATION, "Site Alpha Location") }) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = Color.Red)
                    }
                    IconButton(onClick = { onSelectType(MessageType.CONTACT, "Site Supervisor Contact") }) {
                        Icon(Icons.Default.ContactPage, contentDescription = "Contact", tint = IndustrialYellow)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ==========================================
// CREATE GROUP DIALOG
// ==========================================
@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>) -> Unit
) {
    var groupName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Project / Team Group", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Default Members: Mohammad Rahimi, RoadRent Partner, Site Operator", fontSize = 11.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (groupName.isNotBlank()) {
                        onCreate(groupName, listOf("Mohammad Rahimi", "RoadRent Partner", "Site Operator"))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ==========================================
// BLOCK / REPORT DIALOG
// ==========================================
@Composable
fun BlockReportDialog(
    userId: String,
    onDismiss: () -> Unit,
    onBlock: () -> Unit,
    onReport: (reason: String) -> Unit
) {
    var reportReason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("User Safety & Moderation", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("You can block this user or submit an abuse report to RoadRent HQ.", fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Reason for Report (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row {
                Button(onClick = onBlock, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Block User")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onReport(reportReason.ifBlank { "Unspecified violation" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue)
                ) {
                    Text("Report")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
