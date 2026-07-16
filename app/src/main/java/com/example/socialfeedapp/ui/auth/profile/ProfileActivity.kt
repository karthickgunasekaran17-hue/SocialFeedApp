package com.example.socialfeedapp.ui.profile

import android.content.Intent
import com.example.socialfeedapp.R
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.socialfeedapp.databinding.ActivityProfileBinding
import com.example.socialfeedapp.ui.auth.LoginActivity
import com.example.socialfeedapp.viewmodel.AuthViewModel
import com.example.socialfeedapp.viewmodel.ProfileViewModel

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val profileViewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Show selected image immediately
            binding.ivProfilePhoto.setImageURI(it)

            // Convert URI to real file path for Cloudinary
            try {
                val inputStream = contentResolver.openInputStream(it)
                val tempFile = java.io.File(cacheDir, "profile_temp.jpg")
                inputStream?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                profileViewModel.uploadProfilePhoto(tempFile.absolutePath)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
                android.util.Log.e("Profile", "Image error: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        profileViewModel.loadUserProfile()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnChangePhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val bio = binding.etBio.text.toString().trim()

            android.util.Log.d("Profile", "Saving → Name: $name, Bio: $bio")

            if (name.isEmpty()) {
                binding.etName.error = "Name is required"
                return@setOnClickListener
            }
            profileViewModel.saveProfile(name, bio)
        }

        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        profileViewModel.userProfile.observe(this) { user ->
            binding.etName.setText(user.name)
            binding.etBio.setText(user.bio)
            binding.tvFollowersCount.text = user.followers.toString()
            binding.tvFollowingCount.text = user.following.toString()

            if (user.profileImageUrl.isNotEmpty()) {
                Glide.with(this)
                    .load(user.profileImageUrl)
                    .placeholder(R.drawable.ic_default_profile)
                    .error(R.drawable.ic_default_profile)
                    .into(binding.ivProfilePhoto)
            }
        }

        profileViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSaveProfile.isEnabled = !isLoading
            binding.btnChangePhoto.isEnabled = !isLoading
        }

        profileViewModel.uploadProgress.observe(this) { progress ->
            if (progress < 100) {
                Toast.makeText(this, "Uploading: $progress%", Toast.LENGTH_SHORT).show()
            }
        }

        profileViewModel.saveResult.observe(this) { result ->
            result.fold(
                onSuccess = {
                    Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show()
                    // Reload profile to show updated photo
                    profileViewModel.loadUserProfile()
                },
                onFailure = { error ->
                    android.util.Log.e("Profile", "Save failed: ${error.message}")
                    Toast.makeText(this, error.message ?: "Save failed", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}