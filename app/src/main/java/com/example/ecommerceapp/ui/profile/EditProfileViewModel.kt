package com.example.ecommerceapp.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.ecommerceapp.domain.model.User
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val fullName: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val avatarUrl: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = ""
)

class EditProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val document = firestore.collection("users").document(uid).get().await()
                val user = document.toObject(User::class.java)
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        fullName = user?.fullName ?: "",
                        phoneNumber = user?.phoneNumber ?: "",
                        address = user?.address ?: "",
                        avatarUrl = user?.avatarUrl ?: ""
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onFullNameChange(newName: String) {
        _uiState.update { it.copy(fullName = newName) }
    }

    fun onPhoneNumberChange(newPhone: String) {
        _uiState.update { it.copy(phoneNumber = newPhone) }
    }

    fun onAddressChange(newAddress: String) {
        _uiState.update { it.copy(address = newAddress) }
    }

    fun onCurrentPasswordChange(pwd: String) {
        _uiState.update { it.copy(currentPassword = pwd) }
    }

    fun onNewPasswordChange(pwd: String) {
        _uiState.update { it.copy(newPassword = pwd) }
    }

    fun onConfirmPasswordChange(pwd: String) {
        _uiState.update { it.copy(confirmPassword = pwd) }
    }

    fun updateAvatar(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val imageUrl = uploadImage(uri)
                val uid = auth.currentUser?.uid ?: return@launch
                firestore.collection("users").document(uid).update("avatarUrl", imageUrl).await()
                _uiState.update { it.copy(isLoading = false, avatarUrl = imageUrl) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private suspend fun uploadImage(uri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(uri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    continuation.resume(resultData?.get("secure_url") as String)
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    continuation.resumeWithException(Exception(error?.description ?: "Unknown Cloudinary error"))
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            }).dispatch()
    }

    fun updateProfile() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Update basic info
                val updates = mutableMapOf<String, Any>(
                    "fullName" to _uiState.value.fullName,
                    "phoneNumber" to _uiState.value.phoneNumber,
                    "address" to _uiState.value.address
                )
                firestore.collection("users").document(uid).update(updates).await()

                // Update password if fields are not empty
                if (_uiState.value.newPassword.isNotEmpty()) {
                    if (_uiState.value.newPassword != _uiState.value.confirmPassword) {
                        throw Exception("Mật khẩu xác nhận không khớp")
                    }
                    if (_uiState.value.currentPassword.isEmpty()) {
                        throw Exception("Vui lòng nhập mật khẩu hiện tại")
                    }
                    
                    val user = auth.currentUser!!
                    val credential = EmailAuthProvider.getCredential(user.email!!, _uiState.value.currentPassword)
                    user.reauthenticate(credential).await()
                    user.updatePassword(_uiState.value.newPassword).await()
                }

                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun resetSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
