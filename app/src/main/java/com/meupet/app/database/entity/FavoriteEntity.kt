package com.meupet.app.database.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val petId: String,
    val petName: String,
    val petPhotoUrl: String,
    val status: String,
    val userId: String
)
