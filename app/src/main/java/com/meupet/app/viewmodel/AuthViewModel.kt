package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository()
    val authState = MutableLiveData<AuthState>()
    sealed class AuthState {
        object Loading : AuthState()
        object Success : AuthState()
        data class Error(val message: String) : AuthState()
    }
    fun loginWithEmail(email: String, password: String) {
        authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = userRepository.loginWithEmail(email, password)
            authState.value = if (result.isSuccess) {
                AuthState.Success
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }
    fun registerWithEmail(email: String, password: String, name: String) {
        authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = userRepository.registerWithEmail(email, password, name)
            authState.value = if (result.isSuccess) {
                AuthState.Success
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Registration failed")
            }
        }
    }
    fun signInWithGoogle(account: GoogleSignInAccount) {
        authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = userRepository.signInWithGoogle(account)
            authState.value = if (result.isSuccess) {
                AuthState.Success
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Google sign-in failed")
            }
        }
    }
    fun isLoggedIn(): Boolean = userRepository.currentFirebaseUser != null
}
