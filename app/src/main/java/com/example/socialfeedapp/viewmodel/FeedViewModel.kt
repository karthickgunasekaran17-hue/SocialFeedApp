package com.example.socialfeedapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socialfeedapp.model.Post
import com.example.socialfeedapp.repository.PostRepository
import com.example.socialfeedapp.repository.ProfileRepository
import com.example.socialfeedapp.utils.ImageUploadHelper
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    private val postRepository = PostRepository()
    private val profileRepository = ProfileRepository()

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    private val _createPostResult = MutableLiveData<Result<Unit>>()
    val createPostResult: LiveData<Result<Unit>> = _createPostResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    var currentImageUrl: String = ""

    init {
        loadPosts()
    }

    private fun loadPosts() {
        postRepository.getPostsLive { posts ->
            _posts.value = posts
        }
    }

    fun uploadPostImage(filePath: String) {
        _isLoading.value = true
        ImageUploadHelper.uploadImage(
            filePath = filePath,
            onSuccess = { url ->
                currentImageUrl = url
                android.util.Log.d("FeedViewModel", "Post image uploaded: $url")
                _isLoading.value = false
            },
            onError = { error ->
                android.util.Log.e("FeedViewModel", "Post image upload failed: $error")
                _isLoading.value = false
            }
        )
    }

    fun createPost(text: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val profileResult = profileRepository.getUserProfile()
            val userName = profileResult.getOrNull()?.name ?: "Unknown"
            val userProfileImage = profileResult.getOrNull()?.profileImageUrl ?: ""

            _createPostResult.value = postRepository.createPost(
                text = text,
                imageUrl = currentImageUrl,
                userName = userName,
                userProfileImage = userProfileImage
            )
            currentImageUrl = ""
            _isLoading.value = false
        }
    }

    fun toggleLike(post: Post) {
        viewModelScope.launch {
            val profileResult = profileRepository.getUserProfile()
            val userName = profileResult.getOrNull()?.name ?: "Someone"
            postRepository.toggleLike(
                postId = post.postId,
                postOwnerId = post.userId,
                likerName = userName
            )
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            postRepository.deletePost(postId)
        }
    }
}