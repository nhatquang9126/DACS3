package com.example.ecommerceapp.ui.auth

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _authEvent = MutableSharedFlow<AuthEvent>()
    val authEvent: SharedFlow<AuthEvent> = _authEvent.asSharedFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        viewModelScope.launch {
            val user = auth.currentUser
            if (user != null) {
                _authEvent.emit(AuthEvent.LoginSuccess)
            }
            _loginState.update { it.copy(isCheckingAuth = false) }
        }
    }

    // --- LOGIC ĐĂNG NHẬP ---
    fun onLoginEmailChange(email: String) = _loginState.update { it.copy(email = email, emailError = null, generalError = null) }
    fun onLoginPasswordChange(password: String) = _loginState.update { it.copy(password = password, passwordError = null, generalError = null) }

    fun loginWithEmail() {
        val email = _loginState.value.email.trim()
        val password = _loginState.value.password.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _loginState.update { it.copy(emailError = "Email không hợp lệ") }
            return
        }
        if (password.isEmpty()) {
            _loginState.update { it.copy(passwordError = "Vui lòng nhập mật khẩu") }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, generalError = null) }
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _loginState.update { it.copy(isLoading = false) }
                _authEvent.emit(AuthEvent.LoginSuccess)
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is FirebaseAuthInvalidUserException -> "Tài khoản không tồn tại."
                    is FirebaseAuthInvalidCredentialsException -> "Email hoặc mật khẩu không chính xác."
                    else -> "Lỗi đăng nhập: ${e.localizedMessage}"
                }
                _loginState.update { it.copy(isLoading = false, generalError = errorMessage) }
                _authEvent.emit(AuthEvent.ShowError(errorMessage))
            }
        }
    }

    // --- LOGIC ĐĂNG KÝ ---
    fun onRegisterNameChange(name: String) = _registerState.update { it.copy(fullName = name, nameError = null, generalError = null) }
    fun onRegisterEmailChange(email: String) = _registerState.update { it.copy(email = email, emailError = null, generalError = null) }
    fun onRegisterPasswordChange(pass: String) = _registerState.update { it.copy(password = pass, passwordError = null, generalError = null) }
    fun onRegisterConfirmPasswordChange(confirmPass: String) = _registerState.update { it.copy(confirmPassword = confirmPass, confirmPasswordError = null, generalError = null) }

    fun registerWithEmail() {
        val state = _registerState.value
        val email = state.email.trim()
        val password = state.password.trim()
        val fullName = state.fullName.trim()

        if (fullName.isBlank()) { _registerState.update { it.copy(nameError = "Vui lòng nhập họ tên") }; return }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { _registerState.update { it.copy(emailError = "Email không hợp lệ") }; return }
        if (password.length < 6) { _registerState.update { it.copy(passwordError = "Mật khẩu phải từ 6 ký tự") }; return }
        if (password != state.confirmPassword) { _registerState.update { it.copy(confirmPasswordError = "Mật khẩu không khớp") }; return }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user

                if (user != null) {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()
                    user.updateProfile(profileUpdates).await()

                    // Tạo đối tượng User, để createdAt mặc định là null
                    // Firestore sẽ tự điền nhờ annotation @ServerTimestamp
                    val newUser = User(
                        id = user.uid,
                        fullName = fullName,
                        email = email,
                        role = "user",
                        isActive = true
                    )

                    firestore.collection("users")
                        .document(user.uid)
                        .set(newUser)
                        .await()

                    Log.d("AuthViewModel", "Đăng ký thành công: ${user.uid}")
                    _registerState.update { it.copy(isLoading = false) }
                    _authEvent.emit(AuthEvent.RegisterSuccess)
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Register error", e)
                val errorMessage = when (e) {
                    is FirebaseAuthUserCollisionException -> "Email này đã được sử dụng."
                    is FirebaseAuthWeakPasswordException -> "Mật khẩu quá yếu."
                    else -> "Lỗi đăng ký: ${e.localizedMessage}"
                }
                
                _registerState.update { 
                    it.copy(
                        isLoading = false, 
                        generalError = errorMessage,
                        emailError = if (e is FirebaseAuthUserCollisionException) "Email đã tồn tại" else null
                    ) 
                }
                _authEvent.emit(AuthEvent.ShowError(errorMessage))
            }
        }
    }
}
