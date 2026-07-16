package com.example.socialfeedapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.socialfeedapp.model.User
import com.example.socialfeedapp.repository.ProfileRepository
import com.example.socialfeedapp.utils.ImageUploadHelper
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository = ProfileRepository()

    private val _userProfile = MutableLiveData<User>()
    val userProfile: LiveData<User> = _userProfile

    private val _saveResult = MutableLiveData<Result<Unit>>()
    val saveResult: LiveData<Result<Unit>> = _saveResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _uploadProgress = MutableLiveData<Int>()
    val uploadProgress: LiveData<Int> = _uploadProgress

    var currentProfileImageUrl: String = ""

    fun loadUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getUserProfile()
            result.onSuccess { user ->
                _userProfile.value = user
                currentProfileImageUrl = user.profileImageUrl
            }
            _isLoading.value = false
        }
    }

    fun uploadProfilePhoto(filePath: String) {
        _isLoading.value = true
        ImageUploadHelper.uploadImage(
            filePath = filePath,
            onSuccess = { url ->
                currentProfileImageUrl = url
                android.util.Log.d("Profile", "Upload success! URL: $url")
                // Auto save URL immediately after upload
                viewModelScope.launch {
                    val result = repository.saveUserProfile(
                        name = _userProfile.value?.name ?: "",
                        bio = _userProfile.value?.bio ?: "",
                        profileImageUrl = url
                    )
                    result.onSuccess {
                        android.util.Log.d("Profile", "Profile photo saved to Firestore!")
                        // Reload profile to show updated photo
                        loadUserProfile()
                    }
                    result.onFailure {
                        android.util.Log.e("Profile", "Failed to save photo URL: ${it.message}")
                    }
                    _isLoading.value = false
                }
            },
            onError = { error ->
                android.util.Log.e("Profile", "Upload failed: $error")
                _isLoading.value = false
            },
            onProgress = { percent ->
                _uploadProgress.value = percent
                android.util.Log.d("Profile", "Upload progress: $percent%")
            }
        )
    }

    fun saveProfile(name: String, bio: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _saveResult.value = repository.saveUserProfile(
                name = name,
                bio = bio,
                profileImageUrl = currentProfileImageUrl
            )
            _isLoading.value = false
        }
    }
}