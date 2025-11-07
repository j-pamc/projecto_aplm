package ao.co.isptec.aplm.projecto.data.repository

import ao.co.isptec.aplm.projecto.data.local.AdvertisementDao
import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementWithTags
import ao.co.isptec.aplm.projecto.data.model.UserSavedAdCrossRef
import kotlinx.coroutines.flow.Flow

class AdvertisementRepository(private val advertisementDao: AdvertisementDao) {

    fun getActivePublishedForFeed(currentTime: Long, locationId: Int, currentUserId: Int): Flow<List<AdvertisementWithTags>> {
        return advertisementDao.getActivePublishedForFeed(currentTime, locationId, currentUserId)
    }

    fun getAdsByUserId(userId: Int): Flow<List<AdvertisementWithTags>> {
        return advertisementDao.getAdsByUserId(userId)
    }

    suspend fun insert(advertisement: Advertisement, tagIds: List<Int>) {
        advertisementDao.insertAdvertisementWithTags(advertisement, tagIds)
    }

    suspend fun update(advertisement: Advertisement) {
        advertisementDao.updateAdvertisement(advertisement)
    }

    suspend fun delete(advertisement: Advertisement) {
        advertisementDao.delete(advertisement.id)
    }

    fun getSavedAdsForUser(userId: Int): Flow<List<AdvertisementWithTags>> {
        return advertisementDao.getSavedAdsForUser(userId)
    }
    
    fun getSharedAdsForUser(userId: Int): Flow<List<AdvertisementWithTags>> {
        return advertisementDao.getSharedAdsForUser(userId)
    }

    fun isAdSavedByUser(userId: Int, adId: Int): Flow<Boolean> {
        return advertisementDao.isAdSavedByUser(userId, adId)
    }

    suspend fun toggleAdSavedState(userId: Int, adId: Int, isCurrentlySaved: Boolean) {
        if (isCurrentlySaved) {
            advertisementDao.unSaveAdForUser(UserSavedAdCrossRef(userId, adId))
        } else {
            advertisementDao.saveAdForUser(UserSavedAdCrossRef(userId, adId))
        }
    }
}
