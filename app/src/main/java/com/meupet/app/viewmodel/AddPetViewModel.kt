package com.meupet.app.viewmodel
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.BuildConfig
import com.meupet.app.MeuPetApplication
import com.meupet.app.model.Pet
import com.meupet.app.model.PetStatus
import com.meupet.app.repository.PetRepository
import com.meupet.app.repository.UserRepository
import com.meupet.app.util.GeocodingHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class AddPetViewModel(application: Application) : AndroidViewModel(application) {
    private val petRepository = PetRepository((application as MeuPetApplication).database)
    private val userRepository = UserRepository()
    val selectedPostType = MutableLiveData(PetStatus.ADOPTION)
    private val _photoUri = MutableLiveData<Uri?>()
    val photoUri: LiveData<Uri?> get() = _photoUri
    private val _publishState = MutableLiveData<PublishState>()
    val publishState: LiveData<PublishState> get() = _publishState
    private var editingPet: Pet? = null
    private val _editPet = MutableLiveData<Pet?>()
    val editPet: LiveData<Pet?> get() = _editPet
    val isEditing: Boolean get() = editingPet != null
    sealed class PublishState {
        object Loading : PublishState()
        data class Success(val petId: String) : PublishState()
        data class Error(val message: String) : PublishState()
    }
    fun setPhotoUri(uri: Uri?) {
        _photoUri.value = uri
    }
    fun loadPetForEdit(petId: String) {
        if (editingPet != null) return
        viewModelScope.launch {
            val pet = petRepository.fetchPetById(petId).getOrNull() ?: return@launch
            editingPet = pet
            selectedPostType.value = runCatching { PetStatus.valueOf(pet.status) }
                .getOrDefault(PetStatus.ADOPTION)
            _editPet.value = pet
        }
    }
    fun publishPet(
        name: String,
        breed: String,
        age: String,
        sex: String,
        size: String,
        description: String,
        locationName: String,
        contactPhone: String,
        latitude: Double,
        longitude: Double
    ) {
        val user = userRepository.currentFirebaseUser
        if (user == null) {
            _publishState.value = PublishState.Error("Usuário não autenticado. Faça login novamente.")
            return
        }
        _publishState.value = PublishState.Loading
        viewModelScope.launch {
            var resolvedLatitude = latitude
            var resolvedLongitude = longitude
            if (locationName.isNotBlank()) {
                val geocoded = withContext(Dispatchers.IO) {
                    GeocodingHelper.geocode(locationName, BuildConfig.MAPS_API_KEY)
                }
                if (geocoded != null) {
                    resolvedLatitude = geocoded.latitude
                    resolvedLongitude = geocoded.longitude
                }
            }
            val current = editingPet
            if (current != null) {
                val updated = current.copy(
                    name = name,
                    breed = breed,
                    age = age,
                    sex = sex,
                    size = size,
                    description = description,
                    status = selectedPostType.value?.name ?: current.status,
                    locationName = locationName,
                    contactPhone = contactPhone,
                    latitude = resolvedLatitude,
                    longitude = resolvedLongitude
                )
                val result = petRepository.updatePet(updated, _photoUri.value)
                _publishState.value = if (result.isSuccess) {
                    PublishState.Success(updated.id)
                } else {
                    PublishState.Error(result.exceptionOrNull()?.message ?: "Failed to update")
                }
            } else {
                val userResult = userRepository.fetchCurrentUser()
                val ownerName = userResult.getOrNull()?.name ?: user.displayName ?: ""
                val ownerPhotoUrl = userResult.getOrNull()?.photoUrl ?: user.photoUrl?.toString() ?: ""
                val pet = Pet(
                    name = name,
                    breed = breed,
                    age = age,
                    sex = sex,
                    size = size,
                    description = description,
                    status = selectedPostType.value?.name ?: PetStatus.ADOPTION.name,
                    locationName = locationName,
                    contactPhone = contactPhone,
                    latitude = resolvedLatitude,
                    longitude = resolvedLongitude,
                    ownerId = user.uid,
                    ownerName = ownerName,
                    ownerPhotoUrl = ownerPhotoUrl
                )
                val result = petRepository.publishPet(pet, _photoUri.value)
                _publishState.value = if (result.isSuccess) {
                    PublishState.Success(result.getOrThrow())
                } else {
                    PublishState.Error(result.exceptionOrNull()?.message ?: "Failed to publish")
                }
            }
        }
    }
}
