package com.example.socialfeedapp.ui.feed

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.socialfeedapp.databinding.ItemPostBinding
import com.example.socialfeedapp.model.Post
import com.example.socialfeedapp.ui.profile.UserProfileActivity
import com.google.firebase.auth.FirebaseAuth

class PostAdapter(
    private var posts: List<Post>,
    private val onLikeClick: (Post) -> Unit,
    private val onCommentClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    inner class PostViewHolder(val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        val binding = holder.binding

        binding.tvUserName.text = post.userName
        binding.tvPostText.text = post.text
        binding.tvLikes.text = "${post.likes} Likes"
        binding.tvComments.text = "${post.commentsCount} Comments"
        binding.tvTimeAgo.text = getTimeAgo(post.createdAt)

        // Load user profile image
        if (post.userProfileImage.isNotEmpty()) {
            Glide.with(binding.root.context)
                .load(post.userProfileImage)
                .into(binding.ivUserPhoto)
        }

        // Load post image
        if (post.imageUrl.isNotEmpty()) {
            binding.ivPostImage.visibility = View.VISIBLE
            Glide.with(binding.root.context)
                .load(post.imageUrl)
                .into(binding.ivPostImage)
        } else {
            binding.ivPostImage.visibility = View.GONE
        }

        // Like click
        binding.tvLikes.setOnClickListener { onLikeClick(post) }

        // Comment click
        binding.tvComments.setOnClickListener { onCommentClick(post) }

        // Username click → open user profile
        binding.tvUserName.setOnClickListener {
            val intent = Intent(binding.root.context, UserProfileActivity::class.java)
            intent.putExtra("userId", post.userId)
            binding.root.context.startActivity(intent)
        }

        // Profile photo click → open user profile
        binding.ivUserPhoto.setOnClickListener {
            val intent = Intent(binding.root.context, UserProfileActivity::class.java)
            intent.putExtra("userId", post.userId)
            binding.root.context.startActivity(intent)
        }

        // Long press → show delete option (only for own posts)
        binding.root.setOnLongClickListener {
            if (post.userId == currentUserId) {
                AlertDialog.Builder(binding.root.context)
                    .setTitle("Delete Post")
                    .setMessage("Are you sure you want to delete this post?")
                    .setPositiveButton("Delete") { _, _ ->
                        onDeleteClick(post)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            true
        }
    }

    override fun getItemCount() = posts.size

    fun updatePosts(newPosts: List<Post>) {
        posts = newPosts
        notifyDataSetChanged()
    }

    private fun getTimeAgo(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        val minutes = diff / 60000
        val hours = minutes / 60
        val days = hours / 24
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours hr ago"
            else -> "$days days ago"
        }
    }
}