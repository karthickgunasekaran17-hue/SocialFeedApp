package com.example.socialfeedapp

import android.app.Application
import com.example.socialfeedapp.utils.CloudinaryManager

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            CloudinaryManager.init(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}