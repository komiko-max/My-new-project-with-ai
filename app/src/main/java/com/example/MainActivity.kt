package com.example

import android.os.Build
import android.os.Bundle
import android.Manifest
import androidx.core.app.ActivityCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.util.NotificationHelper
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Chat
import com.example.data.model.User
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.GiftStarsDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.UserSearchDialog
import com.example.ui.theme.MessengerTheme
import com.example.ui.viewmodel.MessengerViewModel

sealed class Screen {
  object Auth : Screen()
  object ChatList : Screen()
  data class ChatDetail(val chat: Chat) : Screen()
  object Profile : Screen()
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    try {
      com.google.firebase.FirebaseApp.initializeApp(this)
    } catch (e: Exception) {
      e.printStackTrace()
    }
    NotificationHelper.createNotificationChannels(this)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ActivityCompat.requestPermissions(
        this,
        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
        101
      )
    }
    enableEdgeToEdge()
    setContent {
      val viewModel: MessengerViewModel = viewModel()

      val currentUser by viewModel.currentUser.collectAsState()
      val isDarkMode by viewModel.isDarkMode.collectAsState()
      val chats by viewModel.chats.collectAsState()
      val messagesMap by viewModel.messages.collectAsState()
      val searchResults by viewModel.searchResults.collectAsState()
      val searchQuery by viewModel.searchQuery.collectAsState()
      val activeCall by viewModel.activeCall.collectAsState()
      val starTransactions by viewModel.starTransactions.collectAsState()
      val allUsers by viewModel.allUsers.collectAsState()

      MessengerTheme(darkTheme = isDarkMode) {
        Surface(modifier = Modifier.fillMaxSize()) {
          var currentScreen by remember {
            mutableStateOf<Screen>(if (currentUser != null) Screen.ChatList else Screen.Auth)
          }

          var showUserSearchDialog by remember { mutableStateOf(false) }
          var showGiftStarsDialogForUser by remember { mutableStateOf<User?>(null) }
          var giftStarsChatId by remember { mutableStateOf<String?>(null) }

          // If user logged out, redirect to Auth screen
          if (currentUser == null && currentScreen != Screen.Auth) {
            currentScreen = Screen.Auth
          } else if (currentUser != null && currentScreen == Screen.Auth) {
            currentScreen = Screen.ChatList
          }

          // Active call overlay screen takes priority
          if (activeCall != null) {
            CallScreen(
              callSession = activeCall!!,
              onEndCall = { viewModel.endCall() }
            )
          } else {
            when (val screen = currentScreen) {
              is Screen.Auth -> {
                AuthScreen(
                  onLoginSuccess = { email, pass ->
                    viewModel.login(email, pass)
                    currentScreen = Screen.ChatList
                  },
                  onRegisterSuccess = { name, username, email, pass ->
                    viewModel.register(name, username, email, pass)
                    currentScreen = Screen.ChatList
                  },
                  onGoogleSignIn = { email, name ->
                    viewModel.loginWithGoogle(email, name)
                    currentScreen = Screen.ChatList
                  }
                )
              }

              is Screen.ChatList -> {
                ChatListScreen(
                  currentUser = currentUser,
                  chats = chats,
                  isDarkMode = isDarkMode,
                  onToggleTheme = { viewModel.toggleTheme() },
                  onOpenChat = { selectedChat ->
                    viewModel.setActiveChat(selectedChat.id)
                    currentScreen = Screen.ChatDetail(selectedChat)
                  },
                  onOpenSearchDialog = { showUserSearchDialog = true },
                  onOpenProfile = { currentScreen = Screen.Profile }
                )
              }

              is Screen.ChatDetail -> {
                val currentChat = screen.chat
                val chatMessages = messagesMap[currentChat.id] ?: emptyList()
                val otherId = currentChat.getOtherParticipantId(currentUser?.id ?: "")
                val otherName = currentChat.getOtherParticipantName(currentUser?.id ?: "")
                val otherUser = User(
                  id = otherId,
                  name = otherName,
                  username = currentChat.getOtherParticipantUsername(currentUser?.id ?: ""),
                  avatarUrl = currentChat.getOtherParticipantAvatar(currentUser?.id ?: "")
                )

                ChatDetailScreen(
                  chat = currentChat,
                  currentUser = currentUser,
                  messages = chatMessages,
                  onSendMessage = { text, mediaType, mediaUrl, mediaName, mediaSize ->
                    viewModel.sendMessage(
                      chatId = currentChat.id,
                      text = text,
                      mediaType = mediaType,
                      mediaUrl = mediaUrl,
                      mediaName = mediaName,
                      mediaSize = mediaSize
                    )
                  },
                  onOpenGiftStars = {
                    giftStarsChatId = currentChat.id
                    showGiftStarsDialogForUser = otherUser
                  },
                  onStartCall = { isVideo ->
                    viewModel.startCall(otherUser, isVideo)
                  },
                  onBack = {
                    viewModel.setActiveChat(null)
                    currentScreen = Screen.ChatList
                  }
                )
              }

              is Screen.Profile -> {
                ProfileScreen(
                  currentUser = currentUser,
                  isDarkMode = isDarkMode,
                  starTransactions = starTransactions,
                  allUsers = allUsers,
                  onUpdateProfile = { name, username, status, avatarUrl ->
                    viewModel.updateProfile(name, username, status, avatarUrl)
                  },
                  onToggleTheme = { viewModel.toggleTheme() },
                  onTopUpStars = { amount -> viewModel.topUpStars(amount) },
                  onToggleBlockUser = { userId -> viewModel.toggleBlockUser(userId) },
                  onToggleAdminUser = { userId -> viewModel.toggleAdminUser(userId) },
                  onAddStarsToUser = { userId, amount -> viewModel.addStarsToUser(userId, amount) },
                  onLogout = {
                    viewModel.logout()
                    currentScreen = Screen.Auth
                  },
                  onBack = { currentScreen = Screen.ChatList }
                )
              }
            }
          }

          // Search Users Modal Dialog
          if (showUserSearchDialog) {
            UserSearchDialog(
              searchQuery = searchQuery,
              onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
              searchResults = searchResults,
              onUserSelected = { targetUser ->
                showUserSearchDialog = false
                val newChat = viewModel.startChatWithUser(targetUser)
                currentScreen = Screen.ChatDetail(newChat)
              },
              onDismiss = { showUserSearchDialog = false }
            )
          }

          // Gift Stars Dialog
          if (showGiftStarsDialogForUser != null && giftStarsChatId != null) {
            val recipient = showGiftStarsDialogForUser!!
            val chatId = giftStarsChatId!!
            GiftStarsDialog(
              recipientName = recipient.name,
              currentBalance = currentUser?.starsBalance ?: 0,
              onSendGift = { amount ->
                viewModel.sendStarsGift(chatId, recipient.id, recipient.name, amount)
                showGiftStarsDialogForUser = null
                giftStarsChatId = null
              },
              onDismiss = {
                showGiftStarsDialogForUser = null
                giftStarsChatId = null
              }
            )
          }
        }
      }
    }
  }
}
