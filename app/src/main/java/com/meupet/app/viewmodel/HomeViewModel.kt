package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.MeuPetApplication
import com.meupet.app.model.Pet
import com.meupet.app.model.PetStatus
import com.meupet.app.repository.PetRepository
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val petRepository = PetRepository((application as MeuPetApplication).database)
    private val userRepository = UserRepository()
    private val _allPets = MutableLiveData<List<Pet>>()
    val allPets: LiveData<List<Pet>> get() = _allPets
    private val _filteredPets = MutableLiveData<List<Pet>>()
    val filteredPets: LiveData<List<Pet>> get() = _filteredPets
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error
    private val _favoriteToast = MutableLiveData<Boolean?>()
    val favoriteToast: LiveData<Boolean?> get() = _favoriteToast
    private var activeFilter: String? = null
    init {
        loadPets()
    }
    fun loadPets() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = petRepository.fetchAllPets()
            _isLoading.value = false
            if (result.isSuccess) {
                val pets = result.getOrDefault(emptyList())
                _allPets.value = pets
                applyFilter(activeFilter)
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }
    fun filterByStatus(status: String?) {
        activeFilter = status
        applyFilter(status)
    }
    private fun applyFilter(status: String?) {
        val pets = _allPets.value ?: return
        _filteredPets.value = if (status == null) pets
        else pets.filter { it.status == status }
    }
    fun toggleFavorite(pet: Pet) {
        val userId = userRepository.currentFirebaseUser?.uid ?: return
        viewModelScope.launch {
            _favoriteToast.value = petRepository.toggleFavorite(pet, userId)
        }
    }
    suspend fun isFavorite(petId: String): Boolean {
        val userId = userRepository.currentFirebaseUser?.uid ?: return false
        return petRepository.isFavorite(petId, userId)
    }
    val statusFilters = listOf(null, PetStatus.ADOPTION.name, PetStatus.LOST.name, PetStatus.FOUND.name)
}
