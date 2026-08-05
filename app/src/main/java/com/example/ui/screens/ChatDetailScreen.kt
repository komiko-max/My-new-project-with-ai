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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Chat
import com.example.data.model.Message
import com.example.data.model.User
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.WhatsAppEmerald
import com.example.ui.theme.WhatsAppOutgoingDark
import com.example.ui.theme.WhatsAppOutgoingLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
  chat: Chat,
  currentUser: User?,
  messages: List<Message>,
  onSendMessage: (text: String, mediaType: String, mediaUrl: String?, mediaName: String?, mediaSize: String?) -> Unit,
  onOpenGiftStars: () -> Unit,
  onStartCall: (isVideo: Boolean) -> Unit,
  onBack: () -> Unit
) {
  var inputText by remember { mutableStateOf("") }
  var showMediaPicker by remember { mutableStateOf(false) }
  var isRecordingVoice by remember { mutableStateOf(false) }

  val otherName = chat.getOtherParticipantName(currentUser?.id ?: "")
  val otherUsername = chat.getOtherParticipantUsername(currentUser?.id ?: "")
  val otherAvatar = chat.getOtherParticipantAvatar(currentUser?.id ?: "")

  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("chat_back_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(modifier = Modifier.size(40.dp)) {
              AsyncImage(
                model = otherAvatar,
                contentDescription = otherName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxSize()
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer)
              )
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(StatusOnline)
                  .align(Alignment.BottomEnd)
              )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Text(
                text = otherName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "online • @$otherUsername",
                style = MaterialTheme.typography.bodySmall,
                color = WhatsAppEmerald
              )
            }
          }
        },
        actions = {
          // Send Stars Gift Action
          IconButton(
            onClick = onOpenGiftStars,
            modifier = Modifier.testTag("gift_stars_header_button")
          ) {
            Icon(
              imageVector = Icons.Default.Star,
              contentDescription = "Gift Stars",
              tint = StarGold
            )
          }

          // Voice Call Action
          IconButton(
            onClick = { onStartCall(false) },
            modifier = Modifier.testTag("start_voice_call_button")
          ) {
            Icon(
              imageVector = Icons.Default.Phone,
              contentDescription = "Voice Call",
              tint = TelegramBlue
            )
          }

          // Video Call Action
          IconButton(
            onClick = { onStartCall(true) },
            modifier = Modifier.testTag("start_video_call_button")
          ) {
            Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = "Video Call",
              tint = TelegramBlue
            )
          }
        }
      )
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background)
    ) {
      // Message List
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(messages) { msg ->
          val isMe = msg.senderId == currentUser?.id
          MessageBubble(
            message = msg,
            isMe = isMe
          )
        }
      }

      // Input Bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Attachment Button
          IconButton(
            onClick = { showMediaPicker = true },
            modifier = Modifier.testTag("chat_attachment_button")
          ) {
            Icon(
              imageVector = Icons.Default.AttachFile,
              contentDescription = "Attach media",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Message Input Field
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Message...") },
            singleLine = false,
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = TelegramBlue,
              unfocusedBorderColor = Color.Transparent,
              focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("message_input_field")
          )

          Spacer(modifier = Modifier.width(6.dp))

          if (inputText.isBlank()) {
            // Record Voice Message Button
            IconButton(
              onClick = {
                isRecordingVoice = !isRecordingVoice
                onSendMessage(
                  "🎙️ Voice message (0:12)",
                  "voice",
                  "https://example.com/voice.mp3",
                  "voice_note.mp3",
                  "124 KB"
                )
              },
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(WhatsAppEmerald)
                .testTag("voice_record_button")
            ) {
              Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Message",
                tint = Color.White
              )
            }
          } else {
            // Send Text Button
            IconButton(
              onClick = {
                val textToSend = inputText.trim()
                if (textToSend.isNotEmpty()) {
                  onSendMessage(textToSend, "text", null, null, null)
                  inputText = ""
                }
              },
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(TelegramBlue)
                .testTag("send_message_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send",
                tint = Color.White
              )
            }
          }
        }
      }
    }

    // Attachment Picker Modal
    if (showMediaPicker) {
      MediaPickerSheet(
        onSelectOption = { type, url, name, size ->
          showMediaPicker = false
          onSendMessage("", type, url, name, size)
        },
        onOpenGiftStars = {
          showMediaPicker = false
          onOpenGiftStars()
        },
        onDismiss = { showMediaPicker = false }
      )
    }
  }
}

@Composable
fun MessageBubble(
  message: Message,
  isMe: Boolean
) {
  var isPlayingAudio by remember { mutableStateOf(false) }

  val alignment = if (isMe) Alignment.End else Alignment.Start
  val bubbleColor = if (isMe) {
    if (MaterialTheme.colorScheme.background == Color(0xFF0F172A)) WhatsAppOutgoingDark else WhatsAppOutgoingLight
  } else {
    MaterialTheme.colorScheme.surfaceVariant
  }

  val textColor = MaterialTheme.colorScheme.onSurface

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 2.dp),
    horizontalAlignment = alignment
  ) {
    Surface(
      shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isMe) 16.dp else 4.dp,
        bottomEnd = if (isMe) 4.dp else 16.dp
      ),
      color = bubbleColor,
      modifier = Modifier
        .widthIn(max = 280.dp)
        .testTag("message_bubble_${message.id}")
    ) {
      Column(modifier = Modifier.padding(10.dp)) {

        // STARS GIFT BUBBLE
        if (message.mediaType == "stars_gift") {
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = StarGold.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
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
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "+${message.starsAmount} STARS GIFT!",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = StarGold
                )
                Text(
                  text = message.text,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
        // MEDIA PREVIEWS (Photo, Video, Document, Voice)
        else if (message.mediaType == "image" && message.mediaUrl != null) {
          AsyncImage(
            model = message.mediaUrl,
            contentDescription = "Shared photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(12.dp))
          )
          Spacer(modifier = Modifier.height(6.dp))
        } else if (message.mediaType == "video") {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(160.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Play Video",
              tint = Color.White,
              modifier = Modifier.size(48.dp)
            )
            Text(
              text = message.mediaName ?: "video.mp4",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White,
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
        } else if (message.mediaType == "voice") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
          ) {
            IconButton(
              onClick = { isPlayingAudio = !isPlayingAudio },
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(TelegramBlue)
            ) {
              Icon(
                imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play Voice Note",
                tint = Color.White
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(TelegramBlue.copy(alpha = 0.4f))
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text("0:12 Voice message", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
            }
          }
        } else if (message.mediaType == "document") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
              .padding(8.dp)
          ) {
            Icon(Icons.Default.AttachFile, contentDescription = null, tint = TelegramBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = message.mediaName ?: "Document.pdf",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = textColor
              )
              Text(
                text = message.mediaSize ?: "PDF File",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
        }

        // TEXT CONTENT
        if (message.text.isNotBlank() && message.mediaType != "stars_gift") {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // TIMESTAMP & RECEIPT STATUS
        Row(
          modifier = Modifier.align(Alignment.End),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = formatTimestamp(message.timestamp),
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
          )

          if (isMe) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = if (message.status == "read") Icons.Default.DoneAll else Icons.Default.Check,
              contentDescription = message.status,
              tint = if (message.status == "read") WhatsAppEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }
    }
  }
}
