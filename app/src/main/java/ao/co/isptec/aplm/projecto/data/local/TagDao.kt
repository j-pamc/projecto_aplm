package ao.co.isptec.aplm.projecto.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.model.UserTagCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(tag: Tag)
    @Delete suspend fun delete(tag: Tag)

    // Para a aba "Todas"
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAll(): Flow<List<Tag>>

    // Para a aba "Adicionadas (por mim)"
    @Query("SELECT * FROM tags WHERE userId = :userId ORDER BY name ASC")
    fun getTagsAddedByUser(userId: Int): Flow<List<Tag>>

    // Para a aba "Minhas"
    @Transaction
    @Query("""
        SELECT * FROM tags 
        INNER JOIN UserTagCrossRef ON tags.id = UserTagCrossRef.tagId 
        WHERE UserTagCrossRef.userId = :userId
    """)
    fun getMyTags(userId: Int): Flow<List<Tag>>

    // Ações para a lista "Minhas"
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addTagToMyList(join: UserTagCrossRef)
    @Delete suspend fun removeTagFromMyList(join: UserTagCrossRef)
}
