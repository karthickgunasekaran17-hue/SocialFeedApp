package com.example.socialfeedapp.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FollowRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Follow or unfollow a user
    suspend fun toggleFollow(targetUserId: String): Result<Boolean> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")

            val followRef = firestore.collection("users")
                .document(uid)
                .collection("following")
                .document(targetUserId)

            val followDoc = followRef.get().await()

            if (followDoc.exists()) {
                // Unfollow
                followRef.delete().await()

                // Decrease following count
                firestore.collection("users").document(uid)
                    .update("following", FieldValue.increment(-1)).await()

                // Decrease followers count
                firestore.collection("users").document(targetUserId)
                    .update("followers", FieldValue.increment(-1)).await()

                Result.success(false) // false = unfollowed
            } else {
                // Follow
                followRef.set(mapOf("userId" to targetUserId)).await()

                // Increase following count
                firestore.collection("users").document(uid)
                    .update("following", FieldValue.increment(1)).await()

                // Increase followers count
                firestore.collection("users").document(targetUserId)
                    .update("followers", FieldValue.increment(1)).await()

                Result.success(true) // true = followed
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check if current user follows a target user
    suspend fun isFollowing(targetUserId: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val followDoc = firestore.collection("users")
                .document(uid)
                .collection("following")
                .document(targetUserId)
                .get().await()
            followDoc.exists()
        } catch (e: Exception) {
            false
        }
    }
}