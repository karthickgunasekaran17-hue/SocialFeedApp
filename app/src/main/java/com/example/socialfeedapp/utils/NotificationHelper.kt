package com.example.socialfeedapp.utils

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object NotificationHelper {

    // Get FCM token of a user and send notification
    suspend fun sendNotificationToUser(
        userId: String,
        title: String,
        body: String
    ) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            val fcmToken = userDoc.getString("fcmToken") ?: return

            // Save notification to Firestore
            // In production you'd call your backend/Cloud Function here
            // For now we save to a notifications collection
            val notification = mapOf(
                "userId" to userId,
                "title" to title,
                "body" to body,
                "token" to fcmToken,
                "createdAt" to System.currentTimeMillis(),
                "isRead" to false
            )

            firestore.collection("notifications")
                .add(notification)
                .await()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}