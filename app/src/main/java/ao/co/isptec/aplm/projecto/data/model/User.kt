package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String, // password
    val avatarUrl: String? = null, // url de avatar
    val createdAt: Long = System.currentTimeMillis(), // criado a
    val updatedAt: Long = System.currentTimeMillis(), // editado a
    val lastLoginAt: Long? = null // ultimo login em
)
