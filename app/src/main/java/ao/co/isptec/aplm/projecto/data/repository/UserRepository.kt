package ao.co.isptec.aplm.projecto.data.repository

import ao.co.isptec.aplm.projecto.data.local.UserDao
import ao.co.isptec.aplm.projecto.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    fun getUser(userId: Int): Flow<User?> {
        return userDao.getUserById(userId)
    }
    
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    suspend fun insert(user: User) {
        userDao.insert(user)
    }

    suspend fun update(user: User) {
        userDao.update(user)
    }
}
