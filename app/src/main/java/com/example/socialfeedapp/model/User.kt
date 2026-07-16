package com.example.socialfeedapp.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val followers: Int = 0,
    val following: Int = 0,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)