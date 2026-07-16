package com.example.socialfeedapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socialfeedapp.model.User
import com.example.socialfeedapp.repository.FollowRepository
import com.example.socialfeedapp.repository.ProfileRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class UserProfileViewModel : ViewModel() {

    private val followRepository = FollowRepository()
    private val firestore = FirebaseFirestore.getInstance()

    private val _userProfile = MutableLiveData<User>()
    val userProfile: LiveData<User> = _userProfile

    private val _isFollowing = MutableLiveData<Boolean>()
    val isFollowing: LiveData<Boolean> = _isFollowing

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener { doc ->
                    val user = doc.toObject(User::class.java)
                    _userProfile.value = user
                    _isLoading.value = false
                }
            // Check if already following
            _isFollowing.value = followRepository.isFollowing(userId)
        }
    }

    fun toggleFollow(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = followRepository.toggleFollow(userId)
            result.onSuccess { isNowFollowing ->
                _isFollowing.value = isNowFollowing
            }
            _isLoading.value = false
        }
    }
}