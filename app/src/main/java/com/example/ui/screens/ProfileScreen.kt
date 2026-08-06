package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.util.NotificationHelper
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.StarTransaction
import com.example.data.model.User
import com.example.ui.theme.AccentRed
import com.example.ui.theme.StarGold
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.WhatsAppEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  currentUser: User?,
  isDarkMode: Boolean,
  starTransactions: List<StarTransaction>,
  allUsers: List<User> = emptyList(),
  onUpdateProfile: (name: String, username: String, status: String, avatarUrl: String) -> Unit,
  onToggleTheme: () -> Unit,
  onTopUpStars: (amount: Int) -> Unit,
  onToggleBlockUser: (String) -> Unit = {},
  onToggleAdminUser: (String) -> Unit = {},
  onAddStarsToUser: (String, Int) -> Unit = { _, _ -> },
  onLogout: () -> Unit,
  onBack: () -> Unit
) {
  var isEditing by remember { mutableStateOf(false) }

  var nameInput by remember { mutableStateOf(currentUser?.name ?: "") }
  var usernameInput by remember { mutableStateOf(currentUser?.username ?: "") }
  var statusInput by remember { mutableStateOf(currentUser?.status ?: "") }
  var avatarInput by remember { mutableStateOf(currentUser?.avatarUrl ?: "") }

  var notificationsEnabled by remember { mutableStateOf(true) }
  var showFirestoreRulesDialog by remember { mutableStateOf(false) }
  var showAdminPanel by remember { mutableStateOf(false) }

  val context = LocalContext.current
  val scrollState = rememberScrollState()

  Scaffold(
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("profile_back_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = {
          Text(
            text = "Profile & Settings",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
          )
        },
        actions = {
          if (!isEditing) {
            IconButton(
              onClick = { isEditing = true },
              modifier = Modifier.testTag("edit_profile_button")
            ) {
              Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
            }
          }
        }
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(scrollState)
        .background(MaterialTheme.colorScheme.background)
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Avatar Header
      Box(
        modifier = Modifier
          .size(100.dp)
          .clip(CircleShape)
          .background(TelegramBlue.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
      ) {
        AsyncImage(
          model = if (isEditing) avatarInput else currentUser?.avatarUrl,
          contentDescription = currentUser?.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (isEditing) {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = usernameInput,
          onValueChange = { usernameInput = it },
          label = { Text("Username (@username)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = statusInput,
          onValueChange = { statusInput = it },
          label = { Text("Status Bio") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = avatarInput,
          onValueChange = { avatarInput = it },
          label = { Text("Avatar Image URL") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          OutlinedButton(onClick = { isEditing = false }) {
            Text("Cancel")
          }
          Spacer(modifier = Modifier.width(12.dp))
          Button(
            onClick = {
              onUpdateProfile(nameInput, usernameInput, statusInput, avatarInput)
              isEditing = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = TelegramBlue),
            modifier = Modifier.testTag("save_profile_button")
          ) {
            Text("Save Profile", color = Color.White)
          }
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Text(
            text = currentUser?.name ?: "User",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
          )
          if (currentUser?.isAdmin == true) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = TelegramBlue
            ) {
              Text(
                text = "ADMIN 🛡️",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        Text(
          text = "@${currentUser?.username ?: "username"} • ${currentUser?.email}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (currentUser?.isBlocked == true) AccentRed.copy(alpha = 0.2f) else WhatsAppEmerald.copy(alpha = 0.15f)
          ) {
            Text(
              text = if (currentUser?.isBlocked == true) "🚫 Заблокирован" else "Роль: ${currentUser?.role ?: "Пользователь"}",
              color = if (currentUser?.isBlocked == true) AccentRed else WhatsAppEmerald,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "\"${currentUser?.status ?: "No status"}\"",
          style = MaterialTheme.typography.bodySmall,
          color = WhatsAppEmerald,
          fontWeight = FontWeight.Medium
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Roblox / Telegram Stars Balance Card
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = StarGold.copy(alpha = 0.15f)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("stars_balance_card")
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(StarGold),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Star,
                  contentDescription = null,
                  tint = Color.Black,
                  modifier = Modifier.size(26.dp)
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Stars Balance",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "In-App Gamification Currency",
                  style = MaterialTheme.typography.bodySmall,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Text(
              text = "${currentUser?.starsBalance ?: 0} ⭐",
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
              color = StarGold
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            Button(
              onClick = { onTopUpStars(500) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = StarGold),
              modifier = Modifier.testTag("topup_stars_button")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Top Up +500 ⭐", color = Color.Black, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // APP SETTINGS LIST
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "App Preferences",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TelegramBlue,
            modifier = Modifier.padding(bottom = 12.dp)
          )

          // Dark Theme Toggle
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = null,
                tint = TelegramBlue
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = "Dark Theme",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
              )
            }
            Switch(
              checked = isDarkMode,
              onCheckedChange = { onToggleTheme() },
              colors = SwitchDefaults.colors(checkedThumbColor = TelegramBlue),
              modifier = Modifier.testTag("settings_theme_switch")
            )
          }

          // Notifications Sound Switch
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Notifications, contentDescription = null, tint = WhatsAppEmerald)
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = "Push Notifications & Sounds",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
              )
            }
            Switch(
              checked = notificationsEnabled,
              onCheckedChange = { notificationsEnabled = it },
              colors = SwitchDefaults.colors(checkedThumbColor = WhatsAppEmerald)
            )
          }

          // Test Notifications Action Buttons
          if (notificationsEnabled) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = {
                  NotificationHelper.showIncomingCallNotification(context, "Pavel Durov", true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("🔔 Тест Звонка", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = {
                  NotificationHelper.showMessageNotification(context, "Alexey Smirnov", "Привет! Тестовое уведомление мессенджера 💬")
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("💬 Тест Сообщения", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }

          // Firestore Rules & APK Build Info Button
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showFirestoreRulesDialog = true }
              .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Firestore Rules & APK Build Guide",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
              )
              Text(
                text = "View security rules & APK assembly instructions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // ADMIN CONTROL CARD
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TelegramBlue.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, TelegramBlue.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = TelegramBlue)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Панель Управления Приложением 🛡️",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onBackground
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "Управляйте пользователями, ролями (Админ/Пользователь), блокировками, балансом Звёзд и Firebase прямо из приложения.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(12.dp))

          Button(
            onClick = { showAdminPanel = true },
            colors = ButtonDefaults.buttonColors(containerColor = TelegramBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Открыть Панель Администратора", color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // LOGOUT BUTTON
      Button(
        onClick = onLogout,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("logout_button")
      ) {
        Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Log Out",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White
        )
      }
    }

    // Firestore Security Rules Dialog
    if (showFirestoreRulesDialog) {
      AlertDialog(
        onDismissRequest = { showFirestoreRulesDialog = false },
        title = { Text("Firestore Security Rules & APK Build") },
        text = {
          Column {
            Text(
              text = "Firestore Security Rules:",
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = """
                  rules_version = '2';
                  service cloud.firestore {
                    match /databases/{database}/documents {
                      match /users/{userId} {
                        allow read, write: if request.auth != null;
                      }
                      match /chats/{chatId} {
                        allow read, write: if request.auth != null;
                        match /messages/{msgId} {
                          allow read, write: if request.auth != null;
                        }
                      }
                    }
                  }
                """.trimIndent(),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                modifier = Modifier.padding(8.dp)
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "To Build APK:",
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.bodyMedium
            )
            Text(
              text = "Run 'gradle :app:assembleRelease' or export zip from project settings to compile standalone .apk.",
              style = MaterialTheme.typography.bodySmall
            )
          }
        },
        confirmButton = {
          TextButton(onClick = { showFirestoreRulesDialog = false }) {
            Text("Close")
          }
        }
      )
    }

    // Admin Panel Dialog
    if (showAdminPanel) {
      AdminPanelDialog(
        allUsers = allUsers,
        onDismiss = { showAdminPanel = false },
        onToggleBlockUser = onToggleBlockUser,
        onToggleAdminUser = onToggleAdminUser,
        onAddStarsToUser = onAddStarsToUser
      )
    }
  }
}

@Composable
fun AdminPanelDialog(
  allUsers: List<User>,
  onDismiss: () -> Unit,
  onToggleBlockUser: (String) -> Unit,
  onToggleAdminUser: (String) -> Unit,
  onAddStarsToUser: (String, Int) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  val filteredUsers = remember(allUsers, searchQuery) {
    if (searchQuery.isBlank()) allUsers
    else allUsers.filter {
      it.name.contains(searchQuery, ignoreCase = true) ||
          it.email.contains(searchQuery, ignoreCase = true) ||
          it.username.contains(searchQuery, ignoreCase = true)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(20.dp),
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Shield, contentDescription = null, tint = TelegramBlue)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Управление Приложением 🛡️",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 480.dp)
      ) {
        Text(
          text = "1. Firebase Console (https://console.firebase.google.com/):",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
          color = TelegramBlue
        )
        Text(
          text = "В консоли Firebase вы имеете полный доступ к коллекции 'users' Firestore и аккаунтам Firebase Auth.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "2. Пользователи приложения (${allUsers.size}):",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Поиск пользователя...", fontSize = 12.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(filteredUsers) { user ->
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape),
                    contentScale = ContentScale.Crop
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = user.name,
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                      text = "${user.email} • @${user.username}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }

                  // Role badge
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                      user.isBlocked -> AccentRed
                      user.isAdmin -> TelegramBlue
                      else -> WhatsAppEmerald
                    }
                  ) {
                    Text(
                      text = when {
                        user.isBlocked -> "BLOCKED"
                        user.isAdmin -> "ADMIN"
                        else -> "USER"
                      },
                      color = Color.White,
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  // Admin toggle button
                  OutlinedButton(
                    onClick = { onToggleAdminUser(user.id) },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                  ) {
                    Text(
                      text = if (user.isAdmin) "Снять админа" else "Сделать админом",
                      fontSize = 10.sp
                    )
                  }

                  // Block toggle button
                  Button(
                    onClick = { onToggleBlockUser(user.id) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (user.isBlocked) WhatsAppEmerald else AccentRed
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                  ) {
                    Text(
                      text = if (user.isBlocked) "Разблок." else "Заблокировать",
                      fontSize = 10.sp,
                      color = Color.White
                    )
                  }

                  // Add stars button
                  OutlinedButton(
                    onClick = { onAddStarsToUser(user.id, 500) },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text(text = "+500 ⭐", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StarGold)
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = TelegramBlue),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Готово", color = Color.White)
      }
    }
  )
}
