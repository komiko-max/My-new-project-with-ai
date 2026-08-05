package com.example.data.repository

import com.example.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreUserRepository {

  private val firestore: FirebaseFirestore?
    get() = try {
      FirebaseFirestore.getInstance()
    } catch (e: Exception) {
      null
    }

  private val usersCollection = "users"

  suspend fun saveUserProfile(user: User): Boolean {
    val db = firestore ?: return false
    return try {
      val userMap = hashMapOf(
        "id" to user.id,
        "name" to user.name,
        "username" to user.username,
        "email" to user.email,
        "avatarUrl" to user.avatarUrl,
        "status" to user.status,
        "starsBalance" to user.starsBalance,
        "starCount" to user.starCount,
        "isAdmin" to user.isAdmin,
        "isBlocked" to user.isBlocked,
        "role" to user.role,
        "isOnline" to user.isOnline,
        "lastSeen" to user.lastSeen
      )
      db.collection(usersCollection)
        .document(user.id)
        .set(userMap, SetOptions.merge())
        .await()
      true
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }

  suspend fun getUserProfile(userId: String): User? {
    val db = firestore ?: return null
    return try {
      val doc = db.collection(usersCollection).document(userId).get().await()
      if (doc.exists()) {
        val stars = doc.getLong("starCount")?.toInt() ?: doc.getLong("starsBalance")?.toInt() ?: 150
        User(
          id = doc.getString("id") ?: userId,
          name = doc.getString("name") ?: "User",
          username = doc.getString("username") ?: "username",
          email = doc.getString("email") ?: "",
          avatarUrl = doc.getString("avatarUrl") ?: "",
          status = doc.getString("status") ?: "Hey there!",
          starsBalance = stars,
          starCount = stars,
          isOnline = doc.getBoolean("isOnline") ?: true,
          lastSeen = doc.getLong("lastSeen") ?: System.currentTimeMillis(),
          isAdmin = doc.getBoolean("isAdmin") ?: false,
          isBlocked = doc.getBoolean("isBlocked") ?: false,
          role = doc.getString("role") ?: "User"
        )
      } else {
        null
      }
    } catch (e: Exception) {
      e.printStackTrace()
      null
    }
  }

  suspend fun updateUserAdminAndBlockStatus(
    userId: String,
    isAdmin: Boolean,
    isBlocked: Boolean,
    starCount: Int
  ): Boolean {
    val db = firestore ?: return false
    return try {
      val updates = hashMapOf<String, Any>(
        "isAdmin" to isAdmin,
        "isBlocked" to isBlocked,
        "starCount" to starCount,
        "starsBalance" to starCount,
        "role" to if (isAdmin) "Administrator" else if (isBlocked) "Blocked" else "User"
      )
      db.collection(usersCollection)
        .document(userId)
        .update(updates)
        .await()
      true
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }

  fun observeUserProfile(userId: String): Flow<User?> = callbackFlow {
    val db = firestore
    if (db == null) {
      trySend(null)
      close()
      return@callbackFlow
    }
    val registration = try {
      db.collection(usersCollection).document(userId)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(null)
            return@addSnapshotListener
          }
          if (snapshot != null && snapshot.exists()) {
            val stars = snapshot.getLong("starCount")?.toInt() ?: snapshot.getLong("starsBalance")?.toInt() ?: 150
            val user = User(
              id = snapshot.getString("id") ?: userId,
              name = snapshot.getString("name") ?: "User",
              username = snapshot.getString("username") ?: "username",
              email = snapshot.getString("email") ?: "",
              avatarUrl = snapshot.getString("avatarUrl") ?: "",
              status = snapshot.getString("status") ?: "Hey there!",
              starsBalance = stars,
              starCount = stars,
              isOnline = snapshot.getBoolean("isOnline") ?: true,
              lastSeen = snapshot.getLong("lastSeen") ?: System.currentTimeMillis(),
              isAdmin = snapshot.getBoolean("isAdmin") ?: false,
              isBlocked = snapshot.getBoolean("isBlocked") ?: false,
              role = snapshot.getString("role") ?: "User"
            )
            trySend(user)
          } else {
            trySend(null)
          }
        }
    } catch (e: Exception) {
      trySend(null)
      null
    }

    awaitClose {
      registration?.remove()
    }
  }
}
