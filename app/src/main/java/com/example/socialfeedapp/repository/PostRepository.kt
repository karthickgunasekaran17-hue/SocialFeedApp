package com.example.socialfeedapp.repository

import com.example.socialfeedapp.model.Comment
import com.example.socialfeedapp.model.Post
import com.example.socialfeedapp.utils.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class PostRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Create a new post
    suspend fun createPost(
        text: String,
        imageUrl: String,
        userName: String,
        userProfileImage: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val postId = firestore.collection("posts").document().id
            val post = Post(
                postId = postId,
                userId = uid,
                userName = userName,
                userProfileImage = userProfileImage,
                text = text,
                imageUrl = imageUrl
            )
            firestore.collection("posts").document(postId).set(post).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get all posts in real time
    fun getPostsLive(onResult: (List<Post>) -> Unit) {
        firestore.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val posts = snapshot?.toObjects(Post::class.java) ?: emptyList()
                onResult(posts)
            }
    }

    // Like or unlike a post
    suspend fun toggleLike(
        postId: String,
        postOwnerId: String,
        likerName: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val likeRef = firestore.collection("posts")
                .document(postId)
                .collection("likes")
                .document(uid)

            val likeDoc = likeRef.get().await()
            if (likeDoc.exists()) {
                likeRef.delete().await()
                firestore.collection("posts").document(postId)
                    .update("likes", FieldValue.increment(-1)).await()
            } else {
                likeRef.set(mapOf("userId" to uid)).await()
                firestore.collection("posts").document(postId)
                    .update("likes", FieldValue.increment(1)).await()

                if (uid != postOwnerId) {
                    NotificationHelper.sendNotificationToUser(
                        userId = postOwnerId,
                        title = "New Like!",
                        body = "$likerName liked your post"
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Add a comment
    suspend fun addComment(
        postId: String,
        postOwnerId: String,
        text: String,
        userName: String,
        userProfileImage: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val commentId = firestore.collection("posts")
                .document(postId)
                .collection("comments")
                .document().id

            val comment = Comment(
                commentId = commentId,
                postId = postId,
                userId = uid,
                userName = userName,
                userProfileImage = userProfileImage,
                text = text
            )

            firestore.collection("posts")
                .document(postId)
                .collection("comments")
                .document(commentId)
                .set(comment).await()

            firestore.collection("posts").document(postId)
                .update("commentsCount", FieldValue.increment(1)).await()

            if (uid != postOwnerId) {
                NotificationHelper.sendNotificationToUser(
                    userId = postOwnerId,
                    title = "New Comment!",
                    body = "$userName commented: $text"
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Get comments for a post
    fun getCommentsLive(postId: String, onResult: (List<Comment>) -> Unit) {
        firestore.collection("posts")
            .document(postId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                val comments = snapshot?.toObjects(Comment::class.java) ?: emptyList()
                onResult(comments)
            }
    }

    // Check if current user liked a post
    suspend fun isPostLiked(postId: String): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val likeDoc = firestore.collection("posts")
                .document(postId)
                .collection("likes")
                .document(uid)
                .get().await()
            likeDoc.exists()
        } catch (e: Exception) {
            false
        }
    }

    // Delete a post
    suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: throw Exception("Not logged in")
            val postDoc = firestore.collection("posts")
                .document(postId).get().await()
            val postOwnerId = postDoc.getString("userId")

            if (uid != postOwnerId) throw Exception("You can only delete your own posts")

            firestore.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}