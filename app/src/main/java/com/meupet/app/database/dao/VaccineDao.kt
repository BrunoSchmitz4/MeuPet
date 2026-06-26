package com.meupet.app.database.dao
import androidx.lifecycle.LiveData
import androidx.room.*
import com.meupet.app.database.entity.VaccineEntity
@Dao
interface VaccineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vaccine: VaccineEntity)
    @Update
    suspend fun update(vaccine: VaccineEntity)
    @Delete
    suspend fun delete(vaccine: VaccineEntity)
    @Query("DELETE FROM vaccines WHERE id = :vaccineId")
    suspend fun deleteById(vaccineId: String)
    @Query("SELECT * FROM vaccines WHERE petId = :petId ORDER BY appliedDate DESC")
    fun getVaccinesByPetId(petId: String): LiveData<List<VaccineEntity>>
}
