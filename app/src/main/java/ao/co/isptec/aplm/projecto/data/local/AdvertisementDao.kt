package ao.co.isptec.aplm.projecto.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementShare
import ao.co.isptec.aplm.projecto.data.model.AdvertisementStatus
import ao.co.isptec.aplm.projecto.data.model.AdvertisementTagCrossRef
import ao.co.isptec.aplm.projecto.data.model.AdvertisementWithTags
import ao.co.isptec.aplm.projecto.data.model.UserSavedAdCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvertisementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAdvertisement(advertisement: Advertisement): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertTags(tags: List<AdvertisementTagCrossRef>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertShare(share: AdvertisementShare)
    @Update suspend fun updateAdvertisement(advertisement: Advertisement)

    @Transaction
    suspend fun insertAdvertisementWithTags(advertisement: Advertisement, tags: List<Int>) {
        val adId = insertAdvertisement(advertisement).toInt()
        if (tags.isNotEmpty()) {
            val crossRefs = tags.map { tagId -> AdvertisementTagCrossRef(advertisementId = adId, tagId = tagId) }
            insertTags(crossRefs)
        }
    }
    
    @Transaction
    @Query("SELECT * FROM advertisements WHERE status = 'PUBLISHED' AND expiresAt > :currentTime AND locationId = :locationId AND userId != :currentUserId")
    fun getActivePublishedForFeed(currentTime: Long, locationId: Int, currentUserId: Int): Flow<List<AdvertisementWithTags>>

    @Transaction
    @Query("SELECT * FROM advertisements WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAdsByUserId(userId: Int): Flow<List<AdvertisementWithTags>>

    @Query("DELETE FROM advertisements WHERE id = :id") suspend fun delete(id: Int)

    // ... (restante das funções)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveAdForUser(join: UserSavedAdCrossRef)
    @Delete suspend fun unSaveAdForUser(join: UserSavedAdCrossRef)
    @Transaction
    @Query("SELECT * FROM advertisements INNER JOIN UserSavedAdCrossRef ON advertisements.id = UserSavedAdCrossRef.advertisementId WHERE UserSavedAdCrossRef.userId = :userId")
    fun getSavedAdsForUser(userId: Int): Flow<List<AdvertisementWithTags>>
    @Query("SELECT EXISTS(SELECT 1 FROM UserSavedAdCrossRef WHERE userId = :userId AND advertisementId = :advertisementId)")
    fun isAdSavedByUser(userId: Int, advertisementId: Int): Flow<Boolean>
    @Transaction
    @Query("SELECT * FROM advertisements INNER JOIN advertisement_shares ON advertisements.id = advertisement_shares.advertisementId WHERE advertisement_shares.sentToUserId = :userId")
    fun getSharedAdsForUser(userId: Int): Flow<List<AdvertisementWithTags>>
}
