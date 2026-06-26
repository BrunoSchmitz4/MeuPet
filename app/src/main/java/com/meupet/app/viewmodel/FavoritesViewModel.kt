package com.meupet.app.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.meupet.app.MeuPetApplication
import com.meupet.app.database.entity.FavoriteEntity
import com.meupet.app.repository.PetRepository
import com.meupet.app.repository.UserRepository
import kotlinx.coroutines.launch
class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val petRepository = PetRepository((application as MeuPetApplication).database)
    private val userRepository = UserRepository()
    private val userId = userRepository.currentFirebaseUser?.uid ?: ""
    val favorites: LiveData<List<FavoriteEntity>> = petRepository.getFavorites(userId)
    init {
        if (userId.isNotEmpty()) {
            viewModelScope.launch { petRepository.removeOrphanFavorites(userId) }
        }
    }
}
