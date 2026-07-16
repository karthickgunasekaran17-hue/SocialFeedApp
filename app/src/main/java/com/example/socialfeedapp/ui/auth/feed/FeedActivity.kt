package com.example.socialfeedapp.ui.feed

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.socialfeedapp.databinding.ActivityFeedBinding
import com.example.socialfeedapp.ui.comments.CommentsActivity
import com.example.socialfeedapp.ui.post.CreatePostActivity
import com.example.socialfeedapp.ui.profile.ProfileActivity
import com.example.socialfeedapp.viewmodel.FeedViewModel

class FeedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFeedBinding
    private val viewModel: FeedViewModel by viewModels()
    private lateinit var postAdapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFeedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            posts = emptyList(),
            onLikeClick = { post ->
                viewModel.toggleLike(post)
            },
            onCommentClick = { post ->
                val intent = Intent(this, CommentsActivity::class.java)
                intent.putExtra("postId", post.postId)
                intent.putExtra("postOwnerId", post.userId)
                startActivity(intent)
            },
            onDeleteClick = { post ->
                viewModel.deletePost(post.postId)
                Toast.makeText(this, "Post deleted!", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvFeed.apply {
            layoutManager = LinearLayoutManager(this@FeedActivity)
            adapter = postAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabCreatePost.setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }

        binding.tvProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.posts.observe(this) { posts ->
            postAdapter.updatePosts(posts)
        }
    }
}