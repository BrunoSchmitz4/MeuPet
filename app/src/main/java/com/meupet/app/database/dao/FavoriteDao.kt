package com.meupet.app.database.dao
import androidx.lifecycle.LiveData
import androidx.room.*
import com.meupet.app.database.entity.FavoriteEntity
@Dao
interface FavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE petId = :petId")
    suspend fun deleteByPetId(petId: String)
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY petName ASC")
    fun getAllFavorites(userId: String): LiveData<List<FavoriteEntity>>
    @Query("SELECT * FROM favorites WHERE userId = :userId")
    suspend fun getAllFavoritesOnce(userId: String): List<FavoriteEntity>
    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE petId = :petId AND userId = :userId")
    suspend fun isFavorite(petId: String, userId: String): Boolean
}
