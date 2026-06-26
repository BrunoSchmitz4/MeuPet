package com.meupet.app.repository
import androidx.lifecycle.LiveData
import com.meupet.app.database.AppDatabase
import com.meupet.app.database.entity.VaccineEntity
import com.meupet.app.model.Vaccine
import java.util.UUID
class VaccineRepository(private val database: AppDatabase) {
    fun getVaccinesForPet(petId: String): LiveData<List<VaccineEntity>> =
        database.vaccineDao().getVaccinesByPetId(petId)
    suspend fun addVaccine(vaccine: Vaccine) {
        val entity = VaccineEntity(
            id = if (vaccine.id.isEmpty()) UUID.randomUUID().toString() else vaccine.id,
            petId = vaccine.petId,
            name = vaccine.name,
            type = vaccine.type,
            appliedDate = vaccine.appliedDate,
            nextDoseDate = vaccine.nextDoseDate
        )
        database.vaccineDao().insert(entity)
    }
    suspend fun updateVaccine(vaccine: Vaccine) {
        val entity = VaccineEntity(
            id = vaccine.id,
            petId = vaccine.petId,
            name = vaccine.name,
            type = vaccine.type,
            appliedDate = vaccine.appliedDate,
            nextDoseDate = vaccine.nextDoseDate
        )
        database.vaccineDao().update(entity)
    }
    suspend fun deleteVaccine(vaccineId: String) {
        database.vaccineDao().deleteById(vaccineId)
    }
}
