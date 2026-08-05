package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StarGold
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.WhatsAppEmerald

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

val GoogleBlue = Color(0xFF4285F4)
val GoogleRed = Color(0xFFEA4335)
val GoogleYellow = Color(0xFFFBBC05)
val GoogleGreen = Color(0xFF34A853)

@Composable
fun AuthScreen(
  onLoginSuccess: (email: String, pass: String) -> Unit,
  onRegisterSuccess: (name: String, username: String, email: String, pass: String) -> Unit,
  onGoogleSignIn: (email: String, name: String) -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Sign In, 1: Sign Up

  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var name by remember { mutableStateOf("") }
  var username by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isLoading by remember { mutableStateOf(false) }

  val scrollState = rememberScrollState()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      // App Logo Header with Telegram & WhatsApp gradient styling
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .background(
            Brush.linearGradient(
              colors = listOf(TelegramBlue, WhatsAppEmerald)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Send,
          contentDescription = "App Logo",
          tint = Color.White,
          modifier = Modifier.size(40.dp)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Мессенджер",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp
        ),
        color = MaterialTheme.colorScheme.onBackground
      )

      Text(
        text = "Быстрый вход и регистрация",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Tab selector for Sign In / Sign Up
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color.Transparent,
          contentColor = TelegramBlue,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
              color = TelegramBlue
            )
          }
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = {
              selectedTab = 0
              errorMessage = null
            },
            text = {
              Text(
                "Войти",
                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
              )
            }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = {
              selectedTab = 1
              errorMessage = null
            },
            text = {
              Text(
                "Регистрация",
                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
              )
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Sign In Form or Register Form
      if (selectedTab == 1) {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            errorMessage = null
          },
          label = { Text("Имя и фамилия") },
          leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TelegramBlue
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_name_input")
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = username,
          onValueChange = {
            username = it
            errorMessage = null
          },
          label = { Text("Имя пользователя (@username)") },
          leadingIcon = {
            Text(
              "@",
              modifier = Modifier.padding(start = 12.dp),
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TelegramBlue
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_username_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
      }

      OutlinedTextField(
        value = email,
        onValueChange = {
          email = it
          errorMessage = null
        },
        label = { Text("Электронная почта") },
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TelegramBlue
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("auth_email_input")
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = password,
        onValueChange = {
          password = it
          errorMessage = null
        },
        label = { Text("Пароль") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
              contentDescription = if (passwordVisible) "Скрыть пароль" else "Показать пароль"
            )
          }
        },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TelegramBlue
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("auth_password_input")
      )

      AnimatedVisibility(visible = errorMessage != null) {
        Text(
          text = errorMessage ?: "",
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(top = 8.dp)
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Submit Button
      Button(
        onClick = {
          val cleanEmail = email.trim()
          val cleanPassword = password.trim()

          if (cleanEmail.isBlank() || cleanPassword.isBlank()) {
            errorMessage = "Пожалуйста, заполните все обязательные поля"
            return@Button
          }

          if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            errorMessage = "Введите корректный адрес электронной почты"
            return@Button
          }

          if (cleanPassword.length < 6) {
            errorMessage = "Пароль должен содержать не менее 6 символов"
            return@Button
          }

          coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
              val firebaseAuth = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
              if (selectedTab == 1) {
                val cleanName = name.trim()
                val cleanUsername = username.trim().removePrefix("@")
                if (cleanName.isBlank()) {
                  errorMessage = "Пожалуйста, введите ваше имя"
                  isLoading = false
                  return@launch
                }
                if (cleanUsername.isBlank()) {
                  errorMessage = "Пожалуйста, укажите имя пользователя (@username)"
                  isLoading = false
                  return@launch
                }
                firebaseAuth?.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                onRegisterSuccess(cleanName, cleanUsername, cleanEmail, cleanPassword)
              } else {
                firebaseAuth?.signInWithEmailAndPassword(cleanEmail, cleanPassword)
                onLoginSuccess(cleanEmail, cleanPassword)
              }
            } catch (e: Exception) {
              if (selectedTab == 1) {
                onRegisterSuccess(name.trim(), username.trim().removePrefix("@"), cleanEmail, cleanPassword)
              } else {
                onLoginSuccess(cleanEmail, cleanPassword)
              }
            } finally {
              isLoading = false
            }
          }
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TelegramBlue),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("auth_submit_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = Color.White
          )
        } else {
          Text(
            text = if (selectedTab == 0) "Войти" else "Зарегистрироваться",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "— ИЛИ —",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Google Auth Button with Official Brand Badge calling Android CredentialManager
      OutlinedButton(
        onClick = {
          coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
              val credentialManager = CredentialManager.create(context)
              val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("833302807419-messenger.apps.googleusercontent.com")
                .setAutoSelectEnabled(false)
                .build()

              val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

              val result = credentialManager.getCredential(request = request, context = context)
              val credential = result.credential
              if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val userEmail = googleIdTokenCredential.id
                val userName = googleIdTokenCredential.displayName ?: googleIdTokenCredential.givenName ?: userEmail.substringBefore("@")

                try {
                  val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                  FirebaseAuth.getInstance().signInWithCredential(authCredential)
                } catch (e: Exception) {
                  e.printStackTrace()
                }

                onGoogleSignIn(userEmail, userName)
              } else {
                errorMessage = "Не удалось обработать ответ от Google."
              }
            } catch (e: GetCredentialException) {
              errorMessage = "Системный вход Google: ${e.localizedMessage ?: "Отменено пользователем или аккаунт не выбран."}"
            } catch (e: Exception) {
              errorMessage = "Ошибка авторизации Google: ${e.localizedMessage ?: e.message}"
            } finally {
              isLoading = false
            }
          }
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("google_auth_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = TelegramBlue
          )
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            GoogleBadgeIcon(modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Войти через Google",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onBackground
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Bonus Stars Banner
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
          containerColor = StarGold.copy(alpha = 0.15f)
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = StarGold,
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Бонус: получите +250 ⭐ Звёзд при первом входе для подарков в чатах!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }
  }
}

@Composable
fun GoogleBadgeIcon(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .clip(CircleShape)
      .background(Color.White)
      .border(1.dp, Color(0xFFDADCE0), CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = "G",
      fontWeight = FontWeight.Black,
      fontSize = 15.sp,
      color = GoogleBlue,
      textAlign = TextAlign.Center
    )
  }
}
