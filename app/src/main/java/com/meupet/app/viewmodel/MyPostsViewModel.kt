package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.model.Pet
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class MyPostsViewModel(application: Application) : AndroidViewModel(application) {
    private val userRepository = UserRepository()
    private val _myPets = MutableLiveData<List<Pet>>()
    val myPets: LiveData<List<Pet>> get() = _myPets
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    init {
        load()
    }
    fun load() {
        _isLoading.value = true
        viewModelScope.launch {
            val uid = userRepository.currentFirebaseUser?.uid
            if (uid != null) {
                _myPets.value = userRepository.fetchUserPets(uid).getOrDefault(emptyList())
            }
            _isLoading.value = false
        }
    }
}
