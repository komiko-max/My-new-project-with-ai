package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SwitchCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CallSession
import com.example.ui.theme.AccentRed
import com.example.ui.theme.SlateDarkBg
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.WhatsAppEmerald

@Composable
fun CallScreen(
  callSession: CallSession,
  onEndCall: () -> Unit
) {
  var isMuted by remember { mutableStateOf(false) }
  var isCameraOff by remember { mutableStateOf(false) }
  var isSpeakerOn by remember { mutableStateOf(true) }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(SlateDarkBg, Color(0xFF020617))
        )
      )
      .testTag("call_screen")
  ) {
    // Top Info Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 64.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = if (callSession.isVideoCall) "Video Call" else "Voice Call",
        style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 2.sp),
        color = Color.LightGray
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = callSession.receiverName,
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
        color = Color.White
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(16.dp))
          .background(WhatsAppEmerald.copy(alpha = 0.2f))
          .padding(horizontal = 14.dp, vertical = 6.dp)
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(WhatsAppEmerald)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (callSession.status == "calling") "Calling..." else "Connected • 00:45",
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
          color = WhatsAppEmerald
        )
      }
    }

    // Center Animated Avatar
    Box(
      modifier = Modifier.align(Alignment.Center),
      contentAlignment = Alignment.Center
    ) {
      // Pulse animation ring
      Box(
        modifier = Modifier
          .size(160.dp)
          .scale(pulseScale)
          .clip(CircleShape)
          .background(TelegramBlue.copy(alpha = 0.2f))
      )

      AsyncImage(
        model = callSession.receiverAvatar,
        contentDescription = callSession.receiverName,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(140.dp)
          .clip(CircleShape)
          .border(4.dp, TelegramBlue, CircleShape)
      )
    }

    // Bottom Controls Bar
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter)
        .padding(bottom = 56.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Mute Mic
        IconButton(
          onClick = { isMuted = !isMuted },
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (isMuted) Color.White else Color.White.copy(alpha = 0.2f))
        ) {
          Icon(
            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = "Mute",
            tint = if (isMuted) Color.Black else Color.White
          )
        }

        // Camera Toggle (If Video Call)
        if (callSession.isVideoCall) {
          IconButton(
            onClick = { isCameraOff = !isCameraOff },
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(if (isCameraOff) Color.White else Color.White.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = if (isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
              contentDescription = "Camera",
              tint = if (isCameraOff) Color.Black else Color.White
            )
          }

          IconButton(
            onClick = { },
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = Icons.Default.SwitchCamera,
              contentDescription = "Flip Camera",
              tint = Color.White
            )
          }
        } else {
          // Speaker Button for Voice Call
          IconButton(
            onClick = { isSpeakerOn = !isSpeakerOn },
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(if (isSpeakerOn) TelegramBlue else Color.White.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = Icons.Default.VolumeUp,
              contentDescription = "Speaker",
              tint = Color.White
            )
          }
        }

        // End Call Button
        IconButton(
          onClick = onEndCall,
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(AccentRed)
            .testTag("end_call_button")
        ) {
          Icon(
            imageVector = Icons.Default.CallEnd,
            contentDescription = "End Call",
            tint = Color.White,
            modifier = Modifier.size(32.dp)
          )
        }
      }
    }
  }
}
