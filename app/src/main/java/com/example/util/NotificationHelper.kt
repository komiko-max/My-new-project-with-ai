package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity

object NotificationHelper {

  const val CHANNEL_MESSAGES_ID = "channel_messenger_messages"
  const val CHANNEL_CALLS_ID = "channel_messenger_calls"

  private const val CHANNEL_MESSAGES_NAME = "Сообщения"
  private const val CHANNEL_CALLS_NAME = "Вызовы и звонки"

  fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

      // Channel for Messages
      val messagesChannel = NotificationChannel(
        CHANNEL_MESSAGES_ID,
        CHANNEL_MESSAGES_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "Уведомления о новых входящих сообщениях"
        enableVibration(true)
      }

      // Channel for Calls
      val callsChannel = NotificationChannel(
        CHANNEL_CALLS_ID,
        CHANNEL_CALLS_NAME,
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "Уведомления о входящих аудио и видеозвонках"
        enableVibration(true)
      }

      notificationManager.createNotificationChannel(messagesChannel)
      notificationManager.createNotificationChannel(callsChannel)
    }
  }

  fun showMessageNotification(context: Context, senderName: String, messageText: String) {
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      0,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES_ID)
      .setSmallIcon(android.R.drawable.stat_notify_chat)
      .setContentTitle("Новое сообщение от $senderName")
      .setContentText(messageText)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setDefaults(NotificationCompat.DEFAULT_ALL)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)
    } catch (e: SecurityException) {
      e.printStackTrace()
    }
  }

  fun showIncomingCallNotification(context: Context, callerName: String, isVideo: Boolean) {
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      1,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val callType = if (isVideo) "Видеозвонок" else "Аудиозвонок"

    val notification = NotificationCompat.Builder(context, CHANNEL_CALLS_ID)
      .setSmallIcon(android.R.drawable.stat_sys_phone_call)
      .setContentTitle("Входящий $callType")
      .setContentText("$callerName вызывает вас...")
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_CALL)
      .setDefaults(NotificationCompat.DEFAULT_ALL)
      .setAutoCancel(true)
      .setFullScreenIntent(pendingIntent, true)
      .setContentIntent(pendingIntent)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(999, notification)
    } catch (e: SecurityException) {
      e.printStackTrace()
    }
  }
}
