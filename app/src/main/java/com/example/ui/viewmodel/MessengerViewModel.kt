package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CallSession
import com.example.data.model.Chat
import com.example.data.model.Message
import com.example.data.model.StarTransaction
import com.example.data.model.User
import com.example.data.repository.MessengerRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MessengerViewModel(
  private val repository: MessengerRepository = MessengerRepository()
) : ViewModel() {

  val currentUser: StateFlow<User?> = repository.currentUser
  val isDarkMode: StateFlow<Boolean> = repository.isDarkMode
  val chats: StateFlow<List<Chat>> = repository.chats
  val messages: StateFlow<Map<String, List<Message>>> = repository.messages
  val starTransactions: StateFlow<List<StarTransaction>> = repository.starTransactions
  val activeCall: StateFlow<CallSession?> = repository.activeCall
  val allUsers: StateFlow<List<User>> = repository.allUsers

  // UI state for search
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  val searchResults: StateFlow<List<User>> = combine(_searchQuery, repository.allUsers) { query, _ ->
    if (query.isBlank()) emptyList() else repository.searchUsers(query)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Currently active chat ID
  private val _activeChatId = MutableStateFlow<String?>(null)
  val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

  fun onSearchQueryChanged(query: String) {
    _searchQuery.value = query
  }

  fun setActiveChat(chatId: String?) {
    _activeChatId.value = chatId
  }

  // Auth actions
  fun login(email: String, pass: String): Boolean {
    return repository.login(email, pass)
  }

  fun register(name: String, username: String, email: String, pass: String): Boolean {
    return repository.register(name, username, email, pass)
  }

  fun loginWithGoogle(
    email: String = "user@gmail.com",
    name: String = "Пользователь Google"
  ): Boolean {
    return repository.loginWithGoogle(email, name)
  }

  fun logout() {
    repository.logout()
  }

  fun updateProfile(name: String, username: String, status: String, avatarUrl: String) {
    repository.updateProfile(name, username, status, avatarUrl)
  }

  fun toggleTheme() {
    repository.toggleTheme()
  }

  // Chat actions
  fun startChatWithUser(user: User): Chat {
    val chat = repository.startOrCreateChat(user)
    _activeChatId.value = chat.id
    _searchQuery.value = ""
    return chat
  }

  fun sendMessage(
    chatId: String,
    text: String,
    mediaType: String = "text",
    mediaUrl: String? = null,
    mediaName: String? = null,
    mediaSize: String? = null,
    context: Context? = null
  ) {
    if (text.isBlank() && mediaType == "text") return
    repository.sendMessage(chatId, text, mediaType, mediaUrl, mediaName, mediaSize)
    context?.let { ctx ->
      val activeChat = chats.value.find { it.id == chatId }
      val otherName = activeChat?.participantNames?.firstOrNull { it != currentUser.value?.name } ?: "Собеседник"
      NotificationHelper.showMessageNotification(ctx, otherName, text.ifBlank { "Медиафайл: $mediaType" })
    }
  }

  fun sendStarsGift(chatId: String, recipientId: String, recipientName: String, amount: Int): Boolean {
    return repository.sendStarsGift(chatId, recipientId, recipientName, amount)
  }

  fun topUpStars(amount: Int) {
    repository.topUpStars(amount)
  }

  // Call actions
  fun startCall(targetUser: User, isVideo: Boolean, context: Context? = null) {
    repository.startCall(targetUser, isVideo)
    context?.let { ctx ->
      NotificationHelper.showIncomingCallNotification(ctx, targetUser.name, isVideo)
    }
  }

  fun endCall() {
    repository.endCall()
  }

  fun acceptCall() {
    repository.acceptCall()
  }

  fun toggleBlockUser(targetUserId: String) {
    repository.toggleBlockUser(targetUserId)
  }

  fun toggleAdminUser(targetUserId: String) {
    repository.toggleAdminUser(targetUserId)
  }

  fun addStarsToUser(targetUserId: String, amount: Int) {
    repository.addStarsToUser(targetUserId, amount)
  }

  fun triggerTestNotification(context: Context, type: String) {
    if (type == "call") {
      NotificationHelper.showIncomingCallNotification(context, "Pavel Durov", true)
    } else {
      NotificationHelper.showMessageNotification(context, "Alexey Smirnov", "Привет! Новые уведомления работают отлично! 🚀")
    }
  }
}
