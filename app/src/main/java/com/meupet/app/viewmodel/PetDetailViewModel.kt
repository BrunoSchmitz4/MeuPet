package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.MeuPetApplication
import com.meupet.app.model.Pet
import com.meupet.app.repository.PetRepository
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class PetDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val petRepository = PetRepository((application as MeuPetApplication).database)
    private val userRepository = UserRepository()
    private val _pet = MutableLiveData<Pet?>()
    val pet: LiveData<Pet?> get() = _pet
    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> get() = _isFavorite
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _favoriteToast = MutableLiveData<Boolean?>()
    val favoriteToast: LiveData<Boolean?> get() = _favoriteToast
    private val _isOwner = MutableLiveData<Boolean>()
    val isOwner: LiveData<Boolean> get() = _isOwner
    private val _ownerEmail = MutableLiveData<String>()
    val ownerEmail: LiveData<String> get() = _ownerEmail
    private val _deleteState = MutableLiveData<DeleteState?>()
    val deleteState: LiveData<DeleteState?> get() = _deleteState
    sealed class DeleteState {
        object Success : DeleteState()
        data class Error(val message: String) : DeleteState()
    }
    fun loadPet(petId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = petRepository.fetchPetById(petId)
            _isLoading.value = false
            if (result.isSuccess) {
                val p = result.getOrNull()
                _pet.value = p
                val userId = userRepository.currentFirebaseUser?.uid
                if (p != null && userId != null) {
                    _isFavorite.value = petRepository.isFavorite(p.id, userId)
                    _isOwner.value = p.ownerId == userId
                }
                if (p != null) {
                    _ownerEmail.value = userRepository.fetchUserById(p.ownerId).getOrNull()?.email ?: ""
                }
            }
        }
    }
    fun deletePet() {
        val currentPet = _pet.value ?: return
        viewModelScope.launch {
            val result = petRepository.deletePet(currentPet.id)
            _deleteState.value = if (result.isSuccess) {
                DeleteState.Success
            } else {
                DeleteState.Error(result.exceptionOrNull()?.message ?: "Failed to delete")
            }
        }
    }
    fun toggleFavorite() {
        val currentPet = _pet.value ?: return
        val userId = userRepository.currentFirebaseUser?.uid ?: return
        viewModelScope.launch {
            val newState = petRepository.toggleFavorite(currentPet, userId)
            _isFavorite.value = newState
            _favoriteToast.value = newState
        }
    }
}
