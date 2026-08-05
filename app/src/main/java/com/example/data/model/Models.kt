package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
  @PrimaryKey val id: String = "",
  val name: String = "",
  val username: String = "",
  val email: String = "",
  val avatarUrl: String = "",
  val status: String = "Hey there! I am using Messenger.",
  val starsBalance: Int = 150,
  val starCount: Int = 150,
  val isOnline: Boolean = true,
  val lastSeen: Long = System.currentTimeMillis(),
  val isAdmin: Boolean = false,
  val isBlocked: Boolean = false,
  val role: String = "User"
)

@Entity(tableName = "messages")
data class Message(
  @PrimaryKey val id: String = "",
  val chatId: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val text: String = "",
  val timestamp: Long = System.currentTimeMillis(),
  val status: String = "sent", // "sent", "delivered", "read"
  val mediaType: String = "text", // "text", "image", "video", "document", "voice", "stars_gift"
  val mediaUrl: String? = null,
  val mediaName: String? = null,
  val mediaSize: String? = null,
  val starsAmount: Int = 0
)

@Entity(tableName = "chats")
data class Chat(
  @PrimaryKey val id: String = "",
  val participantIds: List<String> = emptyList(),
  val participantNames: List<String> = emptyList(),
  val participantUsernames: List<String> = emptyList(),
  val participantAvatars: List<String> = emptyList(),
  val lastMessageText: String = "",
  val lastMessageTime: Long = System.currentTimeMillis(),
  val unreadCount: Int = 0,
  val isTypingMap: Map<String, Boolean> = emptyMap()
) {
  fun getOtherParticipantName(currentUserId: String): String {
    val index = participantIds.indexOfFirst { it != currentUserId }
    return if (index >= 0 && index < participantNames.size) participantNames[index] else "User"
  }

  fun getOtherParticipantUsername(currentUserId: String): String {
    val index = participantIds.indexOfFirst { it != currentUserId }
    return if (index >= 0 && index < participantUsernames.size) participantUsernames[index] else "user"
  }

  fun getOtherParticipantAvatar(currentUserId: String): String {
    val index = participantIds.indexOfFirst { it != currentUserId }
    return if (index >= 0 && index < participantAvatars.size) participantAvatars[index] else ""
  }

  fun getOtherParticipantId(currentUserId: String): String {
    return participantIds.firstOrNull { it != currentUserId } ?: ""
  }
}

data class CallSession(
  val id: String = "",
  val callerId: String = "",
  val callerName: String = "",
  val callerAvatar: String = "",
  val receiverId: String = "",
  val receiverName: String = "",
  val receiverAvatar: String = "",
  val isVideoCall: Boolean = false,
  val status: String = "calling", // "calling", "connected", "ended", "rejected"
  val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "star_transactions")
data class StarTransaction(
  @PrimaryKey val id: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val receiverId: String = "",
  val receiverName: String = "",
  val amount: Int = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val note: String = ""
)

enum class MessageStatusType {
  SENT, DELIVERED, READ
}

enum class MediaType {
  TEXT, IMAGE, VIDEO, DOCUMENT, VOICE, STARS_GIFT
}
