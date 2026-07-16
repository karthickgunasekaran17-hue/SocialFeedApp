package com.example.socialfeedapp.utils

import android.content.Context
import com.cloudinary.android.MediaManager

object CloudinaryManager {

    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return

        val config = HashMap<String, String>()
        config["cloud_name"] = "dhadxolta"
        config["api_key"] = "425582142912184"
        config["api_secret"] = " "  // empty but required by SDK
        config["secure"] = "true"

        MediaManager.init(context, config)
        isInitialized = true
    }
}