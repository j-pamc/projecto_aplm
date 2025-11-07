package ao.co.isptec.aplm.projecto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ao.co.isptec.aplm.projecto.data.model.Location
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(location: Location)

    @Query("SELECT * FROM locations ORDER BY neighborhood ASC")
    fun getAll(): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE id = :locationId")
    fun getLocationById(locationId: Int): Flow<Location?>

    @Query("DELETE FROM locations WHERE id = :id") suspend fun delete(id: Int)
}
