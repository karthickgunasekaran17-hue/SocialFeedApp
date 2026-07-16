package com.example.socialfeedapp.utils

import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback

object ImageUploadHelper {

    fun uploadImage(
        filePath: String,
        onSuccess: (imageUrl: String) -> Unit,
        onError: (error: String) -> Unit,
        onProgress: (percent: Int) -> Unit = {}
    ) {
        Log.d("Cloudinary", "Starting upload for: $filePath")

        try {
            MediaManager.get()
                .upload(filePath)
                .unsigned("social_feed_preset")
                .callback(object : UploadCallback {

                    override fun onStart(requestId: String) {
                        Log.d("Cloudinary", "Upload started: $requestId")
                    }

                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                        val percent = ((bytes.toDouble() / totalBytes) * 100).toInt()
                        Log.d("Cloudinary", "Progress: $percent%")
                        onProgress(percent)
                    }

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as String
                        Log.d("Cloudinary", "Upload success! URL: $url")
                        onSuccess(url)
                    }

                    override fun onError(requestId: String, error: ErrorInfo) {
                        Log.e("Cloudinary", "Upload error: ${error.description}")
                        onError(error.description)
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) {
                        Log.e("Cloudinary", "Upload rescheduled: ${error.description}")
                    }
                })
                .dispatch()

            Log.d("Cloudinary", "Upload dispatched!")

        } catch (e: Exception) {
            Log.e("Cloudinary", "Exception: ${e.message}")
            onError(e.message ?: "Unknown error")
        }
    }
}