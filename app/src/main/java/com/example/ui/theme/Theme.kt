package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = TelegramBlue,
    onPrimary = Color.White,
    primaryContainer = TelegramBlueDark,
    onPrimaryContainer = Color.White,
    secondary = WhatsAppEmerald,
    onSecondary = Color.White,
    secondaryContainer = WhatsAppOutgoingDark,
    onSecondaryContainer = Color.White,
    tertiary = StarGold,
    onTertiary = Color.Black,
    background = SlateDarkBg,
    onBackground = SlateDarkTextPrimary,
    surface = SlateDarkSurface,
    onSurface = SlateDarkTextPrimary,
    surfaceVariant = SlateDarkSurfaceVariant,
    onSurfaceVariant = SlateDarkTextSecondary,
    error = AccentRed,
    onError = Color.White
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TelegramBlueDark,
    onPrimary = Color.White,
    primaryContainer = TelegramLightBlue,
    onPrimaryContainer = TelegramBlueDark,
    secondary = WhatsAppEmerald,
    onSecondary = Color.White,
    secondaryContainer = WhatsAppOutgoingLight,
    onSecondaryContainer = WhatsAppOutgoingDark,
    tertiary = StarGoldDark,
    onTertiary = Color.White,
    background = SlateLightBg,
    onBackground = SlateLightTextPrimary,
    surface = SlateLightSurface,
    onSurface = SlateLightTextPrimary,
    surfaceVariant = SlateLightSurfaceVariant,
    onSurfaceVariant = SlateLightTextSecondary,
    error = AccentRed,
    onError = Color.White
  )

@Composable
fun MessengerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
