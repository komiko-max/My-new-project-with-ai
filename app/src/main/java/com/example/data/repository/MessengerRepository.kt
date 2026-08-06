package com.example.data.repository

import com.example.data.model.CallSession
import com.example.data.model.Chat
import com.example.data.model.Message
import com.example.data.model.StarTransaction
import com.example.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

import com.example.data.util.FirebaseUserLoader

class MessengerRepository {

  // Current logged in user
  private val _currentUser = MutableStateFlow<User?>(null)
  val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

  // Theme preference: true for Dark, false for Light
  private val _isDarkMode = MutableStateFlow(true)
  val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

  // Database of all users (for search and discovery)
  private val _allUsers = MutableStateFlow<List<User>>(emptyList())
  val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

  // Active user chats
  private val _chats = MutableStateFlow<List<Chat>>(emptyList())
  val chats: StateFlow<List<Chat>> = _chats.asStateFlow()

  // Messages map (chatId -> list of messages)
  private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
  val messages: StateFlow<Map<String, List<Message>>> = _messages.asStateFlow()

  // Star transactions log
  private val _starTransactions = MutableStateFlow<List<StarTransaction>>(emptyList())
  val starTransactions: StateFlow<List<StarTransaction>> = _starTransactions.asStateFlow()

  val firestoreUserRepository = FirestoreUserRepository()

  // Active Call Session (null if no ongoing call)
  private val _activeCall = MutableStateFlow<CallSession?>(null)
  val activeCall: StateFlow<CallSession?> = _activeCall.asStateFlow()

  init {
    seedInitialData()
  }

  private fun seedInitialData() {
    val firebaseUsers = FirebaseUserLoader.parseUsers()
    _allUsers.value = firebaseUsers
    _currentUser.value = null
    _chats.value = emptyList()
    _messages.value = emptyMap()
  }

  // AUTH ACTIONS
  fun login(email: String, password: String): Boolean {
    val existing = _allUsers.value.find { it.email.equals(email, ignoreCase = true) }
    if (existing?.isBlocked == true) {
      return false
    }

    val user = existing ?: User(
      id = "user_" + UUID.randomUUID().toString().take(6),
      name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
      username = email.substringBefore("@").lowercase(),
      email = email,
      avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
      starsBalance = 250,
      isOnline = true,
      isAdmin = false,
      isBlocked = false,
      role = "User"
    )

    if (existing == null) {
      _allUsers.value = _allUsers.value + user
    }

    _currentUser.value = user
    return true
  }

  fun register(name: String, username: String, email: String, password: String): Boolean {
    val newUser = User(
      id = "user_" + UUID.randomUUID().toString().take(6),
      name = name,
      username = username.removePrefix("@").lowercase(),
      email = email,
      avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
      starsBalance = 300,
      isOnline = true,
      isAdmin = false,
      isBlocked = false,
      role = "User"
    )
    _allUsers.value = _allUsers.value + newUser
    _currentUser.value = newUser
    return true
  }

  fun loginWithGoogle(
    email: String = "user@gmail.com",
    name: String = "Пользователь Google"
  ): Boolean {
    val existing = _allUsers.value.find { it.email.equals(email, ignoreCase = true) }
    if (existing?.isBlocked == true) {
      return false
    }

    val cleanUsername = email.substringBefore("@").lowercase().ifEmpty { "user" }
    val googleUser = existing ?: User(
      id = "user_google_" + UUID.randomUUID().toString().take(4),
      name = name.ifEmpty { "Google User" },
      username = cleanUsername,
      email = email,
      avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
      starsBalance = 500,
      isOnline = true,
      isAdmin = false,
      isBlocked = false,
      role = "User"
    )

    if (existing == null) {
      _allUsers.value = _allUsers.value + googleUser
    }
    _currentUser.value = googleUser
    return true
  }

  fun toggleBlockUser(targetUserId: String) {
    _allUsers.value = _allUsers.value.map { u ->
      if (u.id == targetUserId) {
        val updated = u.copy(isBlocked = !u.isBlocked, role = if (!u.isBlocked) "Blocked" else "User")
        CoroutineScope(Dispatchers.IO).launch {
          firestoreUserRepository.updateUserAdminAndBlockStatus(updated.id, updated.isAdmin, updated.isBlocked, updated.starCount)
        }
        updated
      } else u
    }
  }

  fun toggleAdminUser(targetUserId: String) {
    _allUsers.value = _allUsers.value.map { u ->
      if (u.id == targetUserId) {
        val updated = u.copy(isAdmin = !u.isAdmin, role = if (!u.isAdmin) "Administrator" else "User")
        CoroutineScope(Dispatchers.IO).launch {
          firestoreUserRepository.updateUserAdminAndBlockStatus(updated.id, updated.isAdmin, updated.isBlocked, updated.starCount)
        }
        updated
      } else u
    }
  }

  fun addStarsToUser(targetUserId: String, amount: Int) {
    _allUsers.value = _allUsers.value.map { u ->
      if (u.id == targetUserId) {
        val newBalance = u.starsBalance + amount
        val updated = u.copy(starsBalance = newBalance, starCount = newBalance)
        CoroutineScope(Dispatchers.IO).launch {
          firestoreUserRepository.updateUserAdminAndBlockStatus(updated.id, updated.isAdmin, updated.isBlocked, updated.starCount)
        }
        updated
      } else u
    }
  }

  fun logout() {
    _currentUser.value = null
  }

  fun updateProfile(name: String, username: String, status: String, avatarUrl: String) {
    val me = _currentUser.value ?: return
    val updated = me.copy(
      name = name,
      username = username.removePrefix("@").lowercase(),
      status = status,
      avatarUrl = avatarUrl.ifEmpty { me.avatarUrl }
    )
    _currentUser.value = updated
    _allUsers.value = _allUsers.value.map { if (it.id == me.id) updated else it }
  }

  fun toggleTheme() {
    _isDarkMode.value = !_isDarkMode.value
  }

  // USER SEARCH
  fun searchUsers(query: String): List<User> {
    val currentId = _currentUser.value?.id ?: ""
    val q = query.trim().lowercase().removePrefix("@")
    if (q.isEmpty()) return emptyList()

    return _allUsers.value.filter { user ->
      user.id != currentId && (
          user.username.lowercase().contains(q) ||
              user.email.lowercase().contains(q) ||
              user.name.lowercase().contains(q)
          )
    }
  }

  // CHAT CREATION & RETRIEVAL
  fun startOrCreateChat(targetUser: User): Chat {
    val me = _currentUser.value ?: return Chat()
    val existingChat = _chats.value.find { chat ->
      chat.participantIds.contains(me.id) && chat.participantIds.contains(targetUser.id)
    }

    if (existingChat != null) {
      return existingChat
    }

    val newChat = Chat(
      id = "chat_" + UUID.randomUUID().toString().take(8),
      participantIds = listOf(me.id, targetUser.id),
      participantNames = listOf(me.name, targetUser.name),
      participantUsernames = listOf(me.username, targetUser.username),
      participantAvatars = listOf(me.avatarUrl, targetUser.avatarUrl),
      lastMessageText = "Chat created",
      lastMessageTime = System.currentTimeMillis(),
      unreadCount = 0
    )

    _chats.value = listOf(newChat) + _chats.value
    _messages.value = _messages.value + (newChat.id to emptyList())
    return newChat
  }

  // MESSAGING ACTIONS
  fun sendMessage(
    chatId: String,
    text: String,
    mediaType: String = "text",
    mediaUrl: String? = null,
    mediaName: String? = null,
    mediaSize: String? = null,
    starsAmount: Int = 0
  ) {
    val me = _currentUser.value ?: return
    val newMessage = Message(
      id = "msg_" + UUID.randomUUID().toString().take(8),
      chatId = chatId,
      senderId = me.id,
      senderName = me.name,
      text = text,
      timestamp = System.currentTimeMillis(),
      status = "sent",
      mediaType = mediaType,
      mediaUrl = mediaUrl,
      mediaName = mediaName,
      mediaSize = mediaSize,
      starsAmount = starsAmount
    )

    val currentList = _messages.value[chatId] ?: emptyList()
    val updatedList = currentList + newMessage
    _messages.value = _messages.value + (chatId to updatedList)

    // Update last message in Chat
    val displaySummary = when (mediaType) {
      "image" -> "📷 Photo"
      "video" -> "🎥 Video"
      "document" -> "📄 " + (mediaName ?: "Document")
      "voice" -> "🎙️ Voice message"
      "stars_gift" -> "⭐ Gifted $starsAmount Stars"
      else -> text
    }

    _chats.value = _chats.value.map { chat ->
      if (chat.id == chatId) {
        chat.copy(
          lastMessageText = displaySummary,
          lastMessageTime = newMessage.timestamp
        )
      } else chat
    }
  }

  // GIFT STARS
  fun sendStarsGift(chatId: String, recipientId: String, recipientName: String, amount: Int): Boolean {
    val me = _currentUser.value ?: return false
    if (me.starsBalance < amount) return false

    // Deduct stars from currentUser
    val updatedMe = me.copy(starsBalance = me.starsBalance - amount)
    _currentUser.value = updatedMe

    // Update all users list
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == me.id) updatedMe
      else if (user.id == recipientId) user.copy(starsBalance = user.starsBalance + amount)
      else user
    }

    // Log transaction
    val transaction = StarTransaction(
      id = "txn_" + UUID.randomUUID().toString().take(8),
      senderId = me.id,
      senderName = me.name,
      receiverId = recipientId,
      receiverName = recipientName,
      amount = amount,
      timestamp = System.currentTimeMillis(),
      note = "Gifted in chat"
    )
    _starTransactions.value = listOf(transaction) + _starTransactions.value

    // Send chat message
    sendMessage(
      chatId = chatId,
      text = "Gifted $amount Stars to $recipientName! ✨",
      mediaType = "stars_gift",
      starsAmount = amount
    )

    return true
  }

  fun topUpStars(amount: Int) {
    val me = _currentUser.value ?: return
    val updated = me.copy(starsBalance = me.starsBalance + amount)
    _currentUser.value = updated
    _allUsers.value = _allUsers.value.map { if (it.id == me.id) updated else it }
  }

  // CALL SIGNALING
  fun startCall(targetUser: User, isVideo: Boolean) {
    val me = _currentUser.value ?: return
    val call = CallSession(
      id = "call_" + UUID.randomUUID().toString().take(6),
      callerId = me.id,
      callerName = me.name,
      callerAvatar = me.avatarUrl,
      receiverId = targetUser.id,
      receiverName = targetUser.name,
      receiverAvatar = targetUser.avatarUrl,
      isVideoCall = isVideo,
      status = "calling",
      timestamp = System.currentTimeMillis()
    )
    _activeCall.value = call
  }

  fun endCall() {
    _activeCall.value = null
  }

  fun acceptCall() {
    _activeCall.value = _activeCall.value?.copy(status = "connected")
  }
}
