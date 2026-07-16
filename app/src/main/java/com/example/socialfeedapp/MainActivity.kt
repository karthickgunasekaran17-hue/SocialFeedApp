package com.example.socialfeedapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.socialfeedapp.ui.auth.LoginActivity
import com.example.socialfeedapp.ui.feed.FeedActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            // Already logged in → go to feed
            startActivity(Intent(this, FeedActivity::class.java))
        } else {
            // Not logged in → go to login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}