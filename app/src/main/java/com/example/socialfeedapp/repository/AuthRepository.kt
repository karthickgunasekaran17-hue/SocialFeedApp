package com.example.socialfeedapp.repository

import com.example.socialfeedapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Register new user
    suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return try {
            // Create auth account
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("User ID not found")

            // Save user profile to Firestore
            val user = User(
                uid = uid,
                name = name,
                email = email
            )
            firestore.collection("users").document(uid).set(user).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Login existing user
    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Check if user is already logged in
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // Logout
    fun logout() {
        auth.signOut()
    }
}