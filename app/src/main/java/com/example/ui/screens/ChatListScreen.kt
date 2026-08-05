package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Chat
import com.example.data.model.User
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TelegramBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
  currentUser: User?,
  chats: List<Chat>,
  isDarkMode: Boolean,
  onToggleTheme: () -> Unit,
  onOpenChat: (Chat) -> Unit,
  onOpenSearchDialog: () -> Unit,
  onOpenProfile: () -> Unit
) {
  var filterQuery by remember { mutableStateOf("") }

  val filteredChats = chats.filter { chat ->
    val otherName = chat.getOtherParticipantName(currentUser?.id ?: "")
    val otherUsername = chat.getOtherParticipantUsername(currentUser?.id ?: "")
    otherName.contains(filterQuery, ignoreCase = true) ||
        otherUsername.contains(filterQuery, ignoreCase = true) ||
        chat.lastMessageText.contains(filterQuery, ignoreCase = true)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable { onOpenProfile() }
            ) {
              AsyncImage(
                model = currentUser?.avatarUrl,
                contentDescription = "Profile Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Messenger",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "@${currentUser?.username ?: "user"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        actions = {
          // Stars Balance Pill Button
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = StarGold.copy(alpha = 0.18f),
            modifier = Modifier
              .padding(end = 8.dp)
              .clickable { onOpenProfile() }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${currentUser?.starsBalance ?: 0}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = StarGold
              )
            }
          }

          // Dark/Light Theme Toggle
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button")
          ) {
            Icon(
              imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
              contentDescription = "Toggle Theme"
            )
          }

          // Settings Button
          IconButton(
            onClick = onOpenProfile,
            modifier = Modifier.testTag("open_profile_button")
          ) {
            Icon(Icons.Default.Settings, contentDescription = "Settings")
          }
        }
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = onOpenSearchDialog,
        containerColor = TelegramBlue,
        contentColor = Color.White,
        shape = CircleShape,
        modifier = Modifier.testTag("new_chat_fab")
      ) {
        Icon(Icons.Default.Edit, contentDescription = "New Chat")
      }
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background)
    ) {
      // Local Search Bar for chats
      PaddingBox {
        OutlinedTextField(
          value = filterQuery,
          onValueChange = { filterQuery = it },
          placeholder = { Text("Search chats or messages...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TelegramBlue,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_filter_input")
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (filteredChats.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              modifier = Modifier.size(56.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = if (filterQuery.isBlank()) "No chats yet. Tap + to search users by email or @username and start chatting!" else "No matching chats found",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 24.dp)
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize()
        ) {
          items(filteredChats) { chat ->
            val otherName = chat.getOtherParticipantName(currentUser?.id ?: "")
            val otherUsername = chat.getOtherParticipantUsername(currentUser?.id ?: "")
            val otherAvatar = chat.getOtherParticipantAvatar(currentUser?.id ?: "")
            val timeFormatted = formatTimestamp(chat.lastMessageTime)

            ChatItemRow(
              name = otherName,
              username = otherUsername,
              avatarUrl = otherAvatar,
              lastMessage = chat.lastMessageText,
              time = timeFormatted,
              unreadCount = chat.unreadCount,
              onClick = { onOpenChat(chat) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PaddingBox(content: @Composable () -> Unit) {
  Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
    content()
  }
}

@Composable
fun ChatItemRow(
  name: String,
  username: String,
  avatarUrl: String,
  lastMessage: String,
  time: String,
  unreadCount: Int,
  onClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(0.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag("chat_item_$username")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(modifier = Modifier.size(52.dp)) {
        AsyncImage(
          model = avatarUrl,
          contentDescription = name,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
        )
        // Online dot badge
        Box(
          modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(StatusOnline)
            .align(Alignment.BottomEnd)
            .padding(2.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = lastMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )

          if (unreadCount > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(TelegramBlue)
                .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text(
                text = "$unreadCount",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}

fun formatTimestamp(timestamp: Long): String {
  val diff = System.currentTimeMillis() - timestamp
  val sdf = if (diff < 24 * 60 * 60 * 1000) {
    SimpleDateFormat("HH:mm", Locale.getDefault())
  } else {
    SimpleDateFormat("dd MMM", Locale.getDefault())
  }
  return sdf.format(Date(timestamp))
}
