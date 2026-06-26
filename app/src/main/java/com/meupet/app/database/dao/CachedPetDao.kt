package com.meupet.app.database.dao
import androidx.lifecycle.LiveData
import androidx.room.*
import com.meupet.app.database.entity.CachedPetEntity
@Dao
interface CachedPetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pets: List<CachedPetEntity>)
    @Query("SELECT * FROM cached_pets ORDER BY createdAt DESC")
    fun getAllCached(): LiveData<List<CachedPetEntity>>
    @Query("DELETE FROM cached_pets")
    suspend fun clearCache()
}
