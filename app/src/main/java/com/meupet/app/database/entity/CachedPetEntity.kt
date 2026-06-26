package com.meupet.app.database.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "cached_pets")
data class CachedPetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val breed: String,
    val age: String,
    val sex: String,
    val size: String,
    val description: String,
    val photoUrl: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val ownerId: String,
    val ownerName: String,
    val ownerPhotoUrl: String,
    val createdAt: Long
)
