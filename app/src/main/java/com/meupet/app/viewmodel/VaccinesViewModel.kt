package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.meupet.app.MeuPetApplication
import com.meupet.app.database.entity.VaccineEntity
import com.meupet.app.model.Pet
import com.meupet.app.repository.UserRepository
import com.meupet.app.repository.VaccineRepository
import kotlinx.coroutines.launch
class VaccinesViewModel(application: Application) : AndroidViewModel(application) {
    private val vaccineRepository = VaccineRepository((application as MeuPetApplication).database)
    private val userRepository = UserRepository()
    private val _currentPetId = MutableLiveData<String>()
    val currentPetId: LiveData<String> get() = _currentPetId
    private val _userPets = MutableLiveData<List<Pet>>(emptyList())
    val userPets: LiveData<List<Pet>> get() = _userPets
    private val _isLoading = MutableLiveData<Boolean>(true)
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _loadError = MutableLiveData<String?>()
    val loadError: LiveData<String?> get() = _loadError
    val vaccines: LiveData<List<VaccineEntity>> = _currentPetId.switchMap { petId ->
        vaccineRepository.getVaccinesForPet(petId)
    }
    val upToDateCount: LiveData<Int> = vaccines.map { list ->
        list.count { it.nextDoseDate > System.currentTimeMillis() }
    }
    val delayedCount: LiveData<Int> = vaccines.map { list ->
        list.count { it.nextDoseDate <= System.currentTimeMillis() }
    }
    init {
        loadUserPets()
    }
    fun loadUserPets() {
        _isLoading.value = true
        _loadError.value = null
        viewModelScope.launch {
            val uid = userRepository.currentFirebaseUser?.uid
            if (uid == null) {
                _userPets.value = emptyList()
                _isLoading.value = false
                _loadError.value = "Usuário não autenticado"
                return@launch
            }
            val petsResult = userRepository.fetchUserPets(uid)
            val pets = petsResult.getOrDefault(emptyList())
            _userPets.value = pets
            if (pets.isNotEmpty()) {
                val currentId = _currentPetId.value
                if (currentId == null || pets.none { it.id == currentId }) {
                    selectPet(pets.first().id)
                }
            }
            _isLoading.value = false
        }
    }
    fun selectPet(petId: String) {
        _currentPetId.value = petId
    }
    suspend fun addVaccine(vaccine: com.meupet.app.model.Vaccine) {
        vaccineRepository.addVaccine(vaccine)
    }
    suspend fun updateVaccine(vaccine: com.meupet.app.model.Vaccine) {
        vaccineRepository.updateVaccine(vaccine)
    }
    suspend fun deleteVaccine(vaccineId: String) {
        vaccineRepository.deleteVaccine(vaccineId)
    }
}
