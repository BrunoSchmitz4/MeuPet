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
import kotlinx.coroutines.launch
class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val petRepository = PetRepository((application as MeuPetApplication).database)
    private val allMapPets = mutableListOf<Pet>()
    private val _petsForMap = MutableLiveData<List<Pet>>()
    val petsForMap: LiveData<List<Pet>> get() = _petsForMap
    private val _selectedPet = MutableLiveData<Pet?>()
    val selectedPet: LiveData<Pet?> get() = _selectedPet
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    init {
        loadPetsForMap()
    }
    fun loadPetsForMap() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = petRepository.fetchAllPets()
            _isLoading.value = false
            if (result.isSuccess) {
                allMapPets.clear()
                allMapPets.addAll(result.getOrDefault(emptyList()))
                _petsForMap.value = allMapPets.toList()
            }
        }
    }
    fun filterPets(showLost: Boolean, showFound: Boolean, showAdoption: Boolean) {
        _petsForMap.value = allMapPets.filter { pet ->
            (showLost && pet.status == PetStatus.LOST.name) ||
            (showFound && pet.status == PetStatus.FOUND.name) ||
            (showAdoption && pet.status == PetStatus.ADOPTION.name)
        }
    }
    fun selectPet(pet: Pet?) {
        _selectedPet.value = pet
    }
}
