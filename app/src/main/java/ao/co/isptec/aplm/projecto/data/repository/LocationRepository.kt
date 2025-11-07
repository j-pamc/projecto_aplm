package ao.co.isptec.aplm.projecto.data.repository

import ao.co.isptec.aplm.projecto.data.local.LocationDao
import ao.co.isptec.aplm.projecto.data.model.Location
import kotlinx.coroutines.flow.Flow

class LocationRepository(private val locationDao: LocationDao) {

    val allLocations: Flow<List<Location>> = locationDao.getAll()
    
    fun getLocationById(id: Int): Flow<Location?> = locationDao.getLocationById(id)

    suspend fun insert(location: Location) {
        locationDao.insert(location)
    }

    suspend fun delete(location: Location) {
        locationDao.delete(location.id)
    }
}
