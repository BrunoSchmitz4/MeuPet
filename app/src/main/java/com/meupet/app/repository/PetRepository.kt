package com.meupet.app.repository
import android.net.Uri
import androidx.lifecycle.LiveData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.meupet.app.database.AppDatabase
import com.meupet.app.database.entity.CachedPetEntity
import com.meupet.app.database.entity.FavoriteEntity
import com.meupet.app.model.Pet
import kotlinx.coroutines.tasks.await
import java.util.UUID
class PetRepository(private val database: AppDatabase) {
    private val firestore = FirebaseFirestore.getInstance()
    private val petsCollection = firestore.collection("pets")
    fun getCachedPets(): LiveData<List<CachedPetEntity>> =
        database.cachedPetDao().getAllCached()
    fun getFavorites(userId: String): LiveData<List<FavoriteEntity>> =
        database.favoriteDao().getAllFavorites(userId)
    suspend fun isFavorite(petId: String, userId: String): Boolean =
        database.favoriteDao().isFavorite(petId, userId)
    suspend fun toggleFavorite(pet: Pet, userId: String): Boolean {
        return if (isFavorite(pet.id, userId)) {
            database.favoriteDao().deleteByPetId(pet.id)
            false
        } else {
            database.favoriteDao().insert(
                FavoriteEntity(
                    petId = pet.id,
                    petName = pet.name,
                    petPhotoUrl = pet.photoUrl,
                    status = pet.status,
                    userId = userId
                )
            )
            true
        }
    }
    suspend fun fetchAllPets(): Result<List<Pet>> = runCatching {
        val snapshot = petsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        val pets = snapshot.toObjects(Pet::class.java)
        val cached = pets.map { it.toCachedEntity() }
        database.cachedPetDao().clearCache()
        database.cachedPetDao().insertAll(cached)
        pets
    }
    suspend fun fetchPetById(petId: String): Result<Pet> = runCatching {
        val doc = petsCollection.document(petId).get().await()
        doc.toObject(Pet::class.java) ?: error("Pet not found")
    }
    suspend fun publishPet(pet: Pet, photoUri: Uri?): Result<String> = runCatching {
        val petId = UUID.randomUUID().toString()
        val photoUrl = if (photoUri != null) {
            val ref = FirebaseStorage.getInstance().reference.child("pets/$petId.jpg")
            ref.putFile(photoUri).await()
            ref.downloadUrl.await().toString()
        } else ""
        val petWithId = pet.copy(id = petId, photoUrl = photoUrl)
        petsCollection.document(petId).set(petWithId).await()
        petId
    }
    suspend fun updatePet(pet: Pet, photoUri: Uri?): Result<Unit> = runCatching {
        val photoUrl = if (photoUri != null) {
            val ref = FirebaseStorage.getInstance().reference.child("pets/${pet.id}.jpg")
            ref.putFile(photoUri).await()
            ref.downloadUrl.await().toString()
        } else pet.photoUrl
        val updated = pet.copy(photoUrl = photoUrl)
        petsCollection.document(pet.id).set(updated).await()
    }
    suspend fun deletePet(petId: String): Result<Unit> = runCatching {
        petsCollection.document(petId).delete().await()
        database.favoriteDao().deleteByPetId(petId)
    }
    suspend fun removeOrphanFavorites(userId: String) {
        val result = fetchAllPets()
        if (result.isFailure) return
        val existingIds = result.getOrDefault(emptyList()).map { it.id }.toSet()
        database.favoriteDao().getAllFavoritesOnce(userId)
            .filter { it.petId !in existingIds }
            .forEach { database.favoriteDao().deleteByPetId(it.petId) }
    }
    private fun Pet.toCachedEntity() = CachedPetEntity(
        id = id, name = name, breed = breed, age = age, sex = sex, size = size,
        description = description, photoUrl = photoUrl, status = status,
        latitude = latitude, longitude = longitude, locationName = locationName,
        ownerId = ownerId, ownerName = ownerName, ownerPhotoUrl = ownerPhotoUrl,
        createdAt = createdAt
    )
}