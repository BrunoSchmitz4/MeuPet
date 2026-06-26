package com.meupet.app.viewmodel
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.model.Pet
import com.meupet.app.model.User
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository()
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> get() = _currentUser
    private val _myPets = MutableLiveData<List<Pet>>()
    val myPets: LiveData<List<Pet>> get() = _myPets
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _updateState = MutableLiveData<UpdateState?>()
    val updateState: LiveData<UpdateState?> get() = _updateState
    sealed class UpdateState {
        object Loading : UpdateState()
        object Success : UpdateState()
        data class Error(val message: String) : UpdateState()
    }
    init {
        loadProfile()
    }
    fun updateProfile(name: String, photoUri: Uri?) {
        _updateState.value = UpdateState.Loading
        viewModelScope.launch {
            val result = userRepository.updateProfile(name, photoUri)
            if (result.isSuccess) {
                loadProfile()
                _updateState.value = UpdateState.Success
            } else {
                _updateState.value = UpdateState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to update profile"
                )
            }
        }
    }
    fun clearUpdateState() {
        _updateState.value = null
    }
    fun loadProfile() {
        _isLoading.value = true
        viewModelScope.launch {
            val userResult = userRepository.fetchCurrentUser()
            if (userResult.isSuccess) {
                val user = userResult.getOrNull()
                _currentUser.value = user
                user?.id?.let { loadMyPets(it) }
            }
            _isLoading.value = false
        }
    }
    private suspend fun loadMyPets(userId: String) {
        val result = userRepository.fetchUserPets(userId)
        if (result.isSuccess) {
            _myPets.value = result.getOrDefault(emptyList())
        }
    }
    fun signOut() {
        userRepository.signOut()
    }
}
