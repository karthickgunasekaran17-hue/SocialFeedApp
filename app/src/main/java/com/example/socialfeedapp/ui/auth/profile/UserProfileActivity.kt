package com.example.socialfeedapp.ui.profile

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.socialfeedapp.databinding.ActivityUserProfileBinding
import com.example.socialfeedapp.viewmodel.UserProfileViewModel

class UserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private val viewModel: UserProfileViewModel by viewModels()
    private var targetUserId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetUserId = intent.getStringExtra("userId") ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        viewModel.loadUserProfile(targetUserId)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnFollow.setOnClickListener {
            viewModel.toggleFollow(targetUserId)
        }
    }

    private fun observeViewModel() {
        viewModel.userProfile.observe(this) { user ->
            binding.tvName.text = user.name
            binding.tvBio.text = user.bio
            binding.tvFollowersCount.text = user.followers.toString()
            binding.tvFollowingCount.text = user.following.toString()

            if (user.profileImageUrl.isNotEmpty()) {
                Glide.with(this)
                    .load(user.profileImageUrl)
                    .into(binding.ivProfilePhoto)
            }
        }

        viewModel.isFollowing.observe(this) { isFollowing ->
            binding.btnFollow.text = if (isFollowing) "Unfollow" else "Follow"
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnFollow.isEnabled = !isLoading
        }
    }
}