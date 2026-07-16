package com.example.socialfeedapp.ui.comments

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.socialfeedapp.databinding.ActivityCommentsBinding
import com.example.socialfeedapp.viewmodel.CommentsViewModel

class CommentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCommentsBinding
    private val viewModel: CommentsViewModel by viewModels()
    private lateinit var commentAdapter: CommentAdapter
    private var postId: String = ""
    private var postOwnerId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        postId = intent.getStringExtra("postId") ?: ""
        postOwnerId = intent.getStringExtra("postOwnerId") ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.loadComments(postId)
    }

    private fun setupRecyclerView() {
        commentAdapter = CommentAdapter(emptyList())
        binding.rvComments.apply {
            layoutManager = LinearLayoutManager(this@CommentsActivity)
            adapter = commentAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnSendComment.setOnClickListener {
            val text = binding.etComment.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "Write a comment first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.addComment(postId, postOwnerId, text)
            binding.etComment.text.clear()
        }
    }

    private fun observeViewModel() {
        viewModel.comments.observe(this) { comments ->
            commentAdapter.updateComments(comments)
        }

        viewModel.addCommentResult.observe(this) { result ->
            result.fold(
                onSuccess = { },
                onFailure = { error ->
                    Toast.makeText(this, error.message ?: "Failed", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}