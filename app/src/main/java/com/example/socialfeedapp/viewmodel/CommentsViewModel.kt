package com.example.socialfeedapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socialfeedapp.model.Comment
import com.example.socialfeedapp.repository.PostRepository
import com.example.socialfeedapp.repository.ProfileRepository
import kotlinx.coroutines.launch

class CommentsViewModel : ViewModel() {

    private val postRepository = PostRepository()
    private val profileRepository = ProfileRepository()

    private val _comments = MutableLiveData<List<Comment>>()
    val comments: LiveData<List<Comment>> = _comments

    private val _addCommentResult = MutableLiveData<Result<Unit>>()
    val addCommentResult: LiveData<Result<Unit>> = _addCommentResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadComments(postId: String) {
        postRepository.getCommentsLive(postId) { comments ->
            _comments.value = comments
        }
    }

    fun addComment(postId: String, postOwnerId: String, text: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val profileResult = profileRepository.getUserProfile()
            val userName = profileResult.getOrNull()?.name ?: "Unknown"
            val userProfileImage = profileResult.getOrNull()?.profileImageUrl ?: ""

            _addCommentResult.value = postRepository.addComment(
                postId = postId,
                postOwnerId = postOwnerId,
                text = text,
                userName = userName,
                userProfileImage = userProfileImage
            )
            _isLoading.value = false
        }
    }
}