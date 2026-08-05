package com.example.data.util

import com.example.data.model.User
import org.json.JSONObject

object FirebaseUserLoader {

  const val FIREBASE_USERS_JSON = """
{
  "users": {
    "user_admin": {
      "id": "user_admin",
      "name": "Главный Админ",
      "username": "admin",
      "email": "admin@messenger.com",
      "avatarUrl": "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
      "status": "Администратор системы 🛡️",
      "starsBalance": 5000,
      "isAdmin": true,
      "isBlocked": false,
      "role": "Administrator"
    },
    "user_durov": {
      "id": "user_pavel",
      "name": "Pavel Durov",
      "username": "durov",
      "email": "pavel@telegram.org",
      "avatarUrl": "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
      "status": "Building the future of freedom 🚀",
      "starsBalance": 1500,
      "isAdmin": true,
      "isBlocked": false,
      "role": "VIP Admin"
    },
    "user_alex": {
      "id": "user_alex",
      "name": "Alexey Smirnov",
      "username": "alex_dev",
      "email": "alexey@messenger.com",
      "avatarUrl": "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
      "status": "Kotlin & Compose enthusiast 💻",
      "starsBalance": 420,
      "isAdmin": false,
      "isBlocked": false,
      "role": "User"
    },
    "user_maria": {
      "id": "user_maria",
      "name": "Maria Ivanova",
      "username": "maria_ui",
      "email": "maria@design.io",
      "avatarUrl": "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
      "status": "Crafting M3 interfaces ✨",
      "starsBalance": 850,
      "isAdmin": false,
      "isBlocked": false,
      "role": "User"
    },
    "user_blocked_sample": {
      "id": "user_blocked",
      "name": "Заблокированный Аккаунт",
      "username": "spammer",
      "email": "blocked@spam.com",
      "avatarUrl": "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
      "status": "Аккаунт заблокирован за нарушение правил",
      "starsBalance": 0,
      "isAdmin": false,
      "isBlocked": true,
      "role": "Blocked"
    }
  }
}
"""

  fun parseUsers(jsonString: String = FIREBASE_USERS_JSON): List<User> {
    val result = mutableListOf<User>()
    try {
      val rootObj = JSONObject(jsonString)
      val usersObj = rootObj.optJSONObject("users") ?: return result
      val keys = usersObj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val userJson = usersObj.optJSONObject(key) ?: continue
        val isAdmin = userJson.optBoolean("isAdmin", false)
        val user = User(
          id = userJson.optString("id", key),
          name = userJson.optString("name", "User"),
          username = userJson.optString("username", "user"),
          email = userJson.optString("email", ""),
          avatarUrl = userJson.optString("avatarUrl", ""),
          status = userJson.optString("status", "Hey there! I am using Messenger."),
          starsBalance = userJson.optInt("starsBalance", 150),
          isOnline = true,
          isAdmin = isAdmin,
          isBlocked = userJson.optBoolean("isBlocked", false),
          role = userJson.optString("role", if (isAdmin) "Administrator" else "User")
        )
        result.add(user)
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
    return result
  }
}
