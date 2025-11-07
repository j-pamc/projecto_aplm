package ao.co.isptec.aplm.projecto.data.repository

import ao.co.isptec.aplm.projecto.data.local.TagDao
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.model.UserTagCrossRef
import kotlinx.coroutines.flow.Flow

class TagRepository(private val tagDao: TagDao) {

    val allTags: Flow<List<Tag>> = tagDao.getAll()
    fun getTagsAddedByUser(userId: Int): Flow<List<Tag>> = tagDao.getTagsAddedByUser(userId)
    fun getMyTags(userId: Int): Flow<List<Tag>> = tagDao.getMyTags(userId)

    suspend fun insert(tag: Tag) {
        tagDao.insert(tag)
    }

    suspend fun delete(tag: Tag) {
        tagDao.delete(tag)
    }

    suspend fun addTagToMyList(userId: Int, tagId: Int) {
        tagDao.addTagToMyList(UserTagCrossRef(userId = userId, tagId = tagId))
    }

    suspend fun removeTagFromMyList(userId: Int, tagId: Int) {
        tagDao.removeTagFromMyList(UserTagCrossRef(userId = userId, tagId = tagId))
    }
}
