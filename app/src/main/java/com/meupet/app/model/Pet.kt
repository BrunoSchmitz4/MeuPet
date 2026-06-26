package com.meupet.app.model
data class Pet(
    val id: String = "",
    val name: String = "",
    val breed: String = "",
    val age: String = "",
    val sex: String = "",
    val size: String = "",
    val description: String = "",
    val photoUrl: String = "",
    val status: String = PetStatus.ADOPTION.name,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationName: String = "",
    val contactPhone: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerPhotoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
