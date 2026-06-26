package com.meupet.app.database
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.meupet.app.database.dao.CachedPetDao
import com.meupet.app.database.dao.FavoriteDao
import com.meupet.app.database.dao.VaccineDao
import com.meupet.app.database.entity.CachedPetEntity
import com.meupet.app.database.entity.FavoriteEntity
import com.meupet.app.database.entity.VaccineEntity
@Database(
    entities = [VaccineEntity::class, FavoriteEntity::class, CachedPetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vaccineDao(): VaccineDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cachedPetDao(): CachedPetDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meupet_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
