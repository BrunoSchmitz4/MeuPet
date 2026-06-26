package com.meupet.app.database.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "vaccines")
data class VaccineEntity(
    @PrimaryKey val id: String,
    val petId: String,
    val name: String,
    val type: String,
    val appliedDate: Long,
    val nextDoseDate: Long
)
