package ao.co.isptec.aplm.projecto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementShare
import ao.co.isptec.aplm.projecto.data.model.AdvertisementTagCrossRef
import ao.co.isptec.aplm.projecto.data.model.Location
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.model.User
import ao.co.isptec.aplm.projecto.data.model.UserSavedAdCrossRef
import ao.co.isptec.aplm.projecto.data.model.UserTagCrossRef
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Advertisement::class, Location::class, Tag::class, User::class,
        AdvertisementTagCrossRef::class, UserTagCrossRef::class,
        AdvertisementShare::class, UserSavedAdCrossRef::class
    ],
    version = 10, exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun advertisementDao(): AdvertisementDao
    abstract fun locationDao(): LocationDao
    abstract fun tagDao(): TagDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "app_database")
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val scope: CoroutineScope) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let {
                scope.launch(Dispatchers.IO) {
                    populateDatabase(it)
                }
            }
        }

        suspend fun populateDatabase(database: AppDatabase) {
            val adDao = database.advertisementDao()
            val tagDao = database.tagDao()
            val userDao = database.userDao()
            
            MockData.users.forEach { userDao.insert(it) }
            MockData.tags.forEach { tagDao.insert(it) }
            MockData.locations.forEach { database.locationDao().insert(it) }
            MockData.advertisements.forEach { ad ->
                val adId = adDao.insertAdvertisement(ad).toInt()
                val tagsForAd = MockData.adTags.filter { it.first == adId }.map { it.second }
                if (tagsForAd.isNotEmpty()) {
                    val crossRefs = tagsForAd.map { tagId -> AdvertisementTagCrossRef(advertisementId = adId, tagId = tagId) }
                    adDao.insertTags(crossRefs)
                }
            }
            MockData.userTags.forEach { tagDao.addTagToMyList(it) }
            MockData.adShares.forEach { adDao.insertShare(it) }
        }
    }
}
