package com.example.socialfeedapp.ui.post

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.socialfeedapp.databinding.ActivityCreatePostBinding
import com.example.socialfeedapp.viewmodel.FeedViewModel

class CreatePostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreatePostBinding
    private val viewModel: FeedViewModel by viewModels()

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Show preview immediately
            binding.ivPostImage.visibility = View.VISIBLE
            Glide.with(this).load(it).into(binding.ivPostImage)

            // Convert URI to file path for Cloudinary
            try {
                val inputStream = contentResolver.openInputStream(it)
                val tempFile = java.io.File(cacheDir, "post_temp.jpg")
                inputStream?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                viewModel.uploadPostImage(tempFile.absolutePath)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
                android.util.Log.e("CreatePost", "Image error: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.tvCancel.setOnClickListener {
            finish()
        }

        binding.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnPost.setOnClickListener {
            val text = binding.etPostText.text.toString().trim()
            if (text.isEmpty() && viewModel.currentImageUrl.isEmpty()) {
                Toast.makeText(this, "Write something or add a photo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.createPost(text)
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnPost.isEnabled = !isLoading
            binding.btnAddImage.isEnabled = !isLoading
        }

        viewModel.createPostResult.observe(this) { result ->
            result.fold(
                onSuccess = {
                    Toast.makeText(this, "Post created!", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = { error ->
                    Toast.makeText(this, error.message ?: "Failed to post", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}