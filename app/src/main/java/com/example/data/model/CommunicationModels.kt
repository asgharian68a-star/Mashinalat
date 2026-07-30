package com.example.data.model

import com.example.ui.components.AppLanguage

enum class MessageType {
    TEXT, IMAGE, VIDEO, DOCUMENT, VOICE, LOCATION, CONTACT
}

enum class MessageDeliveryStatus {
    SENT, DELIVERED, READ
}

enum class CallType {
    VOICE, VIDEO
}

enum class CallStatus {
    INCOMING, OUTGOING, MISSED, COMPLETED, REJECTED
}

enum class UserPresence {
    ONLINE, OFFLINE, BUSY, AWAY
}

enum class NotificationCategory {
    NEW_MESSAGE, NEW_BOOKING, BOOKING_APPROVED, BOOKING_REJECTED, PAYMENT_RECEIVED,
    NEW_PROJECT, NEW_JOB_OFFER, MAINTENANCE_REMINDER, MACHINE_APPROVAL, WORKER_APPROVAL,
    ADMIN_ANNOUNCEMENT, SYSTEM_UPDATE
}

data class UserOnlineStatus(
    val userId: String,
    val userName: String,
    val presence: UserPresence = UserPresence.ONLINE,
    val lastSeen: String = "Just now"
)

data class ChatMessage(
    val id: String,
    val chatRoomId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val type: MessageType = MessageType.TEXT,
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val timestamp: String,
    val status: MessageDeliveryStatus = MessageDeliveryStatus.READ,
    val isPinned: Boolean = false,
    val locationLat: Double? = null,
    val locationLng: Double? = null
)

data class ChatRoom(
    val id: String,
    val name: String,
    val isGroup: Boolean = false,
    val participantIds: List<String>,
    val participantNames: List<String>,
    val participantRoles: List<String>,
    val lastMessageText: String,
    val lastMessageTimestamp: String,
    val unreadCount: Int = 0,
    val groupAvatarUrl: String? = null,
    val isArchived: Boolean = false,
    val isPinned: Boolean = false
)

data class CallLog(
    val id: String,
    val peerId: String,
    val peerName: String,
    val peerRole: String,
    val type: CallType,
    val status: CallStatus,
    val durationSeconds: Int,
    val timestamp: String
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val category: NotificationCategory,
    val timestamp: String,
    val isRead: Boolean = false,
    val targetScreen: String? = null
)

data class AppAnnouncement(
    val id: String,
    val title: String,
    val content: String,
    val author: String = "RoadRent Admin",
    val category: String, // "NEWS", "MAINTENANCE_ALERT", "EMERGENCY", "COMPANY_UPDATE"
    val timestamp: String,
    val isEmergency: Boolean = false
)
